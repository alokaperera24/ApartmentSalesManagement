package com.example.apartmentsalesmanagementsystem.service;

import com.example.apartmentsalesmanagementsystem.entity.Review;
import com.example.apartmentsalesmanagementsystem.entity.User;
import com.example.apartmentsalesmanagementsystem.entity.Apartment;
import com.example.apartmentsalesmanagementsystem.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    // Create a new review
    public Review createReview(Review review) {
        // Check if user has already reviewed this apartment
        if (reviewRepository.existsByUserAndApartment(review.getUser(), review.getApartment())) {
            throw new IllegalArgumentException("You have already reviewed this apartment");
        }
        
        // Set default values
        review.setIsApproved(false);
        review.setIsFeatured(false);
        review.setIsVerified(false);
        
        return reviewRepository.save(review);
    }
    
    // Get review by ID
    public Optional<Review> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }
    
    // Get all reviews
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }
    
    // Get reviews by apartment
    public List<Review> getReviewsByApartment(Apartment apartment) {
        return reviewRepository.findByApartmentOrderByCreatedAtDesc(apartment);
    }
    
    // Get approved reviews by apartment
    public List<Review> getApprovedReviewsByApartment(Apartment apartment) {
        return reviewRepository.findByApartmentAndIsApprovedTrueOrderByCreatedAtDesc(apartment);
    }
    
    // Get reviews by user
    public List<Review> getReviewsByUser(User user) {
        return reviewRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    // Get reviews by rating
    public List<Review> getReviewsByRating(Integer rating) {
        return reviewRepository.findByRatingOrderByCreatedAtDesc(rating);
    }
    
    // Get approved reviews
    public List<Review> getApprovedReviews() {
        return reviewRepository.findByIsApprovedTrueOrderByCreatedAtDesc();
    }
    
    // Get pending reviews
    public List<Review> getPendingReviews() {
        return reviewRepository.findByIsApprovedFalseOrderByCreatedAtDesc();
    }
    
    // Get featured reviews
    public List<Review> getFeaturedReviews() {
        return reviewRepository.findByIsFeaturedTrueOrderByCreatedAtDesc();
    }
    
    // Get verified reviews
    public List<Review> getVerifiedReviews() {
        return reviewRepository.findByIsVerifiedTrueOrderByCreatedAtDesc();
    }
    
    // Get high-rated reviews (4+ stars)
    public List<Review> getHighRatedReviews() {
        return reviewRepository.findHighRatedApprovedReviews();
    }
    
    // Get low-rated reviews (2 or less stars)
    public List<Review> getLowRatedReviews() {
        return reviewRepository.findLowRatedApprovedReviews();
    }
    
    // Get recent reviews (last 30 days)
    public List<Review> getRecentReviews() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        return reviewRepository.findRecentReviews(thirtyDaysAgo);
    }
    
    // Get reviews needing attention (pending for more than 24 hours)
    public List<Review> getReviewsNeedingAttention() {
        LocalDateTime twentyFourHoursAgo = LocalDateTime.now().minusHours(24);
        return reviewRepository.findReviewsNeedingAttention(twentyFourHoursAgo);
    }
    
    // Update review
    public Review updateReview(Review review) {
        Optional<Review> existingReviewOpt = reviewRepository.findById(review.getId());
        if (existingReviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review existingReview = existingReviewOpt.get();
        if (existingReview.getIsApproved()) {
            throw new IllegalArgumentException("Approved reviews cannot be edited");
        }
        
        return reviewRepository.save(review);
    }
    
    // Approve review
    public Review approveReview(Long reviewId, String adminNotes) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        if (review.getIsApproved()) {
            throw new IllegalArgumentException("Review is already approved");
        }
        
        review.setIsApproved(true);
        review.setApprovedAt(LocalDateTime.now());
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            review.setAdminNotes(adminNotes);
        }
        
        return reviewRepository.save(review);
    }
    
    // Reject review
    public void rejectReview(Long reviewId, String adminNotes) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        if (review.getIsApproved()) {
            throw new IllegalArgumentException("Approved reviews cannot be rejected");
        }
        
        if (adminNotes != null && !adminNotes.trim().isEmpty()) {
            review.setAdminNotes(adminNotes);
        }
        
        reviewRepository.delete(review);
    }
    
    // Feature review
    public Review featureReview(Long reviewId) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        if (!review.getIsApproved()) {
            throw new IllegalArgumentException("Only approved reviews can be featured");
        }
        
        if (!review.isHighRating()) {
            throw new IllegalArgumentException("Only high-rated reviews (4+ stars) can be featured");
        }
        
        review.setIsFeatured(true);
        return reviewRepository.save(review);
    }
    
    // Unfeature review
    public Review unfeatureReview(Long reviewId) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        review.setIsFeatured(false);
        return reviewRepository.save(review);
    }
    
    // Verify review
    public Review verifyReview(Long reviewId) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        review.setIsVerified(true);
        return reviewRepository.save(review);
    }
    
    // Unverify review
    public Review unverifyReview(Long reviewId) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        review.setIsVerified(false);
        return reviewRepository.save(review);
    }
    
    // Delete review
    public void deleteReview(Long reviewId) {
        Optional<Review> reviewOpt = reviewRepository.findById(reviewId);
        if (reviewOpt.isEmpty()) {
            throw new IllegalArgumentException("Review not found");
        }
        
        Review review = reviewOpt.get();
        if (review.getIsApproved()) {
            throw new IllegalArgumentException("Approved reviews cannot be deleted");
        }
        
        reviewRepository.deleteById(reviewId);
    }
    
    // Check if user can review apartment
    public boolean canUserReviewApartment(User user, Apartment apartment) {
        return !reviewRepository.existsByUserAndApartment(user, apartment);
    }
    
    // Get user's review for apartment
    public Optional<Review> getUserReviewForApartment(User user, Apartment apartment) {
        return reviewRepository.findByUserAndApartment(user, apartment);
    }
    
    // Get average rating for apartment
    public Double getAverageRatingForApartment(Apartment apartment) {
        return reviewRepository.getAverageRatingByApartment(apartment);
    }
    
    // Get total review count for apartment
    public Long getTotalReviewCountForApartment(Apartment apartment) {
        return reviewRepository.getTotalReviewCountByApartment(apartment);
    }
    
    // Get top-rated apartments
    public List<Object[]> getTopRatedApartments(Long minReviews) {
        return reviewRepository.findTopRatedApartments(minReviews);
    }
    
    // Get statistics
    public long getTotalReviews() {
        return reviewRepository.count();
    }
    
    public long getApprovedReviewsCount() {
        return reviewRepository.countByIsApprovedTrue();
    }
    
    public long getPendingReviewsCount() {
        return reviewRepository.countByIsApprovedFalse();
    }
    
    public long getFeaturedReviewsCount() {
        return reviewRepository.countByIsFeaturedTrue();
    }
    
    public long getVerifiedReviewsCount() {
        return reviewRepository.countByIsVerifiedTrue();
    }
    
    public long getReviewsByRatingCount(Integer rating) {
        return reviewRepository.countByRating(rating);
    }
    
    public long getReviewsByUserCount(User user) {
        return reviewRepository.countByUser(user);
    }
    
    public long getReviewsByApartmentCount(Apartment apartment) {
        return reviewRepository.countByApartment(apartment);
    }
    
    // Get dashboard statistics
    public long getHighRatedReviewsCount() {
        return getReviewsByRatingCount(5) + getReviewsByRatingCount(4);
    }
    
    public long getLowRatedReviewsCount() {
        return getReviewsByRatingCount(1) + getReviewsByRatingCount(2);
    }
    
    public long getMediumRatedReviewsCount() {
        return getReviewsByRatingCount(3);
    }
}
