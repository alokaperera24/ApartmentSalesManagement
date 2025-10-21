package com.example.apartmentsalesmanagementsystem.controller;

import com.example.apartmentsalesmanagementsystem.entity.Review;
import com.example.apartmentsalesmanagementsystem.entity.User;
import com.example.apartmentsalesmanagementsystem.entity.Apartment;
import com.example.apartmentsalesmanagementsystem.service.ReviewService;
import com.example.apartmentsalesmanagementsystem.service.UserService;
import com.example.apartmentsalesmanagementsystem.service.ApartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/reviews")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ApartmentService apartmentService;
    
    // Admin: View all reviews
    @GetMapping("/admin")
    public String adminViewAllReviews(Model model) {
        List<Review> reviews = reviewService.getAllReviews();
        model.addAttribute("reviews", reviews);
        model.addAttribute("totalReviews", reviewService.getTotalReviews());
        model.addAttribute("approvedReviews", reviewService.getApprovedReviewsCount());
        model.addAttribute("pendingReviews", reviewService.getPendingReviewsCount());
        model.addAttribute("featuredReviews", reviewService.getFeaturedReviewsCount());
        model.addAttribute("verifiedReviews", reviewService.getVerifiedReviewsCount());
        model.addAttribute("highRatedReviews", reviewService.getHighRatedReviewsCount());
        model.addAttribute("lowRatedReviews", reviewService.getLowRatedReviewsCount());
        return "admin/reviews";
    }
    
    // Admin: View pending reviews
    @GetMapping("/admin/pending")
    public String adminViewPendingReviews(Model model) {
        List<Review> reviews = reviewService.getPendingReviews();
        model.addAttribute("reviews", reviews);
        model.addAttribute("title", "Pending Reviews");
        return "admin/pending-reviews";
    }
    
    // Admin: View review details
    @GetMapping("/admin/{id}")
    public String adminViewReview(@PathVariable Long id, Model model) {
        Review review = reviewService.getReviewById(id).orElse(null);
        
        if (review == null) {
            return "redirect:/reviews/admin";
        }
        
        model.addAttribute("review", review);
        return "admin/review-details";
    }
    
    // Admin: Approve review
    @PostMapping("/admin/{id}/approve")
    public String approveReview(@PathVariable Long id,
                               @RequestParam(value = "adminNotes", required = false) String adminNotes,
                               RedirectAttributes redirectAttributes) {
        try {
            reviewService.approveReview(id, adminNotes);
            redirectAttributes.addFlashAttribute("success", "Review approved successfully!");
            return "redirect:/reviews/admin/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error approving review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Reject review
    @PostMapping("/admin/{id}/reject")
    public String rejectReview(@PathVariable Long id,
                              @RequestParam(value = "adminNotes", required = false) String adminNotes,
                              RedirectAttributes redirectAttributes) {
        try {
            reviewService.rejectReview(id, adminNotes);
            redirectAttributes.addFlashAttribute("success", "Review rejected and deleted.");
            return "redirect:/reviews/admin";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error rejecting review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Feature review
    @PostMapping("/admin/{id}/feature")
    public String featureReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.featureReview(id);
            redirectAttributes.addFlashAttribute("success", "Review featured successfully!");
            return "redirect:/reviews/admin/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error featuring review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Unfeature review
    @PostMapping("/admin/{id}/unfeature")
    public String unfeatureReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.unfeatureReview(id);
            redirectAttributes.addFlashAttribute("success", "Review unfeatured successfully!");
            return "redirect:/reviews/admin/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error unfeaturing review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Verify review
    @PostMapping("/admin/{id}/verify")
    public String verifyReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.verifyReview(id);
            redirectAttributes.addFlashAttribute("success", "Review verified successfully!");
            return "redirect:/reviews/admin/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error verifying review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Unverify review
    @PostMapping("/admin/{id}/unverify")
    public String unverifyReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.unverifyReview(id);
            redirectAttributes.addFlashAttribute("success", "Review unverified successfully!");
            return "redirect:/reviews/admin/" + id;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error unverifying review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // Admin: Delete review
    @PostMapping("/admin/{id}/delete")
    public String adminDeleteReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            reviewService.deleteReview(id);
            redirectAttributes.addFlashAttribute("success", "Review deleted successfully!");
            return "redirect:/reviews/admin";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting review: " + e.getMessage());
            return "redirect:/reviews/admin/" + id;
        }
    }
    
    // User: View their reviews
    @GetMapping("/my")
    public String viewMyReviews(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        List<Review> reviews = reviewService.getReviewsByUser(currentUser);
        model.addAttribute("reviews", reviews);
        model.addAttribute("user", currentUser);
        return "reviews/my-reviews";
    }
    
    // User: Create review form
    @GetMapping("/create/{apartmentId}")
    public String createReviewForm(@PathVariable Long apartmentId, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Apartment apartment = apartmentService.findById(apartmentId).orElse(null);
        if (apartment == null) {
            return "redirect:/apartments";
        }
        
        // Check if user can review this apartment
        if (!reviewService.canUserReviewApartment(currentUser, apartment)) {
            return "redirect:/apartments/" + apartmentId + "?error=already_reviewed";
        }
        
        model.addAttribute("review", new Review());
        model.addAttribute("apartment", apartment);
        model.addAttribute("user", currentUser);
        
        return "reviews/create-review";
    }
    
    // User: Create review
    @PostMapping("/create/{apartmentId}")
    public String createReview(@PathVariable Long apartmentId,
                              @ModelAttribute Review review,
                              RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            
            if (currentUser == null) {
                return "redirect:/login";
            }
            
            Apartment apartment = apartmentService.findById(apartmentId).orElse(null);
            if (apartment == null) {
                redirectAttributes.addFlashAttribute("error", "Apartment not found");
                return "redirect:/apartments";
            }
            
            // Check if user can review this apartment
            if (!reviewService.canUserReviewApartment(currentUser, apartment)) {
                redirectAttributes.addFlashAttribute("error", "You have already reviewed this apartment");
                return "redirect:/apartments/" + apartmentId;
            }
            
            review.setUser(currentUser);
            review.setApartment(apartment);
            
            reviewService.createReview(review);
            redirectAttributes.addFlashAttribute("success", "Review submitted successfully! It will be reviewed by our team.");
            return "redirect:/apartments/" + apartmentId;
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating review: " + e.getMessage());
            return "redirect:/reviews/create/" + apartmentId;
        }
    }
    
    // User: Edit review form
    @GetMapping("/{id}/edit")
    public String editReviewForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = userService.findByUsername(auth.getName()).orElse(null);
        
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        Review review = reviewService.getReviewById(id).orElse(null);
        if (review == null) {
            return "redirect:/reviews/my";
        }
        
        // Check if user owns this review
        if (!review.getUser().getId().equals(currentUser.getId())) {
            return "redirect:/reviews/my";
        }
        
        // Check if review can be edited
        if (!review.canBeEdited()) {
            redirectAttributes.addFlashAttribute("error", "This review cannot be edited");
            return "redirect:/reviews/my";
        }
        
        model.addAttribute("review", review);
        model.addAttribute("user", currentUser);
        
        return "reviews/edit-review";
    }
    
    // User: Update review
    @PostMapping("/{id}/edit")
    public String updateReview(@PathVariable Long id,
                              @ModelAttribute Review review,
                              RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            
            if (currentUser == null) {
                return "redirect:/login";
            }
            
            Review existingReview = reviewService.getReviewById(id).orElse(null);
            if (existingReview == null) {
                return "redirect:/reviews/my";
            }
            
            // Check if user owns this review
            if (!existingReview.getUser().getId().equals(currentUser.getId())) {
                return "redirect:/reviews/my";
            }
            
            // Update review fields
            existingReview.setTitle(review.getTitle());
            existingReview.setContent(review.getContent());
            existingReview.setRating(review.getRating());
            
            reviewService.updateReview(existingReview);
            redirectAttributes.addFlashAttribute("success", "Review updated successfully!");
            return "redirect:/reviews/my";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating review: " + e.getMessage());
            return "redirect:/reviews/" + id + "/edit";
        }
    }
    
    // User: Delete review
    @PostMapping("/{id}/delete")
    public String deleteReview(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            User currentUser = userService.findByUsername(auth.getName()).orElse(null);
            
            if (currentUser == null) {
                return "redirect:/login";
            }
            
            Review review = reviewService.getReviewById(id).orElse(null);
            if (review == null) {
                return "redirect:/reviews/my";
            }
            
            // Check if user owns this review
            if (!review.getUser().getId().equals(currentUser.getId())) {
                return "redirect:/reviews/my";
            }
            
            reviewService.deleteReview(id);
            redirectAttributes.addFlashAttribute("success", "Review deleted successfully!");
            return "redirect:/reviews/my";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting review: " + e.getMessage());
            return "redirect:/reviews/my";
        }
    }
    
    // Public: View reviews for apartment
    @GetMapping("/apartment/{apartmentId}")
    public String viewApartmentReviews(@PathVariable Long apartmentId, Model model) {
        Apartment apartment = apartmentService.findById(apartmentId).orElse(null);
        if (apartment == null) {
            return "redirect:/apartments";
        }
        
        List<Review> reviews = reviewService.getApprovedReviewsByApartment(apartment);
        Double averageRating = reviewService.getAverageRatingForApartment(apartment);
        Long totalReviews = reviewService.getTotalReviewCountForApartment(apartment);
        
        model.addAttribute("apartment", apartment);
        model.addAttribute("reviews", reviews);
        model.addAttribute("averageRating", averageRating);
        model.addAttribute("totalReviews", totalReviews);
        
        return "reviews/apartment-reviews";
    }
}
