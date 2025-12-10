package org.example.reservationservice.domain.dto.reservation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.reservationservice.domain.enums.ReservationStatus;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * DTO that combines reservation data with user details fetched from user-service via gRPC
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationDetailsDto {
    // Reservation fields
    private Long id;
    private String reservationId;
    private String spotId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private ReservationStatus status;
    private Instant createdAt;
    private Instant updatedAt;

    // Vehicle fields
    private Long vehicleId;
    private String licensePlate;
    private String vehicleMake;
    private String vehicleModel;

    // User fields (fetched from user-service via gRPC)
    private Long userId;
    private String userEmail;
    private String userFirstName;
    private String userLastName;
    private String userPhone;
}

