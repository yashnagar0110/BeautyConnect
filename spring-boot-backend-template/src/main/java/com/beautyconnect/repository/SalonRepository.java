package com.beautyconnect.repository;

import com.beautyconnect.entities.Salon;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalonRepository extends JpaRepository<Salon, Integer> {

    // 1. Provider salon lookup (enforces 1 : 0..1 relationship with User)
    Optional<Salon> findByProviderId(Integer providerId);

    boolean existsByProviderId(Integer providerId);

    // 2. Row-level lock inside @Transactional booking creation to prevent double booking (FR-10)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Salon s WHERE s.id = :salonId")
    Optional<Salon> findByIdForUpdate(@Param("salonId") Integer salonId);

    // 3. Nearby salon discovery using MySQL Haversine formula (Google Maps, FR-05)
    @Query(value = """
            SELECT s.*
            FROM salons s
            WHERE s.latitude IS NOT NULL
              AND s.longitude IS NOT NULL
              AND (6371 * ACOS(
                    LEAST(1.0, GREATEST(-1.0,
                        COS(RADIANS(:lat)) * COS(RADIANS(s.latitude))
                        * COS(RADIANS(s.longitude) - RADIANS(:lng))
                        + SIN(RADIANS(:lat)) * SIN(RADIANS(s.latitude))
                    ))
                  )) <= :radiusKm
            ORDER BY (6371 * ACOS(
                    LEAST(1.0, GREATEST(-1.0,
                        COS(RADIANS(:lat)) * COS(RADIANS(s.latitude))
                        * COS(RADIANS(s.longitude) - RADIANS(:lng))
                        + SIN(RADIANS(:lat)) * SIN(RADIANS(s.latitude))
                    ))
                  )) ASC
            """, nativeQuery = true)
    List<Salon> findNearbySalons(
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("radiusKm") double radiusKm
    );

    // 4. Search by name/address and filter by category, rating, or max price (FR-06)
    @Query("""
            SELECT DISTINCT s
            FROM Salon s
            LEFT JOIN s.services srv
            WHERE (:keyword IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:category IS NULL OR LOWER(srv.category) = LOWER(:category))
              AND (:minRating IS NULL OR s.rating >= :minRating)
              AND (:maxPrice IS NULL OR srv.price <= :maxPrice)
            """)
    List<Salon> searchAndFilterSalons(
            @Param("keyword") String keyword,
            @Param("category") String category,
            @Param("minRating") BigDecimal minRating,
            @Param("maxPrice") BigDecimal maxPrice
    );
}
