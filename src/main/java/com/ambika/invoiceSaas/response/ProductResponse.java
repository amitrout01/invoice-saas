package com.ambika.invoiceSaas.response;

import com.ambika.invoiceSaas.entity.Product;

public class ProductResponse {

	private String id;
	private String sku;
	private String productName;
	private String category;
	private Double sellingPrice;
	private Double gstPercentage;
	private Integer stockQty;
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
