package org.example.reservationservice.integration.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.smartpark.userservice.grpc.CreateUserRequest;
import org.smartpark.userservice.grpc.GetUserByIdRequest;
import org.smartpark.userservice.grpc.UserResponse;
import org.smartpark.userservice.grpc.UserServiceGrpc;
import org.springframework.stereotype.Service;

/**
 * gRPC client for communicating with the user-service microservice
 */
@Service
@Slf4j
public class UserGrpcClient {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    /**
     * Fetches user details from the user-service via gRPC
     * @param userId the ID of the user to fetch
     * @return UserResponse containing user details
     * @throws RuntimeException if the user is not found or gRPC call fails
     */
    public UserResponse getUserById(Long userId) {
        log.info("Fetching user with ID {} from user-service via gRPC", userId);

        try {
            GetUserByIdRequest request = GetUserByIdRequest.newBuilder()
                    .setId(userId)
                    .build();

            UserResponse response = userServiceStub.getUserById(request);
            log.info("Successfully fetched user: {} {}", response.getFirstName(), response.getLastName());

            return response;
        } catch (StatusRuntimeException e) {
            if (e.getStatus().getCode() == Status.Code.NOT_FOUND) {
                log.error("User with ID {} not found in user-service", userId);
                throw new RuntimeException("User not found with ID: " + userId, e);
            }
            log.error("gRPC call to user-service failed for user ID {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to fetch user from user-service", e);
        }
    }

    /**
     * Creates a new user in the user-service via gRPC
     * @param email user's email
     * @param firstName user's first name
     * @param lastName user's last name
     * @param phone user's phone number
     * @return UserResponse containing created user details
     * @throws RuntimeException if gRPC call fails
     */
    public UserResponse createUser(String email, String firstName, String lastName, String phone) {
        log.info("Creating new user with email {} via gRPC", email);

        try {
            CreateUserRequest request = CreateUserRequest.newBuilder()
                    .setEmail(email)
                    .setFirstName(firstName)
                    .setLastName(lastName)
                    .setPhone(phone)
                    .build();

            UserResponse response = userServiceStub.createUser(request);
            log.info("Successfully created user with ID: {}", response.getId());

            return response;
        } catch (StatusRuntimeException e) {
            log.error("gRPC call to create user failed: {}", e.getMessage());
            throw new RuntimeException("Failed to create user in user-service", e);
        }
    }
}
