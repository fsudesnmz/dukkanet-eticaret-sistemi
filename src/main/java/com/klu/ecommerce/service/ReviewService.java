package com.klu.ecommerce.service;

import com.klu.ecommerce.dto.ReviewRequest;
import com.klu.ecommerce.model.CustomerUser;
import com.klu.ecommerce.model.Product;
import com.klu.ecommerce.model.ProductReview;
import com.klu.ecommerce.repository.ProductReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {

    private final ProductReviewRepository reviewRepository;
    private final ProductService productService;
    private final UserService userService;

    public ReviewService(ProductReviewRepository reviewRepository,
                         ProductService productService,
                         UserService userService) {
        this.reviewRepository = reviewRepository;
        this.productService = productService;
        this.userService = userService;
    }

    @Transactional
    public ProductReview addReview(Long productId, Long customerId, ReviewRequest request) {
        Product product = productService.getActiveProductById(productId);
        CustomerUser customer = userService.getCustomerById(customerId);

        ProductReview review = new ProductReview();
        review.setProduct(product);
        review.setCustomer(customer);
        review.setRating(request.getRating());
        review.setComment(request.getComment().trim());
        return reviewRepository.save(review);
    }
}
