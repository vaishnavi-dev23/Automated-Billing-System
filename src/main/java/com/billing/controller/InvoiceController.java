package com.billing.controller;

import java.security.Principal;
import com.billing.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.billing.enums.PaymentStatus;
import com.billing.dto.InvoiceDto;
import com.billing.dto.InvoiceItemDto;
import com.billing.service.CustomerService;
import com.billing.service.ProductService;
import com.billing.service.InvoiceService;

@Controller
@RequestMapping("/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;
    private final CustomerService customerService;
    private final ProductService productService;
    private final PaymentService paymentService;

    public InvoiceController(
            InvoiceService invoiceService,
            CustomerService customerService,
            ProductService productService,
            PaymentService paymentService) {

        this.invoiceService = invoiceService;
        this.customerService = customerService;
        this.productService = productService;
        this.paymentService = paymentService;
    }

    @GetMapping
    public String listInvoices(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            Model model) {

        if (keyword != null && !keyword.isBlank()) {

            model.addAttribute("invoices",
                    invoiceService.searchInvoices(keyword));

        } else if (paymentStatus != null) {

            model.addAttribute("invoices",
                    invoiceService.filterByPaymentStatus(paymentStatus));

        } else {

            model.addAttribute("invoices",
                    invoiceService.getAllInvoices());
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("paymentStatus", paymentStatus);
        model.addAttribute("paymentStatuses", PaymentStatus.values());

        return "invoices";
    }

    @GetMapping("/create")
    public String createInvoiceForm(Model model) {

        InvoiceDto invoiceDto = new InvoiceDto();
        invoiceDto.getItems().add(new InvoiceItemDto());

        model.addAttribute("invoiceDto", invoiceDto);

        model.addAttribute("customers",
                customerService.getAllCustomers());

        model.addAttribute("products",
                productService.getActiveProducts());

        return "invoice-form";
    }

    @PostMapping("/save")
    public String saveInvoice(
            @ModelAttribute InvoiceDto invoiceDto,
            Principal principal) {

        invoiceService.createInvoice(
                invoiceDto, principal.getName());

        return "redirect:/invoices";
    }

    @GetMapping("/view/{id}")
    public String viewInvoice(@PathVariable Long id, Model model) {

        model.addAttribute("invoice",
                invoiceService.getInvoiceById(id));

        model.addAttribute("items",
                invoiceService.getInvoiceItems(id));

        model.addAttribute("payments",
                paymentService.getPaymentsByInvoiceId(id));

        return "invoice-details";
    }
}