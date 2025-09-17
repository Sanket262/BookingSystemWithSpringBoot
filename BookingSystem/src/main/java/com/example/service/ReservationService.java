package com.example.service;

import com.example.dto.ReservationDto;
import com.example.entity.*;
import com.example.mapper.ReservationMapper;
import com.example.repository.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepo;
    private final ResourceRepository resourceRepo;
    private final AppUserRepository userRepo;
    private final ReservationMapper mapper;

    public ReservationService(ReservationRepository reservationRepo,
                              ResourceRepository resourceRepo,
                              AppUserRepository userRepo,
                              ReservationMapper mapper) {
        this.reservationRepo = reservationRepo;
        this.resourceRepo = resourceRepo;
        this.userRepo = userRepo;
        this.mapper = mapper;
    }

    /** List reservations with optional filters */
    public Page<ReservationDto> list(Optional<AppUser> owner,
                                     Optional<ReservationStatus> status,
                                     Optional<BigDecimal> minPrice,
                                     Optional<BigDecimal> maxPrice,
                                     Pageable pageable) {

        if (owner.isPresent()) {
            // USER path → only their reservations
            if (status.isPresent()) {
                Specification<Object> spec = Specification
                        .where((root, cq, cb) -> cb.equal(root.get("user"), owner.get()))
                        .and((root, cq, cb) -> cb.equal(root.get("status"), status.get()));
                return reservationRepo.findAll(pageable).map(mapper::toDto);
            } else {
                return reservationRepo.findByUser(owner.get(), pageable).map(mapper::toDto);
            }
        } else {
            // ADMIN path → apply filters
            Specification<Reservation> spec = Specification.where(null);

            if (status.isPresent()) {
                spec = spec.and((root, cq, cb) -> cb.equal(root.get("status"), status.get()));
            }
            if (minPrice.isPresent() || maxPrice.isPresent()) {
                BigDecimal min = minPrice.orElse(BigDecimal.ZERO);
                BigDecimal max = maxPrice.orElse(BigDecimal.valueOf(Double.MAX_VALUE));
                spec = spec.and((root, cq, cb) -> cb.between(root.get("price"), min, max));
            }

            return reservationRepo.findAll(pageable).map(mapper::toDto);
        }
    }

    /** Get reservation by ID */
    public Optional<ReservationDto> get(Long id) {
        return reservationRepo.findById(id).map(mapper::toDto);
    }

    /** Create reservation */
    @Transactional
    public ReservationDto create(ReservationDto dto) {
        Reservation r = mapper.toEntity(dto);

        // Resolve resource
        Resource res = resourceRepo.findById(dto.getResourceId())
                .orElseThrow(() -> new IllegalArgumentException("Resource not found: " + dto.getResourceId()));
        r.setResource(res);

        // Resolve user
        AppUser user = userRepo.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + dto.getUserId()));
        r.setUser(user);

        // Prevent overlapping confirmed reservations
        if (r.getStatus() == ReservationStatus.CONFIRMED) {
            List<Reservation> overlapping = reservationRepo
                    .findByResourceIdAndStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                            res.getId(),
                            ReservationStatus.CONFIRMED,
                            r.getEndTime(),
                            r.getStartTime());
            if (!overlapping.isEmpty()) {
                throw new IllegalArgumentException("Overlapping confirmed reservation exists for the resource.");
            }
        }

        Reservation saved = reservationRepo.save(r);
        return mapper.toDto(saved);
    }

    /** Update reservation */
    @Transactional
    public ReservationDto update(Long id, ReservationDto dto) {
        Reservation existing = reservationRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + id));

        if (dto.getStatus() != null) existing.setStatus(dto.getStatus());
        if (dto.getPrice() != null) existing.setPrice(dto.getPrice());
        if (dto.getStartTime() != null) existing.setStartTime(dto.getStartTime());
        if (dto.getEndTime() != null) existing.setEndTime(dto.getEndTime());

        // Prevent overlapping if status is CONFIRMED
        if (existing.getStatus() == ReservationStatus.CONFIRMED) {
            List<Reservation> overlapping = reservationRepo
                    .findByResourceIdAndStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
                            existing.getResource().getId(),
                            ReservationStatus.CONFIRMED,
                            existing.getEndTime(),
                            existing.getStartTime());
            overlapping.removeIf(r -> r.getId().equals(existing.getId())); // ignore self
            if (!overlapping.isEmpty()) {
                throw new IllegalArgumentException("Overlapping confirmed reservation exists for the resource.");
            }
        }

        Reservation saved = reservationRepo.save(existing);
        return mapper.toDto(saved);
    }

    /** Delete reservation */
    public void delete(Long id) {
        reservationRepo.deleteById(id);
    }
}
