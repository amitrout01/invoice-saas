package com.ambika.invoiceSaas.response;

public class DashboardResponse {
    private long totalCustomers;
    private long totalProducts;
    private long totalInvoices;
    private double totalRevenue;

    public DashboardResponse(long totalCustomers, long totalProducts, long totalInvoices, double totalRevenue) {
        this.totalCustomers = totalCustomers;
        this.totalProducts = totalProducts;
        this.totalInvoices = totalInvoices;
        this.totalRevenue = totalRevenue;
    }

    public long getTotalCustomers() { return totalCustomers; }
    public long getTotalProducts() { return totalProducts; }
    public long getTotalInvoices() { return totalInvoices; }
    public double getTotalRevenue() { return totalRevenue; }
}
