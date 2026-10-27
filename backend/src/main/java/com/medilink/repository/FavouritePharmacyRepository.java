package com.medilink.repository;

import com.medilink.model.FavouritePharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavouritePharmacyRepository extends JpaRepository<FavouritePharmacy, Long> {
    List<FavouritePharmacy> findByUserId(Long userId);
    Optional<FavouritePharmacy> findByUserIdAndPharmacyId(Long userId, Long pharmacyId);
    void deleteByUserIdAndPharmacyId(Long userId, Long pharmacyId);
}
