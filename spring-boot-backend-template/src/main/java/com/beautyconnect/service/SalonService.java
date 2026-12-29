package com.beautyconnect.service;

import com.beautyconnect.dto.SalonRequest;
import com.beautyconnect.dto.SalonResponse;
import com.beautyconnect.entities.Role;
import com.beautyconnect.entities.Salon;
import com.beautyconnect.entities.User;
import com.beautyconnect.exception.BadRequestException;
import com.beautyconnect.exception.ConflictException;
import com.beautyconnect.exception.ResourceNotFoundException;
import com.beautyconnect.repository.SalonRepository;
import com.beautyconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalonService {

    private final SalonRepository salonRepository;
    private final UserRepository userRepository;

    // 1. Provider creates their salon (enforces 1 : 0..1 relationship)
    @Transactional
    public SalonResponse createSalon(Long providerId, SalonRequest request) {
        if (salonRepository.existsByProviderId(providerId)) {
            throw new ConflictException("Provider already has a registered salon");
        }

        User provider = userRepository.findById(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found with id: " + providerId));

        if (provider.getRole() != Role.PROVIDER) {
            throw new BadRequestException("Only users with PROVIDER role can create a salon");
        }

        Salon salon = new Salon();
        salon.setProvider(provider);
        salon.setName(request.name());
        salon.setAddress(request.address());
        salon.setLatitude(request.latitude());
        salon.setLongitude(request.longitude());
        salon.setPhone(request.phone());
        salon.setOperatingHours(request.operatingHours());
        salon.setRating(BigDecimal.ZERO);

        Salon saved = salonRepository.save(salon);
        return toResponse(saved);
    }

    // 2. Get salon owned by logged-in provider
    @Transactional(readOnly = true)
    public SalonResponse getSalonByProviderId(Long providerId) {
        Salon salon = salonRepository.findByProviderId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Salon not found for provider id: " + providerId));
        return toResponse(salon);
    }

    // 3. Provider updates their salon profile
    @Transactional
    public SalonResponse updateSalon(Long providerId, SalonRequest request) {
        Salon salon = salonRepository.findByProviderId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Salon not found for provider id: " + providerId));

        salon.setName(request.name());
        salon.setAddress(request.address());
        salon.setLatitude(request.latitude());
        salon.setLongitude(request.longitude());
        salon.setPhone(request.phone());
        salon.setOperatingHours(request.operatingHours());

        return toResponse(salonRepository.save(salon));
    }

    // 4. Public: Get single salon by ID
    @Transactional(readOnly = true)
    public SalonResponse getSalonById(Long salonId) {
        Salon salon = salonRepository.findById(salonId)
                .orElseThrow(() -> new ResourceNotFoundException("Salon not found with id: " + salonId));
        return toResponse(salon);
    }

    // 5. Public: List all salons
    @Transactional(readOnly = true)
    public List<SalonResponse> getAllSalons() {
        return salonRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // 6. Public: Nearby salon discovery using Haversine formula (FR-05)
    @Transactional(readOnly = true)
    public List<SalonResponse> findNearbySalons(double lat, double lng, double radiusKm) {
        return salonRepository.findNearbySalons(lat, lng, radiusKm).stream()
                .map(this::toResponse)
                .toList();
    }

    // 7. Public: Search & filter salons (FR-06)
    @Transactional(readOnly = true)
    public List<SalonResponse> searchAndFilterSalons(String keyword, String category,
                                                     BigDecimal minRating, BigDecimal maxPrice) {
        return salonRepository.searchAndFilterSalons(keyword, category, minRating, maxPrice).stream()
                .map(this::toResponse)
                .toList();
    }

    // 8. Delete salon owned by provider
    @Transactional
    public void deleteSalon(Long providerId) {
        Salon salon = salonRepository.findByProviderId(providerId)
                .orElseThrow(() -> new ResourceNotFoundException("Salon not found for provider id: " + providerId));
        salonRepository.delete(salon);
    }

    private SalonResponse toResponse(Salon salon) {
        return new SalonResponse(
                salon.getId(),
                salon.getProvider().getId(),
                salon.getName(),
                salon.getAddress(),
                salon.getLatitude(),
                salon.getLongitude(),
                salon.getPhone(),
                salon.getOperatingHours(),
                salon.getRating()
        );
    }
}
