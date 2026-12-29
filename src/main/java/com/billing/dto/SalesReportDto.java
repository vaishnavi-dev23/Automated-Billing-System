package com.billing.dto;

import java.math.BigDecimal;

public class SalesReportDto {

    private long totalInvoices;

    private BigDecimal totalSales = BigDecimal.ZERO;

    private BigDecimal totalDiscount = BigDecimal.ZERO;

    private BigDecimal totalGst = BigDecimal.ZERO;

    private BigDecimal totalReceived = BigDecimal.ZERO;

    private BigDecimal totalOutstanding = BigDecimal.ZERO;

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

	public BigDecimal getTotalDiscount() {
		return totalDiscount;
	}

	public void setTotalDiscount(BigDecimal totalDiscount) {
		this.totalDiscount = totalDiscount;
	}

	public BigDecimal getTotalGst() {
		return totalGst;
	}

	public void setTotalGst(BigDecimal totalGst) {
		this.totalGst = totalGst;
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