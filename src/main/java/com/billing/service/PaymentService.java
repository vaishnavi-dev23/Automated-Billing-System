package com.billing.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.billing.exception.BusinessException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.billing.dto.PaymentDto;
import com.billing.entity.Invoice;
import com.billing.entity.Payment;
import com.billing.entity.User;
import com.billing.enums.InvoiceStatus;
import com.billing.enums.PaymentStatus;
import com.billing.repository.PaymentRepository;
import com.billing.repository.InvoiceRepository;
import com.billing.repository.UserRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            InvoiceRepository invoiceRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.invoiceRepository = invoiceRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Payment recordPayment(PaymentDto paymentDto, String email) {

        Invoice invoice = invoiceRepository
                .findById(paymentDto.getInvoiceId())
                .orElseThrow(() ->
                        new BusinessException("Invoice not found"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new BusinessException("User not found"));

        if (invoice.getInvoiceStatus() != InvoiceStatus.ISSUED) {
            throw new BusinessException("Invoice is not issued");
        }

        BigDecimal amount = paymentDto.getAmount();

        if (amount == null || amount.signum() <= 0) {
            throw new BusinessException("Invalid payment amount");
        }

        amount = amount.setScale(2, RoundingMode.HALF_UP);

        if (amount.signum() <= 0) {
            throw new BusinessException("Invalid payment amount");
        }

        if (paymentDto.getPaymentMethod() == null) {
            throw new BusinessException("Select payment method");
        }

        BigDecimal dueAmount = invoice.getGrandTotal()
                .subtract(invoice.getPaidAmount());

        if (amount.compareTo(dueAmount) > 0) {
            throw new RuntimeException(
                    "Payment amount exceeds due amount");
        }

        Payment payment = new Payment();

        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentDto.getPaymentMethod());
        payment.setTransactionReference(
                paymentDto.getTransactionReference());
        payment.setReceivedBy(user);

        paymentRepository.save(payment);

        BigDecimal totalPaid = invoice.getPaidAmount().add(amount);

        invoice.setPaidAmount(totalPaid);

        if (totalPaid.compareTo(invoice.getGrandTotal()) == 0) {

            invoice.setPaymentStatus(PaymentStatus.PAID);

        } else {

            invoice.setPaymentStatus(PaymentStatus.PARTIALLY_PAID);
        }

        invoiceRepository.save(invoice);

        return payment;
    }
    
    public List<Payment> getPaymentsByInvoiceId(Long invoiceId) {

        return paymentRepository.findByInvoiceId(invoiceId);
    }
}