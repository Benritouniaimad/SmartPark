package org.smartpark.userservice.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import org.smartpark.userservice.domain.entity.User;
import org.smartpark.userservice.service.IUserService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {

    private final IUserService userService;

    @Override
    public void getUserById(GetUserByIdRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            log.info("gRPC: Fetching user with ID: {}", request.getId());
            User user = userService.getUserById(request.getId());

            UserResponse response = UserResponse.newBuilder()
                    .setId(user.getId())
                    .setEmail(user.getEmail())
                    .setFirstName(user.getPrenom())
                    .setLastName(user.getNom())
                    .setPhone(user.getTelephone() != null ? user.getTelephone() : "")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("gRPC: Successfully fetched user: {}", user.getEmail());
        } catch (Exception e) {
            log.error("gRPC: Error fetching user with ID {}: {}", request.getId(), e.getMessage(), e);
            responseObserver.onError(
                Status.INTERNAL
                    .withDescription("Failed to fetch user: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException()
            );
        }
    }

    @Override
    public void createUser(CreateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        try {
            log.info("gRPC: Creating user with email: {}", request.getEmail());

            // Validate request
            if (request.getEmail() == null || request.getEmail().isEmpty()) {
                responseObserver.onError(
                    Status.INVALID_ARGUMENT
                        .withDescription("Email is required")
                        .asRuntimeException()
                );
                return;
            }

            if (request.getFirstName() == null || request.getFirstName().isEmpty()) {
                responseObserver.onError(
                    Status.INVALID_ARGUMENT
                        .withDescription("First name is required")
                        .asRuntimeException()
                );
                return;
            }

            if (request.getLastName() == null || request.getLastName().isEmpty()) {
                responseObserver.onError(
                    Status.INVALID_ARGUMENT
                        .withDescription("Last name is required")
                        .asRuntimeException()
                );
                return;
            }

            User user = User.builder()
                    .email(request.getEmail())
                    .prenom(request.getFirstName())
                    .nom(request.getLastName())
                    .telephone(request.getPhone() != null && !request.getPhone().isEmpty() ? request.getPhone() : null)
                    .password("$2a$10$defaultPasswordHash123456789012345678901234567890") // BCrypt format placeholder
                    .build();

            User createdUser = userService.createUser(user);

            UserResponse response = UserResponse.newBuilder()
                    .setId(createdUser.getId())
                    .setEmail(createdUser.getEmail())
                    .setFirstName(createdUser.getPrenom())
                    .setLastName(createdUser.getNom())
                    .setPhone(createdUser.getTelephone() != null ? createdUser.getTelephone() : "")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("gRPC: Successfully created user with ID: {}", createdUser.getId());
        } catch (Exception e) {
            log.error("gRPC: Error creating user: {}", e.getMessage(), e);
            responseObserver.onError(
                Status.INTERNAL
                    .withDescription("Failed to create user: " + e.getMessage())
                    .withCause(e)
                    .asRuntimeException()
            );
        }
    }
}
