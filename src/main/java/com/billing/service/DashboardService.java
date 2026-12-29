package com.billing.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.billing.dto.DashboardDto;
import com.billing.entity.Invoice;
import com.billing.enums.InvoiceStatus;
import com.billing.repository.CustomerRepository;
import com.billing.repository.ProductRepository;
import com.billing.repository.InvoiceRepository;

@Service
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;

    public DashboardService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            InvoiceRepository invoiceRepository) {

        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public DashboardDto getDashboardStatistics() {

        DashboardDto dashboard = new DashboardDto();

        dashboard.setTotalCustomers(customerRepository.count());
        dashboard.setTotalProducts(productRepository.count());
        dashboard.setTotalInvoices(invoiceRepository.count());

        BigDecimal totalSales = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;

        for (Invoice invoice : invoiceRepository
                .findByInvoiceStatus(InvoiceStatus.ISSUED)) {

            totalSales = totalSales.add(invoice.getGrandTotal());
            totalReceived = totalReceived.add(invoice.getPaidAmount());
        }

        dashboard.setTotalSales(totalSales);
        dashboard.setTotalReceived(totalReceived);
        dashboard.setTotalOutstanding(
                totalSales.subtract(totalReceived));

        return dashboard;
    }
}