package com.medilink.service;

import com.medilink.exception.ResourceNotFoundException;
import com.medilink.model.*;
import com.medilink.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerFeatureService {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private FavouritePharmacyRepository favouritePharmacyRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private PharmacyRepository pharmacyRepository;

    // --- Wishlist ---
    @Transactional(readOnly = true)
    public List<Wishlist> getWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId);
    }

    @Transactional
    public Wishlist addToWishlist(User user, Long medicineId) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with ID: " + medicineId));

        return wishlistRepository.findByUserIdAndMedicineId(user.getId(), medicineId)
                .orElseGet(() -> wishlistRepository.save(new Wishlist(user, medicine)));
    }

    @Transactional
    public void removeFromWishlist(User user, Long medicineId) {
        wishlistRepository.deleteByUserIdAndMedicineId(user.getId(), medicineId);
    }

    // --- Favourite Pharmacies ---
    @Transactional(readOnly = true)
    public List<FavouritePharmacy> getFavouritePharmacies(Long userId) {
        return favouritePharmacyRepository.findByUserId(userId);
    }

    @Transactional
    public FavouritePharmacy addFavouritePharmacy(User user, Long pharmacyId) {
        Pharmacy pharmacy = pharmacyRepository.findById(pharmacyId)
                .orElseThrow(() -> new ResourceNotFoundException("Pharmacy not found with ID: " + pharmacyId));

        return favouritePharmacyRepository.findByUserIdAndPharmacyId(user.getId(), pharmacyId)
                .orElseGet(() -> favouritePharmacyRepository.save(new FavouritePharmacy(user, pharmacy)));
    }

    @Transactional
    public void removeFavouritePharmacy(User user, Long pharmacyId) {
        favouritePharmacyRepository.deleteByUserIdAndPharmacyId(user.getId(), pharmacyId);
    }

    // --- Reviews & Ratings ---
    @Transactional(readOnly = true)
    public List<Review> getTargetReviews(String targetType, Long targetId) {
        return reviewRepository.findByTargetTypeAndTargetIdAndIsApprovedTrue(targetType, targetId);
    }

    @Transactional
    public Review addReview(User user, String targetType, Long targetId, Integer rating, String comment) {
        Review review = new Review(user, targetType.toUpperCase(), targetId, rating, comment);
        return reviewRepository.save(review);
    }
}
