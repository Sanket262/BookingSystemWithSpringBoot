package com.example.controller;

import com.example.dto.ReservationDto;
import com.example.entity.AppUser;
import com.example.entity.ReservationStatus;
import com.example.mapper.ReservationMapper;
import com.example.service.AppUserService;
import com.example.service.ReservationService;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.Optional;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final AppUserService userService;
    private final ReservationMapper reservationMapper;

    public ReservationController(ReservationService reservationService,
                                 AppUserService userService,
                                 ReservationMapper reservationMapper) {
        this.reservationService = reservationService;
        this.userService = userService;
        this.reservationMapper = reservationMapper;
    }

    /**
     * list reservations
     * - admins: all reservations (can filter)
     * - users: only own reservations
     */
    @GetMapping
    public ResponseEntity<?> list(
            @RequestParam Optional<ReservationStatus> status,
            @RequestParam Optional<BigDecimal> minPrice,
            @RequestParam Optional<BigDecimal> maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            @AuthenticationPrincipal UserDetails principal
    ) {
        Sort s = Sort.by(Sort.Direction.DESC, "createdAt");
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            Sort.Direction dir = parts.length>1 && parts[1].equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
            s = Sort.by(dir, parts[0]);
        }
        Pageable pageable = PageRequest.of(page, size, s);

        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        Optional<AppUser> owner = Optional.empty();
        if (!isAdmin) {
            AppUser me = userService.findByUsername(principal.getUsername()).orElseThrow();
            owner = Optional.of(me);
        }
        return ResponseEntity.ok(reservationService.list(owner, status, minPrice, maxPrice, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        Optional<ReservationDto> dtoOpt = reservationService.get(id);
        if (dtoOpt.isEmpty()) return ResponseEntity.notFound().build();
        ReservationDto dto = dtoOpt.get();

        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            AppUser me = userService.findByUsername(principal.getUsername()).orElseThrow();
            if (!me.getId().equals(dto.getUserId())) {
                return ResponseEntity.status(403).build();
            }
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody ReservationDto dto, @AuthenticationPrincipal UserDetails principal) {
        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            // set userId from principal (ignore any userId provided)
            AppUser me = userService.findByUsername(principal.getUsername()).orElseThrow();
            dto.setUserId(me.getId());
        } else {
            // admin must supply userId
            if (dto.getUserId() == null) return ResponseEntity.badRequest().body("Admin must provide userId for reservation creation");
        }
        ReservationDto created = reservationService.create(dto);
        return ResponseEntity.status(201).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ReservationDto dto, @AuthenticationPrincipal UserDetails principal) {
        // only admin or owner can update
        Optional<ReservationDto> existingOpt = reservationService.get(id);
        if (existingOpt.isEmpty()) return ResponseEntity.notFound().build();

        ReservationDto existing = existingOpt.get();
        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            AppUser me = userService.findByUsername(principal.getUsername()).orElseThrow();
            if (!me.getId().equals(existing.getUserId())) return ResponseEntity.status(403).build();
            // ensure userId doesn't change
            dto.setUserId(me.getId());
        }

        ReservationDto updated = reservationService.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        Optional<ReservationDto> existingOpt = reservationService.get(id);
        if (existingOpt.isEmpty()) return ResponseEntity.notFound().build();
        ReservationDto existing = existingOpt.get();

        boolean isAdmin = principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            AppUser me = userService.findByUsername(principal.getUsername()).orElseThrow();
            if (!me.getId().equals(existing.getUserId())) return ResponseEntity.status(403).build();
        }

        reservationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
