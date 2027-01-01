package com.trash.ecommerce.controller;

import com.trash.ecommerce.entity.Product;
import com.trash.ecommerce.entity.Review;
import com.trash.ecommerce.entity.Users;
import com.trash.ecommerce.repository.ProductRepository;
import com.trash.ecommerce.repository.ReviewRepository;
import com.trash.ecommerce.service.JwtService;
import com.trash.ecommerce.service.ReviewServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class KCPM18ReviewDeleteTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private JwtService jwtService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ReviewServiceImpl reviewService = new ReviewServiceImpl();
        ReflectionTestUtils.setField(reviewService, "reviewRepository", reviewRepository);
        ReflectionTestUtils.setField(reviewService, "productRepository", productRepository);

        ReviewController reviewController = new ReviewController();
        ReflectionTestUtils.setField(reviewController, "reviewService", reviewService);
        ReflectionTestUtils.setField(reviewController, "jwtService", jwtService);

        mockMvc = MockMvcBuilders.standaloneSetup(reviewController).build();
    }

    private Review createReview(Long reviewId, Long ownerId, Long productId) {
        Users owner = new Users();
        owner.setId(ownerId);

        Product product = new Product();
        product.setId(productId);

        Review review = new Review();
        review.setId(reviewId);
        review.setUser(owner);
        review.setProduct(product);
        return review;
    }

    @Test
    void nonOwnerDeletingReviewReturns403AndDoesNotDelete() throws Exception {
        when(jwtService.extractId("Bearer buyer02")).thenReturn(2L);
        when(reviewRepository.findById(4L)).thenReturn(Optional.of(createReview(4L, 1L, 20L)));

        mockMvc.perform(delete("/api/reviews/products/20/4")
                        .header("Authorization", "Bearer buyer02"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to delete this review"));

        verify(reviewRepository, never()).deleteById(4L);
        verify(productRepository, never()).flush();
    }

    @Test
    void ownerDeletingReviewReturns200AndDeletesReview() throws Exception {
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(reviewRepository.findById(4L)).thenReturn(Optional.of(createReview(4L, 1L, 20L)));

        mockMvc.perform(delete("/api/reviews/products/20/4")
                        .header("Authorization", "Bearer buyer01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Xóa đánh giá thành công"));

        verify(reviewRepository).deleteById(4L);
        verify(productRepository).flush();
    }

    @Test
    void deletingNonExistentReviewReturns400() throws Exception {
        when(jwtService.extractId("Bearer buyer01")).thenReturn(1L);
        when(reviewRepository.findById(999999L)).thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/reviews/products/20/999999")
                        .header("Authorization", "Bearer buyer01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("review not found"));

        verify(reviewRepository, never()).deleteById(999999L);
    }
}
