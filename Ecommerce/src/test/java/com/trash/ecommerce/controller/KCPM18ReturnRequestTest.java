package com.trash.ecommerce.controller;

import com.trash.ecommerce.entity.Order;
import com.trash.ecommerce.entity.OrderStatus;
import com.trash.ecommerce.entity.ReturnRequest;
import com.trash.ecommerce.entity.ReturnStatus;
import com.trash.ecommerce.entity.Role;
import com.trash.ecommerce.entity.Users;
import com.trash.ecommerce.repository.OrderRepository;
import com.trash.ecommerce.repository.ReturnRequestRepository;
import com.trash.ecommerce.repository.SellerApplicationRepository;
import com.trash.ecommerce.repository.UserRepository;
import com.trash.ecommerce.service.EventPublisher;
import com.trash.ecommerce.service.JwtService;
import com.trash.ecommerce.service.NotificationService;
import com.trash.ecommerce.service.ReturnServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KCPM18ReturnRequestTest {

    @Mock
    private ReturnRequestRepository returnRequestRepository;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SellerApplicationRepository sellerApplicationRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private EventPublisher eventPublisher;
    @Mock
    private JwtService jwtService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ReturnServiceImpl returnService = new ReturnServiceImpl();
        ReflectionTestUtils.setField(returnService, "returnRequestRepository", returnRequestRepository);
        ReflectionTestUtils.setField(returnService, "orderRepository", orderRepository);
        ReflectionTestUtils.setField(returnService, "userRepository", userRepository);
        ReflectionTestUtils.setField(returnService, "sellerApplicationRepository", sellerApplicationRepository);
        ReflectionTestUtils.setField(returnService, "notificationService", notificationService);
        ReflectionTestUtils.setField(returnService, "eventPublisher", eventPublisher);

        ReturnController returnController = new ReturnController();
        ReflectionTestUtils.setField(returnController, "returnService", returnService);
        ReflectionTestUtils.setField(returnController, "jwtService", jwtService);

        mockMvc = MockMvcBuilders.standaloneSetup(returnController).build();
        lenient().when(sellerApplicationRepository.findByUserId(any())).thenReturn(Optional.empty());
    }

    private Users user(Long id, String fullName, String roleName) {
        Users u = new Users();
        u.setId(id);
        u.setFullName(fullName);
        if (roleName != null) {
            Role role = new Role();
            role.setRoleName(roleName);
            u.setRoles(Set.of(role));
        }
        return u;
    }

    private Order finishedOrder(Long orderId, Users buyer, Users seller, BigDecimal totalPrice) {
        Order order = new Order();
        order.setId(orderId);
        order.setUser(buyer);
        order.setSeller(seller);
        order.setMasterOrder(false);
        order.setStatus(OrderStatus.FINISHED);
        order.setBuyerConfirmedAt(Date.from(Instant.now().minus(1, ChronoUnit.HOURS)));
        order.setTotalPrice(totalPrice);
        return order;
    }

    private ReturnRequest returnRequest(Long returnId, Users buyer, Users seller) {
        Order order = finishedOrder(101L, buyer, seller, new BigDecimal("50000.00"));
        ReturnRequest rr = new ReturnRequest();
        rr.setId(returnId);
        rr.setOrder(order);
        rr.setBuyer(buyer);
        rr.setSeller(seller);
        rr.setReasonCode("DAMAGED");
        rr.setRefundAmount(new BigDecimal("50000.00"));
        rr.setStatus(ReturnStatus.PENDING);
        return rr;
    }

    @Test
    void createReturnWithNegativeRefundAmountReturns400AndDoesNotSave() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(finishedOrder(101L, buyer, seller, new BigDecimal("50000.00"))));
        when(returnRequestRepository.existsByOrderId(101L)).thenReturn(false);
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(buyer));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Test","refundAmount":-1000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Số tiền hoàn phải lớn hơn 0 và không vượt quá tổng tiền đơn hàng"));

        verify(returnRequestRepository, never()).save(any());
        verifyNoInteractions(notificationService, eventPublisher);
    }

    @Test
    void createReturnWithZeroRefundAmountReturns400() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(finishedOrder(101L, buyer, seller, new BigDecimal("50000.00"))));
        when(returnRequestRepository.existsByOrderId(101L)).thenReturn(false);
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(buyer));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Test","refundAmount":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Số tiền hoàn phải lớn hơn 0 và không vượt quá tổng tiền đơn hàng"));

        verify(returnRequestRepository, never()).save(any());
        verifyNoInteractions(notificationService, eventPublisher);
    }

    @Test
    void createReturnWithRefundAmountExceedingTotalReturns400() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(finishedOrder(101L, buyer, seller, new BigDecimal("50000.00"))));
        when(returnRequestRepository.existsByOrderId(101L)).thenReturn(false);
        lenient().when(userRepository.findById(1L)).thenReturn(Optional.of(buyer));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Test","refundAmount":999999999}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Số tiền hoàn phải lớn hơn 0 và không vượt quá tổng tiền đơn hàng"));

        verify(returnRequestRepository, never()).save(any());
        verifyNoInteractions(notificationService, eventPublisher);
    }

    @Test
    void createReturnWithValidPartialExactAndOmittedRefundAmountReturns200() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(orderRepository.findById(101L)).thenReturn(Optional.of(finishedOrder(101L, buyer, seller, new BigDecimal("50000.00"))));
        when(returnRequestRepository.existsByOrderId(101L)).thenReturn(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(buyer));
        when(returnRequestRepository.save(any(ReturnRequest.class))).thenAnswer(inv -> {
            ReturnRequest rr = inv.getArgument(0);
            rr.setId(12L);
            return rr;
        });

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Partial","refundAmount":25000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.refundAmount").value(25000));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Exact","refundAmount":50000}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refundAmount").value(50000));

        mockMvc.perform(post("/api/returns")
                        .header("Authorization", "Bearer buyer01")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"orderId":101,"reasonCode":"DAMAGED","description":"Default full"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.refundAmount").value(50000.00));
    }

    @Test
    void getReturnByIdAllowsBuyerSellerAndAdminReturns200() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        Users admin = user(10L, "Admin One", "ADMIN");
        ReturnRequest rr = returnRequest(12L, buyer, seller);

        when(returnRequestRepository.findById(12L)).thenReturn(Optional.of(rr));
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(jwtService.extractId("Bearer seller01")).thenReturn(4L);
        when(jwtService.extractId("Bearer admin01")).thenReturn(10L);
        when(userRepository.findById(10L)).thenReturn(Optional.of(admin));

        mockMvc.perform(get("/api/returns/12").header("Authorization", "Bearer buyer01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12));

        mockMvc.perform(get("/api/returns/12").header("Authorization", "Bearer seller01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12));

        mockMvc.perform(get("/api/returns/12").header("Authorization", "Bearer admin01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12));
    }

    @Test
    void getReturnByIdDeniesUnrelatedBuyerWith403() throws Exception {
        Users buyer = user(1L, "Buyer One", "USER");
        Users seller = user(4L, "Seller One", "SELLER");
        Users buyer02 = user(2L, "Buyer Two", "USER");
        ReturnRequest rr = returnRequest(12L, buyer, seller);

        when(returnRequestRepository.findById(12L)).thenReturn(Optional.of(rr));
        when(jwtService.extractId("Bearer buyer02")).thenReturn(2L);
        when(userRepository.findById(2L)).thenReturn(Optional.of(buyer02));

        mockMvc.perform(get("/api/returns/12").header("Authorization", "Bearer buyer02"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Access denied"));
    }
}
