package com.autoadda.apis.garage.repository;

import com.autoadda.apis.garage.entity.TechnicianRating;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TechnicianRatingRepository extends JpaRepository<TechnicianRating, Integer> {

    Page<TechnicianRating> findByTechnicianIdAndGarageRatingIsVisibleTrue(Integer technicianId, Pageable pageable);

    Page<TechnicianRating> findByTechnicianIdAndRatingAndGarageRatingIsVisibleTrue(Integer technicianId, Integer rating, Pageable pageable);

    long countByTechnicianIdAndGarageRatingIsVisibleTrue(Integer technicianId);

    @Query("SELECT AVG(r.rating) FROM TechnicianRating r WHERE r.technician.id = :technicianId AND r.garageRating.isVisible = true")
    Double calculateAverageRatingByTechnicianId(@Param("technicianId") Integer technicianId);

    @Query("SELECT r.rating, COUNT(r) FROM TechnicianRating r WHERE r.technician.id = :technicianId AND r.garageRating.isVisible = true GROUP BY r.rating")
    List<Object[]> getRatingDistributionByTechnicianId(@Param("technicianId") Integer technicianId);
}
