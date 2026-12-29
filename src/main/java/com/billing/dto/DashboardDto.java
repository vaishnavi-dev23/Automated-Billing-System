package com.billing.dto;

import java.math.BigDecimal;

public class DashboardDto {

    private long totalCustomers;
    private long totalProducts;
    private long totalInvoices;

    private BigDecimal totalSales = BigDecimal.ZERO;
    private BigDecimal totalReceived = BigDecimal.ZERO;
    private BigDecimal totalOutstanding = BigDecimal.ZERO;
	public long getTotalCustomers() {
		return totalCustomers;
	}
	public void setTotalCustomers(long totalCustomers) {
		this.totalCustomers = totalCustomers;
	}
	public long getTotalProducts() {
		return totalProducts;
	}
	public void setTotalProducts(long totalProducts) {
		this.totalProducts = totalProducts;
	}
	public long getTotalInvoices() {
		return totalInvoices;
	}
	public void setTotalInvoices(long totalInvoices) {
		this.totalInvoices = totalInvoices;
	}
	public BigDecimal getTotalSales() {
		return totalSales;
	}
	public void setTotalSales(BigDecimal totalSales) {
		this.totalSales = totalSales;
	}
	public BigDecimal getTotalReceived() {
		return totalReceived;
	}
	public void setTotalReceived(BigDecimal totalReceived) {
		this.totalReceived = totalReceived;
	}
	public BigDecimal getTotalOutstanding() {
		return totalOutstanding;
	}
	public void setTotalOutstanding(BigDecimal totalOutstanding) {
		this.totalOutstanding = totalOutstanding;
	}
}