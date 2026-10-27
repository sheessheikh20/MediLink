package com.medilink.controller;

import com.medilink.dto.ApiResponse;
import com.medilink.model.*;
import com.medilink.service.CustomerFeatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customer")
public class CustomerFeatureController {

    @Autowired
    private CustomerFeatureService customerFeatureService;

    private User getCurrentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // --- Wishlist Endpoints ---
    @GetMapping("/wishlist")
    public ResponseEntity<ApiResponse<List<Wishlist>>> getWishlist() {
        User user = getCurrentUser();
        List<Wishlist> list = customerFeatureService.getWishlist(user.getId());
        return ResponseEntity.ok(new ApiResponse<>(200, "Wishlist fetched successfully", list));
    }

    @PostMapping("/wishlist/{medicineId}")
    public ResponseEntity<ApiResponse<Wishlist>> addToWishlist(@PathVariable Long medicineId) {
        User user = getCurrentUser();
        Wishlist item = customerFeatureService.addToWishlist(user, medicineId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Added to wishlist", item));
    }

    @DeleteMapping("/wishlist/{medicineId}")
    public ResponseEntity<ApiResponse<String>> removeFromWishlist(@PathVariable Long medicineId) {
        User user = getCurrentUser();
        customerFeatureService.removeFromWishlist(user, medicineId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Removed from wishlist", "SUCCESS"));
    }

    // --- Favourite Pharmacies Endpoints ---
    @GetMapping("/favourites")
    public ResponseEntity<ApiResponse<List<FavouritePharmacy>>> getFavouritePharmacies() {
        User user = getCurrentUser();
        List<FavouritePharmacy> list = customerFeatureService.getFavouritePharmacies(user.getId());
        return ResponseEntity.ok(new ApiResponse<>(200, "Favourite pharmacies fetched", list));
    }

    @PostMapping("/favourites/{pharmacyId}")
    public ResponseEntity<ApiResponse<FavouritePharmacy>> addFavouritePharmacy(@PathVariable Long pharmacyId) {
        User user = getCurrentUser();
        FavouritePharmacy fav = customerFeatureService.addFavouritePharmacy(user, pharmacyId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Added to favourite pharmacies", fav));
    }

    @DeleteMapping("/favourites/{pharmacyId}")
    public ResponseEntity<ApiResponse<String>> removeFavouritePharmacy(@PathVariable Long pharmacyId) {
        User user = getCurrentUser();
        customerFeatureService.removeFavouritePharmacy(user, pharmacyId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Removed from favourite pharmacies", "SUCCESS"));
    }

    // --- Reviews Endpoints ---
    @GetMapping("/reviews/{targetType}/{targetId}")
    public ResponseEntity<ApiResponse<List<Review>>> getReviews(
            @PathVariable String targetType,
            @PathVariable Long targetId) {
        List<Review> list = customerFeatureService.getTargetReviews(targetType, targetId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Reviews fetched successfully", list));
    }

    @PostMapping("/reviews")
    public ResponseEntity<ApiResponse<Review>> addReview(@RequestBody Map<String, Object> payload) {
        User user = getCurrentUser();
        String targetType = (String) payload.get("targetType");
        Long targetId = Long.valueOf(payload.get("targetId").toString());
        Integer rating = Integer.valueOf(payload.get("rating").toString());
        String comment = (String) payload.get("comment");

        Review review = customerFeatureService.addReview(user, targetType, targetId, rating, comment);
        return ResponseEntity.ok(new ApiResponse<>(200, "Review submitted successfully", review));
    }
}
