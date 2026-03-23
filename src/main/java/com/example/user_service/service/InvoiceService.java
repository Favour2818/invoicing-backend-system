package com.example.user_service.service;

import com.example.user_service.dto.InvoiceRequest;
import com.example.user_service.entity.*;
import com.example.user_service.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    @Transactional
    public Invoice createInvoice(InvoiceRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username).orElseThrow();

        // Build the main invoice
        Invoice invoice = Invoice.builder()
                .user(user)
                .customerId(request.getCustomerId()) // Now correctly mapped
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .address(request.getAddress())
                .note(request.getNote())
                .shipping(request.getShipping() != null ? request.getShipping() : 0.0)
                .createdAt(LocalDateTime.now())
                .build();

        // Process line items
        List<InvoiceItem> items = request.getProducts().stream().map(req -> {
            Product p = productRepository.findById(req.getId()).orElseThrow();
            double price = p.getPrice();
            double disc = req.getDiscount() != null ? req.getDiscount() : 0.0;
            double lineTotal = (price * req.getQuantity()) - disc;

            return InvoiceItem.builder()
                    .product(p)
                    .quantity(req.getQuantity())
                    .unitPrice(price)
                    .discount(disc)
                    .subTotal(lineTotal)
                    .invoice(invoice)
                    .build();
        }).collect(Collectors.toList());


        double subtotal = items.stream().mapToDouble(InvoiceItem::getSubTotal).sum();
        double vat = subtotal * 0.15; // 15% VAT

        invoice.setItems(items);
        invoice.setSubtotal(subtotal);
        invoice.setVat(vat);
        invoice.setTotal(subtotal + vat + invoice.getShipping());

        return invoiceRepository.save(invoice);
    }

    public Invoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id).orElseThrow();
    }
}