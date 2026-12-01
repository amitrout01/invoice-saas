package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Product;
import com.ambika.invoiceSaas.entity.User;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.request.ProductRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.ProductResponse;
import com.ambika.invoiceSaas.security.SecurityContextUtil;
import com.ambika.invoiceSaas.util.ResponseUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private SecurityContextUtil securityContextUtil;

    public String getCurrentUserEmail() {
        User user = securityContextUtil.getLoggedInUser();
        return user != null ? user.getEmail() : "anonymous";
    }

    @CacheEvict(value = "productsList", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<ProductResponse> createProduct(ProductRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Creating new product with SKU: {} for user: {}", request.getSku(), user != null ? user.getEmail() : "anonymous");

        try {
            Product product = new Product();
            product.setUser(user);
            product.setSku(request.getSku());
            product.setProductName(request.getProductName());
            product.setCategory(request.getCategory());
            product.setBrand(request.getBrand());
            product.setUnit(request.getUnit() != null ? request.getUnit() : "Pcs");
            product.setProductType(request.getProductType() != null ? request.getProductType() : "Goods");
            product.setSellingPrice(request.getSellingPrice());
            product.setCostPrice(request.getCostPrice() != null ? request.getCostPrice() : 0.0);
            product.setGstPercentage(request.getGstPercentage() != null ? request.getGstPercentage() : 18.0);
            product.setDiscountPercentage(request.getDiscountPercentage() != null ? request.getDiscountPercentage() : 0.0);
            product.setHsnCode(request.getHsnCode());
            product.setOpeningStock(request.getOpeningStock() != null ? request.getOpeningStock() : 0);
            product.setCurrentStock(request.getOpeningStock() != null ? request.getOpeningStock() : 0);
            product.setReorderLevel(request.getReorderLevel() != null ? request.getReorderLevel() : 0);
            product.setTrackInventory(request.getTrackInventory() != null ? request.getTrackInventory() : true);
            product.setDescription(request.getDescription());
            product.setStatus("Active");

            Product saved = productRepository.save(product);
            return ResponseUtil.created("Product created successfully", mapToResponse(saved));

        } catch (Exception e) {
            logger.error("Error creating product: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to create product: " + e.getMessage());
        }
    }

    @CacheEvict(value = "productsList", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<ProductResponse> updateProduct(Long id, ProductRequest request) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Product> prodOpt = user != null ? productRepository.findByIdAndUser(id, user) : productRepository.findById(id);

        if (prodOpt.isEmpty()) {
            return ResponseUtil.notFound("Product not found with id: " + id);
        }

        try {
            Product product = prodOpt.get();
            product.setProductName(request.getProductName());
            product.setCategory(request.getCategory());
            product.setBrand(request.getBrand());
            product.setSellingPrice(request.getSellingPrice());
            if (request.getCostPrice() != null) product.setCostPrice(request.getCostPrice());
            if (request.getGstPercentage() != null) product.setGstPercentage(request.getGstPercentage());
            if (request.getDiscountPercentage() != null) product.setDiscountPercentage(request.getDiscountPercentage());
            if (request.getHsnCode() != null) product.setHsnCode(request.getHsnCode());
            if (request.getDescription() != null) product.setDescription(request.getDescription());
            if (request.getBrand() != null) product.setBrand(request.getBrand());
            if (request.getUnit() != null) product.setUnit(request.getUnit());
            if (request.getProductType() != null) product.setProductType(request.getProductType());
            if (request.getReorderLevel() != null) product.setReorderLevel(request.getReorderLevel());

            Product updated = productRepository.save(product);
            return ResponseUtil.success("Product updated successfully", mapToResponse(updated));
        } catch (Exception e) {
            logger.error("Error updating product: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to update product: " + e.getMessage());
        }
    }

    @Cacheable(value = "productsList", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<List<ProductResponse>> getAllProducts() {
        User user = securityContextUtil.getLoggedInUser();
        logger.info("Fetching all products for user: {}", user != null ? user.getEmail() : "all");

        try {
            List<Product> productsList = user != null ? productRepository.findByUser(user) : productRepository.findAll();
            List<ProductResponse> responses = productsList.stream().map(this::mapToResponse).collect(Collectors.toList());
            return ResponseUtil.success("Products retrieved successfully", responses);
        } catch (Exception e) {
            logger.error("Error fetching products: {}", e.getMessage(), e);
            return ResponseUtil.serverError("Failed to fetch products");
        }
    }

    public ApiResponse<ProductResponse> getProductById(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Product> prodOpt = user != null ? productRepository.findByIdAndUser(id, user) : productRepository.findById(id);

        if (prodOpt.isEmpty()) {
            return ResponseUtil.notFound("Product not found with id: " + id);
        }
        return ResponseUtil.success("Product details", mapToResponse(prodOpt.get()));
    }

    @CacheEvict(value = "productsList", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<ProductResponse> adjustStock(Long id, int quantityDelta, String reason) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Product> prodOpt = user != null ? productRepository.findByIdAndUser(id, user) : productRepository.findById(id);

        if (prodOpt.isEmpty()) {
            return ResponseUtil.notFound("Product not found with id: " + id);
        }

        Product product = prodOpt.get();
        int current = product.getCurrentStock() != null ? product.getCurrentStock() : 0;
        int newStock = current + quantityDelta;
        if (newStock < 0) {
            return ResponseUtil.badRequest("Cannot reduce stock below 0. Current stock is: " + current);
        }

        product.setCurrentStock(newStock);
        Product saved = productRepository.save(product);
        logger.info("Stock adjusted for product {} by {}: new stock = {}. Reason: {}", product.getProductName(), quantityDelta, newStock, reason);
        return ResponseUtil.success("Stock updated successfully to " + newStock, mapToResponse(saved));
    }

    @CacheEvict(value = "productsList", key = "#root.target.getCurrentUserEmail()")
    public ApiResponse<Void> deleteProduct(Long id) {
        User user = securityContextUtil.getLoggedInUser();
        Optional<Product> prodOpt = user != null ? productRepository.findByIdAndUser(id, user) : productRepository.findById(id);

        if (prodOpt.isEmpty()) {
            return ResponseUtil.notFound("Product not found with id: " + id);
        }
        productRepository.delete(prodOpt.get());
        return ResponseUtil.success("Product deleted successfully", null);
    }

    private ProductResponse mapToResponse(Product saved) {
        ProductResponse productResponse = new ProductResponse();
        productResponse.setId(String.valueOf(saved.getId()));
        productResponse.setSku(saved.getSku());
        productResponse.setProductName(saved.getProductName());
        productResponse.setCategory(saved.getCategory());
        productResponse.setBrand(saved.getBrand());
        productResponse.setUnit(saved.getUnit());
        productResponse.setProductType(saved.getProductType());
        productResponse.setSellingPrice(saved.getSellingPrice());
        productResponse.setCostPrice(saved.getCostPrice());
        productResponse.setGstPercentage(saved.getGstPercentage());
        productResponse.setDiscountPercentage(saved.getDiscountPercentage() != null ? saved.getDiscountPercentage() : 0.0);
        productResponse.setHsnCode(saved.getHsnCode());
        productResponse.setReorderLevel(saved.getReorderLevel());
        productResponse.setDescription(saved.getDescription());
        productResponse.setStockQty(saved.getCurrentStock() != null ? saved.getCurrentStock() : saved.getOpeningStock());
        productResponse.setStatus(saved.getStatus());
        return productResponse;
    }
}
