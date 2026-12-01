package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.*;
import com.ambika.invoiceSaas.repository.CustomerRepository;
import com.ambika.invoiceSaas.repository.DeliveryChallanRepository;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class DeliveryChallanService {

    @Autowired
    private DeliveryChallanRepository deliveryChallanRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public List<Map<String, Object>> getChallansForUser() {
        User user = securityContextUtil.getLoggedInUser();
        List<DeliveryChallan> list = deliveryChallanRepository.findByUserOrderByChallanDateDesc(user);
        List<Map<String, Object>> results = new ArrayList<>();

        for (DeliveryChallan dc : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", dc.getId());
            map.put("challanNumber", dc.getChallanNumber());
            map.put("customerName", dc.getCustomer() != null ? dc.getCustomer().getCustomerName() : "N/A");
            map.put("challanDate", dc.getChallanDate() != null ? dc.getChallanDate().toString() : "");
            map.put("dispatchMode", dc.getDispatchMode() != null ? dc.getDispatchMode() : "Transport");
            map.put("vehicleNumber", dc.getVehicleNumber() != null ? dc.getVehicleNumber() : "-");
            map.put("status", dc.getStatus());
            results.add(map);
        }
        return results;
    }

    @Transactional
    public ApiResponse<Map<String, Object>> createChallan(Long customerId, String dispatchMode, String vehicleNumber, String notes, List<Map<String, Object>> items) {
        User user = securityContextUtil.getLoggedInUser();
        if (customerId == null) {
            return ResponseUtil.badRequest("Party / Customer is required");
        }

        Optional<Customer> custOpt = customerRepository.findByIdAndUser(customerId, user);
        if (custOpt.isEmpty()) {
            return ResponseUtil.notFound("Customer not found");
        }

        DeliveryChallan dc = new DeliveryChallan();
        dc.setUser(user);
        dc.setCustomer(custOpt.get());
        dc.setChallanDate(LocalDate.now());
        dc.setDispatchMode(dispatchMode != null ? dispatchMode : "Road Transport");
        dc.setVehicleNumber(vehicleNumber);
        dc.setNotes(notes);
        dc.setStatus("DISPATCHED");

        long count = deliveryChallanRepository.countByUser(user) + 1;
        String cNum = "DC-" + LocalDate.now().getYear() + "-" + String.format("%04d", count);
        dc.setChallanNumber(cNum);

        if (items != null) {
            for (Map<String, Object> itemMap : items) {
                Long prodId = Long.valueOf(itemMap.get("productId").toString());
                Integer qty = Integer.valueOf(itemMap.get("quantity").toString());

                Optional<Product> prodOpt = productRepository.findByIdAndUser(prodId, user);
                if (prodOpt.isPresent()) {
                    Product prod = prodOpt.get();
                    DeliveryChallanItem item = new DeliveryChallanItem();
                    item.setDeliveryChallan(dc);
                    item.setProduct(prod);
                    item.setQuantity(qty);
                    item.setDescription(itemMap.getOrDefault("description", "").toString());
                    dc.addItem(item);

                    // Physical dispatch deducts available stock
                    if (prod.getCurrentStock() != null) {
                        prod.setCurrentStock(prod.getCurrentStock() - qty);
                        productRepository.save(prod);
                    }
                }
            }
        }

        DeliveryChallan saved = deliveryChallanRepository.save(dc);
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", saved.getId());
        resp.put("challanNumber", saved.getChallanNumber());
        return ResponseUtil.success("Delivery Challan generated and inventory dispatched!", resp);
    }
}
