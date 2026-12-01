package com.ambika.invoiceSaas.response;

public class DashboardResponse {
    private long totalCustomers;
    private long totalProducts;
    private long totalInvoices;
    private double grossRevenue;
    private double totalRefunds;
    private double totalRevenue; // Net revenue
    private double toCollectAmount; // Total pending balance / udhari
    private double stockValue; // Total cost value of inventory
    private long lowStockCount; // Items with low stock
    private boolean hasCompany;
    private String companyName;

    public DashboardResponse() {}

    public DashboardResponse(long totalCustomers, long totalProducts, long totalInvoices, double grossRevenue, double totalRefunds, double totalRevenue, double toCollectAmount, double stockValue, long lowStockCount, boolean hasCompany, String companyName) {
        this.totalCustomers = totalCustomers;
        this.totalProducts = totalProducts;
        this.totalInvoices = totalInvoices;
        this.grossRevenue = grossRevenue;
        this.totalRefunds = totalRefunds;
        this.totalRevenue = totalRevenue;
        this.toCollectAmount = toCollectAmount;
        this.stockValue = stockValue;
        this.lowStockCount = lowStockCount;
        this.hasCompany = hasCompany;
        this.companyName = companyName;
    }

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }

    public long getTotalProducts() { return totalProducts; }
    public void setTotalProducts(long totalProducts) { this.totalProducts = totalProducts; }

    public long getTotalInvoices() { return totalInvoices; }
    public void setTotalInvoices(long totalInvoices) { this.totalInvoices = totalInvoices; }

    public double getGrossRevenue() { return grossRevenue; }
    public void setGrossRevenue(double grossRevenue) { this.grossRevenue = grossRevenue; }

    public double getTotalRefunds() { return totalRefunds; }
    public void setTotalRefunds(double totalRefunds) { this.totalRefunds = totalRefunds; }

    public double getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(double totalRevenue) { this.totalRevenue = totalRevenue; }

    public double getToCollectAmount() { return toCollectAmount; }
    public void setToCollectAmount(double toCollectAmount) { this.toCollectAmount = toCollectAmount; }

    public double getStockValue() { return stockValue; }
    public void setStockValue(double stockValue) { this.stockValue = stockValue; }

    public long getLowStockCount() { return lowStockCount; }
    public void setLowStockCount(long lowStockCount) { this.lowStockCount = lowStockCount; }

    public boolean isHasCompany() { return hasCompany; }
    public void setHasCompany(boolean hasCompany) { this.hasCompany = hasCompany; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
}
