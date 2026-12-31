package com.trash.ecommerce.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductInteractionResponseDTO {
    private Long id;
    private Long userId;
    private String userEmail;
    private String userFullName;
    private Long productId;
    private String productName;
    private LocalDateTime createdAt;
}
