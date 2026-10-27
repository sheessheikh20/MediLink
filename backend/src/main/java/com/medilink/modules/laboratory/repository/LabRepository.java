package com.medilink.modules.laboratory.repository;

import com.medilink.modules.laboratory.model.Lab;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LabRepository extends JpaRepository<Lab, Long> {

    Optional<Lab> findByOwnerId(Long ownerId);

    @Query(value = "SELECT l.* FROM labs l WHERE l.is_verified = true " +
            "AND (6371 * acos(cos(radians(:lat)) * cos(radians(l.latitude)) * " +
            "cos(radians(l.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(l.latitude)))) <= :radius " +
            "ORDER BY (6371 * acos(cos(radians(:lat)) * cos(radians(l.latitude)) * " +
            "cos(radians(l.longitude) - radians(:lng)) + sin(radians(:lat)) * " +
            "sin(radians(l.latitude)))) ASC",
            nativeQuery = true)
    List<Lab> findNearbyLabs(
            @Param("lat") Double lat,
            @Param("lng") Double lng,
            @Param("radius") Double radius);
}
