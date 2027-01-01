package com.trash.ecommerce.controller;

import com.trash.ecommerce.dto.OrderResponseDTO;
import com.trash.ecommerce.exception.FindingUserError;
import com.trash.ecommerce.exception.OrderValidException;
import com.trash.ecommerce.exception.PaymentException;
import com.trash.ecommerce.exception.ProductQuantityValidation;
import com.trash.ecommerce.service.OrderService;
import com.trash.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private static final Logger logger = LoggerFactory.getLogger(InternalOrderController.class);
    private static final long DEFAULT_COD_PAYMENT_METHOD_ID = 1L;
    private static final String DEFAULT_DELIVERY_TYPE = "STANDARD";
    private static final String KEY_SUCCESS = "success";
    private static final String KEY_ERROR = "error";

    private final OrderService orderService;
    private final UserService userService;

    @PostMapping("/live")
    public ResponseEntity<Map<String, Object>> receiveLiveOrder(
            @RequestBody Map<String, Object> payload,
            HttpServletRequest httpRequest) {
        try {
            if (payload == null
                    || payload.get("buyerId") == null
                    || payload.get("productId") == null
                    || payload.get("quantity") == null) {
                return ResponseEntity.badRequest().body(Map.of(
                        KEY_SUCCESS, false,
                        KEY_ERROR, "Missing buyerId, productId, or quantity"
                ));
            }

            Long buyerId = Long.valueOf(payload.get("buyerId").toString());
            Long productId = Long.valueOf(payload.get("productId").toString());
            Long quantity = Long.valueOf(payload.get("quantity").toString());

            logger.info("Received live order from Gateway: buyerId={}, productId={}, quantity={}", buyerId, productId, quantity);

            String ipAddress = userService.getClientIpAddress(httpRequest);
            OrderResponseDTO order = orderService.createBuyNowOrder(
                    buyerId,
                    productId,
                    quantity,
                    DEFAULT_COD_PAYMENT_METHOD_ID,
                    null,
                    null,
                    DEFAULT_DELIVERY_TYPE,
                    null,
                    null,
                    ipAddress
            );

            Map<String, Object> responseBody = new LinkedHashMap<>();
            responseBody.put(KEY_SUCCESS, true);
            responseBody.put("orderId", order.getId());
            responseBody.put("orderNumber", order.getOrderNumber());
            responseBody.put("status", order.getStatus() != null ? order.getStatus().name() : null);
            responseBody.put("message", "Live order created successfully");
            return ResponseEntity.ok(responseBody);
        } catch (ProductQuantityValidation e) {
            logger.warn("Out of stock for live order: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    KEY_SUCCESS, false,
                    KEY_ERROR, e.getMessage()
            ));
        } catch (OrderValidException | FindingUserError | PaymentException | IllegalArgumentException e) {
            logger.warn("Invalid live order request: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    KEY_SUCCESS, false,
                    KEY_ERROR, e.getMessage()
            ));
        } catch (Exception e) {
            logger.error("Error processing live order", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    KEY_SUCCESS, false,
                    KEY_ERROR, "Failed to process live order"
            ));
        }
    }
}
