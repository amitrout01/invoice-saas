package com.ambika.invoiceSaas.response;

import com.ambika.invoiceSaas.entity.Product;

public class ProductResponse {

	private String id;
	private String sku;
	private String productName;
	private String category;
	private String brand;
	private String unit;
	private String productType;
	private Double sellingPrice;
	private Double costPrice;
	private Double gstPercentage;
	private Double discountPercentage;
	private String hsnCode;
	private Integer stockQty;
	private Integer reorderLevel;
	private String description;
	private String status;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSku() {
		return sku;
	}

	public void setSku(String sku) {
		this.sku = sku;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public Double getSellingPrice() {
		return sellingPrice;
	}

	public void setSellingPrice(Double sellingPrice) {
		this.sellingPrice = sellingPrice;
	}

	public Double getGstPercentage() {
		return gstPercentage;
	}

	public void setGstPercentage(Double gstPercentage) {
		this.gstPercentage = gstPercentage;
	}

	public String getBrand() { return brand; }
	public void setBrand(String brand) { this.brand = brand; }

	public String getUnit() { return unit; }
	public void setUnit(String unit) { this.unit = unit; }

	public String getProductType() { return productType; }
	public void setProductType(String productType) { this.productType = productType; }

	public Double getCostPrice() { return costPrice; }
	public void setCostPrice(Double costPrice) { this.costPrice = costPrice; }

	public Double getDiscountPercentage() { return discountPercentage; }
	public void setDiscountPercentage(Double discountPercentage) { this.discountPercentage = discountPercentage; }

	public String getHsnCode() { return hsnCode; }
	public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }

	public Integer getReorderLevel() { return reorderLevel; }
	public void setReorderLevel(Integer reorderLevel) { this.reorderLevel = reorderLevel; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Integer getStockQty() {
		return stockQty;
	}

	public void setStockQty(Integer stockQty) {
		this.stockQty = stockQty;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "ProductResponse [id=" + id + ", sku=" + sku + ", productName=" + productName + ", category=" + category
				+ ", sellingPrice=" + sellingPrice + ", gstPercentage=" + gstPercentage + ", stockQty=" + stockQty
				+ ", status=" + status + "]";
	}

}
