package com.example.apartmentsalesmanagementsystem.repository;

import com.example.apartmentsalesmanagementsystem.entity.Review;
import com.example.apartmentsalesmanagementsystem.entity.User;
import com.example.apartmentsalesmanagementsystem.entity.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // Find reviews by apartment
    List<Review> findByApartmentOrderByCreatedAtDesc(Apartment apartment);
    
    // Find reviews by user
    List<Review> findByUserOrderByCreatedAtDesc(User user);
    
    // Find reviews by rating
    List<Review> findByRatingOrderByCreatedAtDesc(Integer rating);
    
    // Find approved reviews
    List<Review> findByIsApprovedTrueOrderByCreatedAtDesc();
    
    // Find pending reviews (not approved)
    List<Review> findByIsApprovedFalseOrderByCreatedAtDesc();
    
    // Find featured reviews
    List<Review> findByIsFeaturedTrueOrderByCreatedAtDesc();
    
    // Find verified reviews
    List<Review> findByIsVerifiedTrueOrderByCreatedAtDesc();
    
    // Find reviews by apartment and approval status
    List<Review> findByApartmentAndIsApprovedTrueOrderByCreatedAtDesc(Apartment apartment);
    
    // Find reviews by user and apartment
    List<Review> findByUserAndApartmentOrderByCreatedAtDesc(User user, Apartment apartment);
    
    // Find reviews by rating range
    @Query("SELECT r FROM Review r WHERE r.rating BETWEEN :minRating AND :maxRating ORDER BY r.createdAt DESC")
    List<Review> findByRatingBetween(@Param("minRating") Integer minRating, @Param("maxRating") Integer maxRating);
    
    // Find high-rated reviews (4+ stars)
    @Query("SELECT r FROM Review r WHERE r.rating >= 4 AND r.isApproved = true ORDER BY r.createdAt DESC")
    List<Review> findHighRatedApprovedReviews();
    
    // Find low-rated reviews (2 or less stars)
    @Query("SELECT r FROM Review r WHERE r.rating <= 2 AND r.isApproved = true ORDER BY r.createdAt DESC")
    List<Review> findLowRatedApprovedReviews();
    
    // Find recent reviews
    @Query("SELECT r FROM Review r WHERE r.createdAt >= :since ORDER BY r.createdAt DESC")
    List<Review> findRecentReviews(@Param("since") LocalDateTime since);
    
    // Find reviews by date range
    @Query("SELECT r FROM Review r WHERE r.createdAt BETWEEN :startDate AND :endDate ORDER BY r.createdAt DESC")
    List<Review> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Count reviews by apartment
    long countByApartment(Apartment apartment);
    
    // Count reviews by user
    long countByUser(User user);
    
    // Count reviews by rating
    long countByRating(Integer rating);
    
    // Count approved reviews
    long countByIsApprovedTrue();
    
    // Count pending reviews
    long countByIsApprovedFalse();
    
    // Count featured reviews
    long countByIsFeaturedTrue();
    
    // Count verified reviews
    long countByIsVerifiedTrue();
    
    // Count reviews by apartment and approval status
    long countByApartmentAndIsApprovedTrue(Apartment apartment);
    
    // Get average rating for an apartment
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.apartment = :apartment AND r.isApproved = true")
    Double getAverageRatingByApartment(@Param("apartment") Apartment apartment);
    
    // Get total review count for an apartment
    @Query("SELECT COUNT(r) FROM Review r WHERE r.apartment = :apartment AND r.isApproved = true")
    Long getTotalReviewCountByApartment(@Param("apartment") Apartment apartment);
    
    // Check if user has reviewed apartment
    boolean existsByUserAndApartment(User user, Apartment apartment);
    
    // Find user's review for specific apartment
    Optional<Review> findByUserAndApartment(User user, Apartment apartment);
    
    // Find reviews needing attention (pending for more than 24 hours)
    @Query("SELECT r FROM Review r WHERE r.isApproved = false AND r.createdAt < :twentyFourHoursAgo ORDER BY r.createdAt ASC")
    List<Review> findReviewsNeedingAttention(@Param("twentyFourHoursAgo") LocalDateTime twentyFourHoursAgo);
    
    // Find top-rated apartments by average rating
    @Query("SELECT r.apartment, AVG(r.rating) as avgRating, COUNT(r) as reviewCount " +
           "FROM Review r WHERE r.isApproved = true " +
           "GROUP BY r.apartment " +
           "HAVING COUNT(r) >= :minReviews " +
           "ORDER BY avgRating DESC")
    List<Object[]> findTopRatedApartments(@Param("minReviews") Long minReviews);
}
