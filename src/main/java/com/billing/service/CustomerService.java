package com.billing.service;

import java.util.List;
import com.billing.exception.BusinessException;
import org.springframework.stereotype.Service;
import com.billing.repository.InvoiceRepository;
import com.billing.entity.Customer;
import com.billing.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    
    public CustomerService(
            CustomerRepository customerRepository,
            InvoiceRepository invoiceRepository) {

        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer saveCustomer(Customer customer) {

        if (customer.getFullName() == null ||
                customer.getFullName().isBlank()) {
            throw new BusinessException("Customer name is required");
        }

        if (customer.getMobileNumber() == null ||
                !customer.getMobileNumber().matches("[0-9]{10}")) {
            throw new BusinessException(
                    "Enter a valid 10-digit mobile number");
        }

        return customerRepository.save(customer);
    }

    public Customer getCustomerById(Long id) {

        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException("Customer not found"));
    }

    public void deleteCustomer(Long id) {

        if (!invoiceRepository.findByCustomerId(id).isEmpty()) {
            throw new BusinessException(
                    "Cannot delete customer with existing invoices");
        }

        customerRepository.deleteById(id);
    }
    public List<Customer> searchCustomers(String keyword) {
        return customerRepository
                .findByFullNameContainingIgnoreCase(keyword);
    }
}