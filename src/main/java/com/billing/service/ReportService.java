package com.billing.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.billing.dto.SalesReportDto;
import com.billing.entity.Invoice;
import com.billing.enums.InvoiceStatus;
import com.billing.repository.InvoiceRepository;

@Service
public class ReportService {

    private final InvoiceRepository invoiceRepository;

    public ReportService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public SalesReportDto generateSalesReport(
            LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Invalid date range");
        }

        List<Invoice> invoices = invoiceRepository
                .findByInvoiceDateGreaterThanEqualAndInvoiceDateLessThan(
                        startDate.atStartOfDay(),
                        endDate.plusDays(1).atStartOfDay());

        SalesReportDto report = new SalesReportDto();

        long totalInvoices = 0;

        BigDecimal totalSales = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;

        for (Invoice invoice : invoices) {

            if (invoice.getInvoiceStatus() != InvoiceStatus.ISSUED) {
                continue;
            }

            totalInvoices++;

            totalSales = totalSales.add(invoice.getGrandTotal());

            totalDiscount = totalDiscount.add(
                    invoice.getDiscountAmount());

            totalGst = totalGst.add(invoice.getGstAmount());

            totalReceived = totalReceived.add(
                    invoice.getPaidAmount());
        }

        report.setTotalInvoices(totalInvoices);
        report.setTotalSales(totalSales);
        report.setTotalDiscount(totalDiscount);
        report.setTotalGst(totalGst);
        report.setTotalReceived(totalReceived);

        report.setTotalOutstanding(
                totalSales.subtract(totalReceived));

        return report;
    }
}