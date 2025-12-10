package org.example.reservationservice.domain.services.impl;



import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.reservationservice.domain.entities.Vehicule;
import org.example.reservationservice.domain.repositories.VehiculeRepository;
import org.example.reservationservice.domain.services.VehiculeService;
import org.example.reservationservice.integration.grpc.UserGrpcClient;
import org.smartpark.userservice.grpc.UserResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class VehiculeServiceImpl implements VehiculeService {

    private final VehiculeRepository vehiculeRepository;
    private final UserGrpcClient userGrpcClient;

    @Override
    public Vehicule createVehicule(Vehicule vehicule) {
        if (vehiculeRepository.existsByLicensePlate(vehicule.getLicensePlate())) {
            throw new RuntimeException("Vehicle with license plate " + vehicule.getLicensePlate() + " already exists");
        }

        // Verify user exists via gRPC
        try {
            UserResponse user = userGrpcClient.getUserById(vehicule.getUserId());
            log.info("User validated via gRPC for vehicle: {} {}", user.getFirstName(), user.getLastName());
        } catch (Exception e) {
            throw new RuntimeException("User not found with id: " + vehicule.getUserId(), e);
        }

        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule updateVehicule(Long id, Vehicule vehicule) {
        Vehicule existingVehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vehicle not found with id: " + id));

        existingVehicule.setMake(vehicule.getMake());
        existingVehicule.setModel(vehicule.getModel());

        return vehiculeRepository.save(existingVehicule);
    }

    @Override
    public void deleteVehicule(Long id) {
        if (!vehiculeRepository.existsById(id)) {
            throw new RuntimeException("Vehicle not found with id: " + id);
        }
        vehiculeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Vehicule> getVehiculeById(Long id) {
        return vehiculeRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Vehicule> getVehiculeByLicensePlate(String licensePlate) {
        return vehiculeRepository.findByLicensePlate(licensePlate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> getVehiculesByUserId(Long userId) {
        return vehiculeRepository.findByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> getAllVehicules() {
        return vehiculeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByLicensePlate(String licensePlate) {
        return vehiculeRepository.existsByLicensePlate(licensePlate);
    }
}
