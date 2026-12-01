package com.ambika.invoiceSaas.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class PurchaseItemRequest {
    private Long productId;
    @NotBlank(message = "Item description is required")
    private String description;
    @NotNull(message = "Quantity is required")
    private Integer quantity;
    @NotNull(message = "Purchase price is required")
    private Double purchasePrice;
    private Double gstPercentage = 0.0;

    public PurchaseItemRequest() {}

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(Double purchasePrice) { this.purchasePrice = purchasePrice; }

    public Double getGstPercentage() { return gstPercentage; }
    public void setGstPercentage(Double gstPercentage) { this.gstPercentage = gstPercentage; }
}
