package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.repository.PurchaseRepository;
import com.ambika.invoiceSaas.repository.SupplierRepository;
import com.ambika.invoiceSaas.request.PurchaseItemRequest;
import com.ambika.invoiceSaas.request.PurchaseRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.PurchaseItemResponse;
import com.ambika.invoiceSaas.response.PurchaseResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PurchaseService {

    private static final Logger logger = LoggerFactory.getLogger(PurchaseService.class);

    @Autowired
    private PurchaseRepository purchaseRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    @Transactional
    public ApiResponse<PurchaseResponse> createPurchase(PurchaseRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Creating purchase order from supplier ID: {} by user: {}", request.getSupplierId(), user != null ? user.getEmail() : "anonymous");

        Optional<Supplier> supplierOpt = user != null ? supplierRepository.findByIdAndUser(request.getSupplierId(), user) : supplierRepository.findById(request.getSupplierId());
        if (supplierOpt.isEmpty()) {
            return ResponseUtil.notFound("Supplier not found with ID: " + request.getSupplierId());
        }

        Supplier supplier = supplierOpt.get();

        String billNo = request.getPurchaseBillNumber();
        if (billNo == null || billNo.trim().isEmpty()) {
            long count = user != null ? purchaseRepository.countByUser(user) + 1 : purchaseRepository.count() + 1;
            billNo = String.format("PUR-%d-%04d", LocalDate.now().getYear(), count);
        }

        Purchase purchase = new Purchase();
        purchase.setUser(user);
        purchase.setPurchaseBillNumber(billNo);
        purchase.setSupplier(supplier);
        purchase.setPurchaseDate(request.getPurchaseDate() != null ? request.getPurchaseDate() : LocalDate.now());
        purchase.setDueDate(request.getDueDate() != null ? request.getDueDate() : purchase.getPurchaseDate().plusDays(30));
        purchase.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode() : "Cash");
        purchase.setNotes(request.getNotes());

        double calculatedSubTotal = 0.0;
        double calculatedTaxTotal = 0.0;

        if (request.getItems() != null) {
            for (PurchaseItemRequest itemReq : request.getItems()) {
                PurchaseItem item = new PurchaseItem();

                Product product = null;
                if (itemReq.getProductId() != null) {
                    Optional<Product> prodOpt = user != null 
                            ? productRepository.findByIdAndUser(itemReq.getProductId(), user)
                            : productRepository.findById(itemReq.getProductId());
                    if (prodOpt.isPresent()) {
                        product = prodOpt.get();
                        item.setProduct(product);

                        // Auto-increment inventory stock on inward purchase
                        int currentStock = product.getCurrentStock() != null ? product.getCurrentStock() : 0;
                        product.setCurrentStock(currentStock + itemReq.getQuantity());
                        product.setCostPrice(itemReq.getPurchasePrice()); // Update latest purchase cost
                        productRepository.save(product);
                        logger.info("Stock increased for product {} by {}: new stock = {}", product.getProductName(), itemReq.getQuantity(), product.getCurrentStock());
                    }
                }

                item.setDescription(itemReq.getDescription());
                item.setQuantity(itemReq.getQuantity());
                item.setPurchasePrice(itemReq.getPurchasePrice());
                item.setGstPercentage(itemReq.getGstPercentage() != null ? itemReq.getGstPercentage() : 0.0);

                double lineBase = itemReq.getQuantity() * itemReq.getPurchasePrice();
                double lineTax = lineBase * (item.getGstPercentage() / 100.0);
                double lineTotal = lineBase + lineTax;

                item.setTaxAmount(lineTax);
                item.setTotalAmount(lineTotal);

                purchase.addItem(item);

                calculatedSubTotal += lineBase;
                calculatedTaxTotal += lineTax;
            }
        }

        purchase.setSubTotal(calculatedSubTotal);
        purchase.setTaxAmount(calculatedTaxTotal);
        double discount = request.getDiscountAmount() != null ? request.getDiscountAmount() : 0.0;
        purchase.setDiscountAmount(discount);

        double grandTotal = Math.max(0.0, (calculatedSubTotal + calculatedTaxTotal) - discount);
        purchase.setTotalAmount(grandTotal);

        double paid = request.getPaidAmount() != null ? request.getPaidAmount() : 0.0;
        purchase.setPaidAmount(paid);
        double balance = Math.max(0.0, grandTotal - paid);
        purchase.setBalanceAmount(balance);

        if (balance <= 0.01 && grandTotal > 0) {
            purchase.setStatus("Paid");
        } else if (paid > 0) {
            purchase.setStatus("Partial");
        } else {
            purchase.setStatus("Unpaid");
        }

        // Update supplier balance due (To Pay)
        supplier.setBalanceDue(supplier.getBalanceDue() + balance);
        supplierRepository.save(supplier);

        Purchase saved = purchaseRepository.save(purchase);
        String userTag = user != null ? (user.getMobileNumber() != null ? user.getMobileNumber() : user.getEmail()) : "anonymous";
        logger.info("[AUDIT-PURCHASE-SUCCESS] [Mobile: {}] Recorded Purchase Bill: {} | Supplier: {} | Items: {} | Total: ₹{} | Paid: ₹{} | BalanceDue: ₹{}",
                userTag, saved.getPurchaseBillNumber(), supplier.getSupplierName(),
                saved.getItems() != null ? saved.getItems().size() : 0, saved.getTotalAmount(), saved.getPaidAmount(), saved.getBalanceAmount());
        return ResponseUtil.created("Purchase recorded & inventory stock added successfully", mapToResponse(saved));
    }

    public ApiResponse<List<PurchaseResponse>> getAllPurchases() {
        User user = securityContextUtil.getLoggedInUser();
        List<Purchase> list = user != null ? purchaseRepository.findByUser(user) : purchaseRepository.findAll();
        List<PurchaseResponse> responses = list.stream().map(this::mapToResponse).collect(Collectors.toList());
        return ResponseUtil.success("Purchases retrieved successfully", responses);
    }

    public ApiResponse<PurchaseResponse> getPurchaseById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Purchase> opt = user != null ? purchaseRepository.findByIdAndUser(id, user) : purchaseRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Purchase bill not found with ID: " + id);
        }
        return ResponseUtil.success("Purchase details", mapToResponse(opt.get()));
    }

    @Transactional
    public ApiResponse<Void> deletePurchase(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Purchase> opt = user != null ? purchaseRepository.findByIdAndUser(id, user) : purchaseRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseUtil.notFound("Purchase bill not found with ID: " + id);
        }

        Purchase purchase = opt.get();

        // Rollback inventory stock
        if (purchase.getItems() != null) {
            for (PurchaseItem it : purchase.getItems()) {
                if (it.getProduct() != null) {
                    Product prod = it.getProduct();
                    int curr = prod.getCurrentStock() != null ? prod.getCurrentStock() : 0;
                    prod.setCurrentStock(Math.max(0, curr - it.getQuantity()));
                    productRepository.save(prod);
                }
            }
        }

        // Adjust supplier balance due
        if (purchase.getSupplier() != null && purchase.getBalanceAmount() > 0) {
            Supplier sup = purchase.getSupplier();
            sup.setBalanceDue(Math.max(0.0, sup.getBalanceDue() - purchase.getBalanceAmount()));
            supplierRepository.save(sup);
        }

        purchaseRepository.delete(purchase);
        return ResponseUtil.success("Purchase bill deleted and inventory adjusted successfully", null);
    }

    public PurchaseResponse mapToResponse(Purchase p) {
        PurchaseResponse res = new PurchaseResponse();
        res.setId(p.getId());
        res.setPurchaseBillNumber(p.getPurchaseBillNumber());
        if (p.getSupplier() != null) {
            res.setSupplierId(p.getSupplier().getId());
            res.setSupplierName(p.getSupplier().getSupplierName());
            res.setSupplierMobile(p.getSupplier().getMobile());
        }
        res.setPurchaseDate(p.getPurchaseDate());
        res.setDueDate(p.getDueDate());
        res.setSubTotal(p.getSubTotal());
        res.setTaxAmount(p.getTaxAmount());
        res.setDiscountAmount(p.getDiscountAmount());
        res.setTotalAmount(p.getTotalAmount());
        res.setPaidAmount(p.getPaidAmount());
        res.setBalanceAmount(p.getBalanceAmount());
        res.setStatus(p.getStatus());
        res.setPaymentMode(p.getPaymentMode());
        res.setNotes(p.getNotes());

        if (p.getItems() != null) {
            List<PurchaseItemResponse> itemResponses = p.getItems().stream().map(it -> {
                PurchaseItemResponse itemRes = new PurchaseItemResponse();
                itemRes.setId(it.getId());
                if (it.getProduct() != null) {
                    itemRes.setProductId(it.getProduct().getId());
                    itemRes.setProductName(it.getProduct().getProductName());
                }
                itemRes.setDescription(it.getDescription());
                itemRes.setQuantity(it.getQuantity());
                itemRes.setPurchasePrice(it.getPurchasePrice());
                itemRes.setGstPercentage(it.getGstPercentage());
                itemRes.setTaxAmount(it.getTaxAmount());
                itemRes.setTotalAmount(it.getTotalAmount());
                return itemRes;
            }).collect(Collectors.toList());
            res.setItems(itemResponses);
        }

        return res;
    }
}
