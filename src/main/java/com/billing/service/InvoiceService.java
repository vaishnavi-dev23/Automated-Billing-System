package com.billing.service;

import com.billing.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billing.dto.InvoiceDto;
import com.billing.dto.InvoiceItemDto;

import com.billing.entity.Customer;
import com.billing.entity.Product;
import com.billing.entity.Invoice;
import com.billing.entity.InvoiceItem;
import com.billing.entity.User;

import com.billing.enums.InvoiceStatus;
import com.billing.enums.PaymentStatus;

import com.billing.repository.CustomerRepository;
import com.billing.repository.ProductRepository;
import com.billing.repository.InvoiceRepository;
import com.billing.repository.InvoiceItemRepository;
import com.billing.repository.UserRepository;

@Service
public class InvoiceService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    private final UserRepository userRepository;

    public InvoiceService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            InvoiceRepository invoiceRepository,
            InvoiceItemRepository invoiceItemRepository,
            UserRepository userRepository) {

        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceItemRepository = invoiceItemRepository;
        this.userRepository = userRepository;
    }

    // Generate unique invoice number
    private String generateInvoiceNumber() {

        String invoiceNumber;

        do {
            invoiceNumber = "INV-" +
                    UUID.randomUUID()
                    .toString().substring(0, 8).toUpperCase();

        } while (invoiceRepository.existsByInvoiceNumber(invoiceNumber));

        return invoiceNumber;
    }

    // Create invoice
    @Transactional
    public Invoice createInvoice(InvoiceDto invoiceDto, String email) {

        Customer customer = customerRepository
                .findById(invoiceDto.getCustomerId())
                .orElseThrow(() -> new BusinessException("Customer not found"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (invoiceDto.getItems() == null || invoiceDto.getItems().isEmpty()) {
            throw new RuntimeException("Invoice must contain at least one product");
        }

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setCustomer(customer);
        invoice.setCreatedBy(user);
        invoice.setInvoiceStatus(InvoiceStatus.DRAFT);
        invoice.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalDiscount = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        BigDecimal grandTotal = BigDecimal.ZERO;

        invoice = invoiceRepository.save(invoice);

        for (InvoiceItemDto itemDto : invoiceDto.getItems()) {

            Product product = productRepository
                    .findById(itemDto.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (!product.isActive()) {
                throw new RuntimeException("Product is inactive");
            }

            if (itemDto.getQuantity() == null || itemDto.getQuantity() <= 0) {
                throw new RuntimeException("Invalid quantity");
            }

            if (product.getStockQuantity() < itemDto.getQuantity()) {
                throw new BusinessException("Insufficient stock");
            }

            // Calculate item subtotal
            BigDecimal itemSubtotal = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemDto.getQuantity()));

            BigDecimal discount = itemDto.getDiscountAmount();

            if (discount == null) {
                discount = BigDecimal.ZERO;
            }

            if (discount.signum() < 0 ||
                    discount.compareTo(itemSubtotal) > 0) {

                throw new BusinessException("Invalid discount amount");
            }

            // Calculate GST and line total
            BigDecimal taxableAmount = itemSubtotal.subtract(discount);

            BigDecimal gst = taxableAmount.multiply(product.getGstRate())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal lineTotal = taxableAmount.add(gst);

            // Save invoice item
            InvoiceItem invoiceItem = new InvoiceItem();

            invoiceItem.setInvoice(invoice);
            invoiceItem.setProduct(product);
            invoiceItem.setProductName(product.getProductName());
            invoiceItem.setQuantity(itemDto.getQuantity());
            invoiceItem.setUnitPrice(product.getUnitPrice());
            invoiceItem.setDiscountAmount(discount);
            invoiceItem.setGstRate(product.getGstRate());
            invoiceItem.setGstAmount(gst);
            invoiceItem.setLineTotal(lineTotal);

            invoiceItemRepository.save(invoiceItem);

            // Update product stock
            product.setStockQuantity(
                    product.getStockQuantity() - itemDto.getQuantity());

            productRepository.save(product);

            // Calculate invoice totals
            subtotal = subtotal.add(itemSubtotal);
            totalDiscount = totalDiscount.add(discount);
            totalGst = totalGst.add(gst);
            grandTotal = grandTotal.add(lineTotal);
        }

        // Save final invoice
        invoice.setSubtotal(subtotal);
        invoice.setDiscountAmount(totalDiscount);
        invoice.setGstAmount(totalGst);
        invoice.setGrandTotal(grandTotal);
        invoice.setPaidAmount(BigDecimal.ZERO);

        invoice.setInvoiceStatus(InvoiceStatus.ISSUED);
        invoice.setPaymentStatus(PaymentStatus.PENDING);

        return invoiceRepository.save(invoice);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Invoice not found"));
    }

    public List<InvoiceItem> getInvoiceItems(Long invoiceId) {
        return invoiceItemRepository.findByInvoiceId(invoiceId);
    } 
    
    public List<Invoice> searchInvoices(String keyword) {

        return invoiceRepository
                .findByInvoiceNumberContainingIgnoreCaseOrCustomer_FullNameContainingIgnoreCase(
                        keyword, keyword);
    }
    
    public List<Invoice> filterByPaymentStatus(
            PaymentStatus paymentStatus) {

        return invoiceRepository.findByPaymentStatus(paymentStatus);
    }
    
}