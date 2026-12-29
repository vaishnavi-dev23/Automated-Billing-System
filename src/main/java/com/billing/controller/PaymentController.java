package com.billing.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import com.billing.dto.PaymentDto;
import com.billing.entity.Invoice;
import com.billing.enums.PaymentMethod;
import com.billing.service.InvoiceService;
import com.billing.service.PaymentService;

@Controller
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final InvoiceService invoiceService;

    public PaymentController(
            PaymentService paymentService,
            InvoiceService invoiceService) {

        this.paymentService = paymentService;
        this.invoiceService = invoiceService;
    }

    @GetMapping("/add/{invoiceId}")
    public String addPaymentForm(
            @PathVariable Long invoiceId, Model model) {

        Invoice invoice = invoiceService.getInvoiceById(invoiceId);

        PaymentDto paymentDto = new PaymentDto();
        paymentDto.setInvoiceId(invoiceId);

        model.addAttribute("invoice", invoice);
        model.addAttribute("paymentDto", paymentDto);
        model.addAttribute("paymentMethods", PaymentMethod.values());

        return "payment-form";
    }

    @PostMapping("/save")
    public String savePayment(
            @ModelAttribute PaymentDto paymentDto,
            Principal principal) {

        paymentService.recordPayment(
                paymentDto, principal.getName());

        return "redirect:/invoices/view/" + paymentDto.getInvoiceId();
    }
}