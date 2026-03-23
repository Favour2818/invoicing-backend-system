package com.example.user_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class InvoiceRequest {
    @JsonProperty("customer_id")
    private String customerId; // Changed from Long to String

    private String name;
    private String email;
    private String phone;
    private String address;
    private String note;
    private Double shipping;

    private List<ProductItemRequest> products;

    @Data
    public static class ProductItemRequest {
        private Long id;
        private Integer quantity;
        @JsonProperty("unit_price")
        private Double unitPrice;
        private Double discount;
    }
}