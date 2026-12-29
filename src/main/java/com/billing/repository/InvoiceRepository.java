package com.billing.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.billing.entity.Invoice;
import com.billing.enums.PaymentStatus;
import com.billing.enums.InvoiceStatus;
import java.time.LocalDateTime;
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    boolean existsByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByCustomerId(Long customerId);

    List<Invoice> findByPaymentStatus(PaymentStatus paymentStatus);

    List<Invoice> findByInvoiceStatus(InvoiceStatus invoiceStatus);
    List<Invoice> findByInvoiceNumberContainingIgnoreCase(
            String invoiceNumber);
    
    List<Invoice> findByCustomer_FullNameContainingIgnoreCase(
            String fullName);
    
    List<Invoice> findByInvoiceNumberContainingIgnoreCaseOrCustomer_FullNameContainingIgnoreCase(
            String invoiceNumber, String fullName);
    
    List<Invoice> findByInvoiceDateGreaterThanEqualAndInvoiceDateLessThan(
            LocalDateTime startDate,
            LocalDateTime endDate);
}