package com.billing.service;

import com.billing.repository.InvoiceItemRepository;
import java.util.List;
import com.billing.exception.BusinessException;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import com.billing.entity.Product;
import com.billing.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final InvoiceItemRepository invoiceItemRepository;
    
    public ProductService(
            ProductRepository productRepository,
            InvoiceItemRepository invoiceItemRepository) {

        this.productRepository = productRepository;
        this.invoiceItemRepository = invoiceItemRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product saveProduct(Product product) {

        if (product.getProductName() == null ||
                product.getProductName().isBlank()) {
            throw new BusinessException("Product name is required");
        }

        if (product.getProductCode() == null ||
                product.getProductCode().isBlank()) {
            throw new BusinessException("Product code is required");
        }

        if (product.getUnitPrice() == null ||
                product.getUnitPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Invalid product price");
        }

        if (product.getStockQuantity() == null ||
                product.getStockQuantity() < 0) {
            throw new BusinessException("Invalid stock quantity");
        }

        if (product.getGstRate() == null ||
                product.getGstRate().compareTo(BigDecimal.ZERO) < 0 ||
                product.getGstRate().compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new BusinessException("Invalid GST rate");
        }
        
        productRepository.findByProductCode(product.getProductCode())
        .ifPresent(existingProduct -> {

            if (!existingProduct.getId().equals(product.getId())) {
                throw new BusinessException(
                        "Product code already exists");
            }
        });

        return productRepository.save(product);
    }
    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElseThrow(() ->
                        new BusinessException("Product not found"));
    }

    public void deleteProduct(Long id) {

        if (!invoiceItemRepository.findByProductId(id).isEmpty()) {
            throw new BusinessException(
                    "Cannot delete product used in existing invoices");
        }

        productRepository.deleteById(id);
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository
                .findByProductNameContainingIgnoreCase(keyword);
    }

    public List<Product> getActiveProducts() {
        return productRepository.findByActiveTrue();
    }
}