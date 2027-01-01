package com.trash.ecommerce.controller;

import com.trash.ecommerce.entity.Order;
import com.trash.ecommerce.entity.OrderStatus;
import com.trash.ecommerce.entity.Users;
import com.trash.ecommerce.exception.GlobalExceptionHandler;
import com.trash.ecommerce.repository.OrderRepository;
import com.trash.ecommerce.repository.ProductRepository;
import com.trash.ecommerce.service.EventPublisher;
import com.trash.ecommerce.service.JwtService;
import com.trash.ecommerce.service.NotificationService;
import com.trash.ecommerce.service.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KCPM18OrderStatusGuardTest {

    @Mock
    private JwtService jwtService;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private EventPublisher eventPublisher;

    private MockMvc sellerMockMvc;
    private MockMvc orderMockMvc;

    @BeforeEach
    void setUp() {
        SellerController sellerController = new SellerController();
        ReflectionTestUtils.setField(sellerController, "jwtService", jwtService);
        ReflectionTestUtils.setField(sellerController, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(sellerController, "notificationService", notificationService);
        ReflectionTestUtils.setField(sellerController, "eventPublisher", eventPublisher);
        sellerMockMvc = MockMvcBuilders.standaloneSetup(sellerController).build();

        OrderServiceImpl orderService = new OrderServiceImpl();
        ReflectionTestUtils.setField(orderService, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(orderService, "productRepository", productRepository);
        ReflectionTestUtils.setField(orderService, "notificationService", notificationService);
        ReflectionTestUtils.setField(orderService, "eventPublisher", eventPublisher);

        OrderController orderController = new OrderController();
        ReflectionTestUtils.setField(orderController, "jwtService", jwtService);
        ReflectionTestUtils.setField(orderController, "orderService", orderService);
        orderMockMvc = MockMvcBuilders.standaloneSetup(orderController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Order order(Long orderId, OrderStatus status, Users buyer, Users seller) {
        Order o = new Order();
        o.setId(orderId);
        o.setStatus(status);
        o.setUser(buyer);
        o.setSeller(seller);
        o.setMasterOrder(false);
        return o;
    }

    private Users user(Long id) {
        Users u = new Users();
        u.setId(id);
        return u;
    }

    @Test
    void sellerEndpointRejectsShippedToFinishedWith400() throws Exception {
        Order shipped = order(101L, OrderStatus.SHIPPED, user(1L), user(4L));
        when(jwtService.extractId("Bearer seller01")).thenReturn(4L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(shipped));

        sellerMockMvc.perform(put("/api/seller/orders/101/status")
                        .param("status", "FINISHED")
                        .header("Authorization", "Bearer seller01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid status transition from SHIPPED to FINISHED"));

        assertEquals(OrderStatus.SHIPPED, shipped.getStatus());
        assertNull(shipped.getBuyerConfirmedAt());
        verify(orderRepository, never()).save(any());
        verifyNoInteractions(notificationService, eventPublisher);
    }

    @Test
    void orderEndpointRejectsSellerShippedToFinishedWith400() throws Exception {
        Order shipped = order(101L, OrderStatus.SHIPPED, user(1L), user(4L));
        when(jwtService.extractId("Bearer seller01")).thenReturn(4L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(shipped));

        orderMockMvc.perform(put("/api/orders/101/status")
                        .param("status", "FINISHED")
                        .header("Authorization", "Bearer seller01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Invalid status transition from SHIPPED to FINISHED"));

        assertEquals(OrderStatus.SHIPPED, shipped.getStatus());
        assertNull(shipped.getBuyerConfirmedAt());
        verify(orderRepository, never()).save(any());
        verifyNoInteractions(notificationService, eventPublisher);
    }

    @Test
    void sellerEndpointAllowsPreparingToShipped() throws Exception {
        Order preparing = order(101L, OrderStatus.PREPARING, user(1L), user(4L));
        when(jwtService.extractId("Bearer seller01")).thenReturn(4L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(preparing));

        sellerMockMvc.perform(put("/api/seller/orders/101/status")
                        .param("status", "SHIPPED")
                        .header("Authorization", "Bearer seller01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.newStatus").value("SHIPPED"));

        assertEquals(OrderStatus.SHIPPED, preparing.getStatus());
        verify(orderRepository).save(preparing);
    }

    @Test
    void buyerCanConfirmShippedToFinishedAndSetsBuyerConfirmedAt() throws Exception {
        Order shipped = order(101L, OrderStatus.SHIPPED, user(1L), user(4L));
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(shipped));

        orderMockMvc.perform(put("/api/orders/101/status")
                        .param("status", "FINISHED")
                        .header("Authorization", "Bearer buyer01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đã xác nhận nhận hàng thành công"));

        assertEquals(OrderStatus.FINISHED, shipped.getStatus());
        assertNotNull(shipped.getBuyerConfirmedAt());
        verify(orderRepository).save(shipped);
    }

    @Test
    void buyerConfirmDoesNotOverwriteExistingBuyerConfirmedAt() throws Exception {
        Date originalConfirmedAt = Date.from(Instant.now().minus(3, ChronoUnit.HOURS));
        Order shipped = order(101L, OrderStatus.SHIPPED, user(1L), user(4L));
        shipped.setBuyerConfirmedAt(originalConfirmedAt);
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(shipped));

        orderMockMvc.perform(put("/api/orders/101/status")
                        .param("status", "FINISHED")
                        .header("Authorization", "Bearer buyer01"))
                .andExpect(status().isOk());

        assertEquals(originalConfirmedAt, shipped.getBuyerConfirmedAt());
    }
}
