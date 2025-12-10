package org.example.reservationservice.domain.services.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reservationservice.feign.PlacesClient;
import org.example.reservationservice.domain.entities.Reservation;
import org.example.reservationservice.domain.entities.Vehicule;
import org.example.reservationservice.domain.enums.ReservationStatus;
import org.example.reservationservice.domain.repositories.ReservationRepository;
import org.example.reservationservice.domain.repositories.VehiculeRepository;
import org.example.reservationservice.domain.services.ReservationService;
import org.example.reservationservice.domain.dto.feign.ParkingSpotFeignResponse;
import org.example.reservationservice.domain.dto.reservation.ReservationDetailsDto;
import org.example.reservationservice.integration.grpc.UserGrpcClient;
import org.smartpark.userservice.grpc.UserResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;
    private final PlacesClient placesClient;
    private final UserGrpcClient userGrpcClient;

    @Override
    public Reservation createReservation(Reservation reservation) {
        // 1. Vérifier unicité de reservationId
        if (reservationRepository.existsByReservationId(reservation.getReservationId())) {
            throw new RuntimeException("Reservation with ID " + reservation.getReservationId() + " already exists");
        }

        // 2. Vérifier que l'utilisateur existe via gRPC
        try {
            UserResponse user = userGrpcClient.getUserById(reservation.getUserId());
            log.info("User validated via gRPC: {} {}", user.getFirstName(), user.getLastName());
        } catch (Exception e) {
            throw new RuntimeException("User not found with id: " + reservation.getUserId(), e);
        }

        // 3. Vérifier que le véhicule existe
        Long vehicleId = reservation.getVehicle() != null ? reservation.getVehicle().getId() : null;
        if (vehicleId == null) {
            throw new RuntimeException("Vehicle ID is required");
        }

        Vehicule vehicle = vehiculeRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + vehicleId));

        // 4. Vérifier la place via le microservice PLACES avec OpenFeign
        Long spotIdAsLong = parseSpotId(reservation.getSpotId());
        ParkingSpotFeignResponse spot = placesClient.getSpotById(spotIdAsLong);

        if (spot == null) {
            throw new RuntimeException("Parking spot not found with id: " + reservation.getSpotId());
        }
        if (Boolean.FALSE.equals(spot.getActive())) {
            throw new RuntimeException("Parking spot " + reservation.getSpotId() + " is not active");
        }

        // 5. Associer le véhicule validé
        reservation.setVehicle(vehicle);

        // 6. Sauvegarde
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation updateReservation(Long id, Reservation reservation) {
        Reservation existingReservation = reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + id));

        // Si on change la place, on re-vérifie via Feign
        if (reservation.getSpotId() != null &&
                !reservation.getSpotId().equals(existingReservation.getSpotId())) {

            Long spotIdAsLong = parseSpotId(reservation.getSpotId());
            ParkingSpotFeignResponse spot = placesClient.getSpotById(spotIdAsLong);

            if (spot == null) {
                throw new RuntimeException("Parking spot not found with id: " + reservation.getSpotId());
            }
            if (Boolean.FALSE.equals(spot.getActive())) {
                throw new RuntimeException("Parking spot " + reservation.getSpotId() + " is not active");
            }

            existingReservation.setSpotId(reservation.getSpotId());
        }

        existingReservation.setStartTime(reservation.getStartTime());
        existingReservation.setEndTime(reservation.getEndTime());
        existingReservation.setStatus(reservation.getStatus());

        return reservationRepository.save(existingReservation);
    }

    @Override
    public void deleteReservation(Long id) {
        if (!reservationRepository.existsById(id)) {
            throw new RuntimeException("Reservation not found with id: " + id);
        }
        reservationRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> getReservationById(Long id) {
        return reservationRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Reservation> getReservationByReservationId(String reservationId) {
        return reservationRepository.findByReservationId(reservationId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByUserId(Long userId) {
        return reservationRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByVehicle(Vehicule vehicle) {
        return reservationRepository.findByVehicle(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByStatus(ReservationStatus status) {
        return reservationRepository.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationsByTimeRange(LocalDateTime start, LocalDateTime end) {
        return reservationRepository.findByStartTimeBetween(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByReservationId(String reservationId) {
        return reservationRepository.existsByReservationId(reservationId);
    }

    /**
     * Get reservation details with user information from user-service via gRPC
     */
    @Override
    @Transactional(readOnly = true)
    public ReservationDetailsDto getReservationDetails(Long reservationId) {
        log.info("Fetching reservation details for reservation ID: {}", reservationId);

        // 1. Load reservation from database
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Reservation not found with id: " + reservationId));

        // 2. Fetch user details from user-service via gRPC
        UserResponse user = userGrpcClient.getUserById(reservation.getUserId());

        // 3. Build and return combined DTO
        return ReservationDetailsDto.builder()
                // Reservation fields
                .id(reservation.getId())
                .reservationId(reservation.getReservationId())
                .spotId(reservation.getSpotId())
                .startTime(reservation.getStartTime())
                .endTime(reservation.getEndTime())
                .status(reservation.getStatus())
                .createdAt(reservation.getCreatedAt())
                .updatedAt(reservation.getUpdatedAt())
                // Vehicle fields
                .vehicleId(reservation.getVehicle().getId())
                .licensePlate(reservation.getVehicle().getLicensePlate())
                .vehicleMake(reservation.getVehicle().getMake())
                .vehicleModel(reservation.getVehicle().getModel())
                // User fields from gRPC
                .userId(user.getId())
                .userEmail(user.getEmail())
                .userFirstName(user.getFirstName())
                .userLastName(user.getLastName())
                .userPhone(user.getPhone())
                .build();
    }

    // utilitaire : convertir le spotId (String) de l'entité en Long pour l'appel Feign
    private Long parseSpotId(String spotId) {
        try {
            return Long.parseLong(spotId);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid spotId format (expected numeric id) : " + spotId, e);
        }
    }
}
