package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.constant.StatusResponse;
import com.ambika.invoiceSaas.entity.Product;
import com.ambika.invoiceSaas.repository.ProductRepository;
import com.ambika.invoiceSaas.request.ProductRequest;
import com.ambika.invoiceSaas.response.ApiResponse;
import com.ambika.invoiceSaas.response.ProductResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    public ApiResponse<ProductResponse> createProduct(ProductRequest request) {
        logger.info("Creating new product with SKU: {}", request.getSku());
        ApiResponse<ProductResponse> response = new ApiResponse<>();

        try {
            Product product = new Product();
            product.setSku(request.getSku());
            product.setProductName(request.getProductName());
            product.setCategory(request.getCategory());
            product.setBrand(request.getBrand());
            product.setUnit(request.getUnit());
            product.setProductType(request.getProductType());
            product.setSellingPrice(request.getSellingPrice());
            product.setCostPrice(request.getCostPrice());
            product.setGstPercentage(request.getGstPercentage());
            product.setHsnCode(request.getHsnCode());
            product.setOpeningStock(request.getOpeningStock());
            product.setCurrentStock(request.getOpeningStock()); // Initialize current stock
            product.setReorderLevel(request.getReorderLevel());
            product.setTrackInventory(request.getTrackInventory());
            product.setDescription(request.getDescription());
            product.setStatus("Active");

            Product saved = productRepository.save(product);

            if (saved.getId() != null) {
                logger.info("Product created successfully with ID: {}", saved.getId());
                
                ProductResponse productResponse = new ProductResponse();
                productResponse.setId(String.valueOf(saved.getId()));
                productResponse.setSku(saved.getSku());
                productResponse.setProductName(saved.getProductName());
                productResponse.setCategory(saved.getCategory());
                productResponse.setSellingPrice(saved.getSellingPrice());
                productResponse.setGstPercentage(saved.getGstPercentage());
                productResponse.setStockQty(saved.getCurrentStock() != null ? saved.getCurrentStock() : saved.getOpeningStock());
                productResponse.setStatus(saved.getStatus());

                response.setStatus(StatusResponse.STATUS_201);
                response.setSuccess(StatusResponse.SUCCESS);
                response.setMessage("Product created successfully");
                response.setData(productResponse);
                response.setTimestamp(LocalDateTime.now().toString());
                
                return response;
            }

        } catch (Exception e) {
            logger.error("Error creating product: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to create product: " + e.getMessage());
            response.setTimestamp(LocalDateTime.now().toString());
        }

        return response;
    }

    public ApiResponse<List<ProductResponse>> getAllProducts() {
        logger.info("Fetching all products");
        ApiResponse<List<ProductResponse>> response = new ApiResponse<>();
        
        try {
            List<ProductResponse> products = productRepository.findAll().stream().map(saved -> {
                ProductResponse productResponse = new ProductResponse();
                productResponse.setId(String.valueOf(saved.getId()));
                productResponse.setSku(saved.getSku());
                productResponse.setProductName(saved.getProductName());
                productResponse.setCategory(saved.getCategory());
                productResponse.setSellingPrice(saved.getSellingPrice());
                productResponse.setGstPercentage(saved.getGstPercentage());
                productResponse.setStockQty(saved.getCurrentStock() != null ? saved.getCurrentStock() : saved.getOpeningStock());
                productResponse.setStatus(saved.getStatus());
                return productResponse;
            }).collect(Collectors.toList());
            
            response.setStatus(StatusResponse.STATUS_200);
            response.setSuccess(StatusResponse.SUCCESS);
            response.setMessage("Products retrieved successfully");
            response.setData(products);
            response.setTimestamp(LocalDateTime.now().toString());
            
        } catch (Exception e) {
            logger.error("Error fetching products: {}", e.getMessage(), e);
            response.setStatus(StatusResponse.STATUS_500);
            response.setSuccess(StatusResponse.FAILED);
            response.setMessage("Failed to fetch products");
            response.setTimestamp(LocalDateTime.now().toString());
        }
        
        return response;
    }
}
