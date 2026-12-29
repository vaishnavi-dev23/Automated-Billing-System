package com.billing.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.billing.entity.InvoiceItem;

public interface InvoiceItemRepository
        extends JpaRepository<InvoiceItem, Long> {

    List<InvoiceItem> findByInvoiceId(Long invoiceId);

    List<InvoiceItem> findByProductId(Long productId);
}