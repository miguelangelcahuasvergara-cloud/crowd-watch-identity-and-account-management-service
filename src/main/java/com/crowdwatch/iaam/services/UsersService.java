package com.crowdwatch.iaam.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import org.eclipse.microprofile.rest.client.inject.RestClient;

import com.crowdwatch.iaam.domain.model.entities.Organization;
import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.domain.model.enums.Role;
import com.crowdwatch.iaam.infrastructure.clients.BusAndRouteManagementClient;
import com.crowdwatch.iaam.infrastructure.clients.resources.ResultClientResponse;
import com.crowdwatch.iaam.infrastructure.clients.resources.request.BusDriverRequest;
import com.crowdwatch.iaam.infrastructure.clients.resources.response.BusDriverResponse;
import com.crowdwatch.iaam.infrastructure.mappers.UserMapper;
import com.crowdwatch.iaam.infrastructure.repositories.OrganizationRepository;
import com.crowdwatch.iaam.infrastructure.repositories.UserRepository;
import com.crowdwatch.iaam.presentation.resources.Result;
import com.crowdwatch.iaam.presentation.resources.response.UserResponse;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import lombok.extern.slf4j.Slf4j;

@ApplicationScoped
@Slf4j
public class UsersService {
    @Inject
    UserRepository userRepository;

    @Inject
    OrganizationRepository organizationRepository;

    @Inject
    @RestClient
    BusAndRouteManagementClient busAndRouteManagementClient;

    // TODO: La data de bus driver solo debería estar en IAAM y no en BARM

    public Result<List<UserResponse>> getBusDriversAndOperatorsByOrganization(String organizationCode) {
        List<User> operators = userRepository.findUsersWithGivenRolesByOrganizationCode(
            organizationCode,
            List.of(Role.CONTROL_CENTER_OPERATOR)
        );
        List<User> busDrivers = userRepository.findUsersWithGivenRolesByOrganizationCode(
            organizationCode,
            List.of(Role.BUS_DRIVER)
        );
        Response response = busAndRouteManagementClient.getBusDriversByOrganizationCode(organizationCode);
        List<BusDriverResponse> barmBusDrivers = ResultClientResponse
            .mapResponseListData(
                response,
                BusDriverResponse::mapFromMapToBusDriverResponse
            );
        if(busDrivers.size() != barmBusDrivers.size()) {
            return Result
                .<List<UserResponse>>builder()
                .message("Bus drivers size is not consistent")
                .httpStatus(Status.CONFLICT)
                .build();
        }
        List<UserResponse> organizationUsers = new ArrayList<>();
        List<UserResponse> mappedBusDrivers = IntStream
            .range(0, busDrivers.size())
            .mapToObj(i -> {
                var busDriver = busDrivers.get(i);
                var barmBusDriver = barmBusDrivers.get(i);
                return UserResponse.createFromUser(busDriver).toBuilder()
                    .licenseNumber(barmBusDriver.licenseNumber()).build();
            }).toList();
        
        organizationUsers.addAll(mappedBusDrivers);
        organizationUsers.addAll(
            UserMapper.mapListFromUserToUserResponse(operators)
        );
        return Result
                .<List<UserResponse>>builder()
                .data(organizationUsers)
                .build();
    }

    public Result<List<User>> getOperatorsByOrganization(String organizationCode) {
        var users = userRepository.findUsersWithGivenRolesByOrganizationCode(
            organizationCode,
            List.of(Role.CONTROL_CENTER_OPERATOR)
        );
        return Result
                .<List<User>>builder()
                .data(users)
                .build();
    }

    @Transactional
    public Result<User> saveUser(User user, String organizationCode) {
        Optional<Organization> existingOrganization = organizationRepository
            .findByCode(organizationCode);
        if(!existingOrganization.isPresent()) {
            return Result.<User>builder()
                .message("Organization with code " + organizationCode + " does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        user.setOrganization(existingOrganization.get());
        user.setPassword(BCrypt.withDefaults()
            .hashToString(12, user.getPassword().toCharArray())
        );
        userRepository.persist(user);
        if(!user.getRole().equals(Role.BUS_DRIVER)){
            return Result
                .<User>builder()
                .data(user)
                .build();
        }
        Response clientResponse = busAndRouteManagementClient.registerBusDriver(
            BusDriverRequest.createFromUser(user),
            organizationCode
        );
        
        if(clientResponse.getStatusInfo().toEnum() != Status.OK) {
            return Result.<User>builder()
                .httpStatus(Status.INTERNAL_SERVER_ERROR)
                .message("Client return not a OK status")
                .build();
        }
        return Result
            .<User>builder()
            .data(user)
            .build();
    }

    @Transactional
    public Result<User> updateUser(User user, String userCode) {
        Optional<User> existingUserSearch = userRepository.findByCode(userCode);
        if(!existingUserSearch.isPresent()) {
            return Result
                .<User>builder()
                .message("User with code " + userCode + "does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        User existingUser = existingUserSearch.get();
        existingUser.updateData(user);
        log.info("Updating user data");
        userRepository.persist(existingUser);
        return Result.
            <User>builder()
            .data(existingUser)
            .build();
    }

    public boolean validateOrganizationCode(String organizationCode) {
        return organizationRepository.existsByCode(organizationCode);
    }

    public boolean validateUserCodeAndRole(
        String userCode,
        String userRole
    ) {
        return userRepository.existsByCodeAndRole(userCode, Role.fromValue(userRole));
    }

    @Transactional
    public Result<String> deleteUserByCode(String userCode) {
        Optional<User> existingUserSearch = userRepository.findByCode(userCode);
        if(!existingUserSearch.isPresent()) {
            return Result
                .<String>builder()
                .message("User does not exists")
                .httpStatus(Status.BAD_REQUEST)
                .build();
        }
        User existingUser = existingUserSearch.get();
        boolean userHasDriverRole = existingUser.getRole().equals(Role.BUS_DRIVER);
        if(userHasDriverRole) {
            var response = busAndRouteManagementClient.deleteBusDriverByCode(userCode);
            if(!response.getStatusInfo().toEnum().equals(Status.OK)) {
                return Result
                    .<String>builder()
                    .message("Something happened when deleting bus driver in barm")
                    .httpStatus(Status.CONFLICT)
                    .build();
            }
        }
        userRepository.deleteUser(existingUser);
        return Result
            .<String>builder()
            .data("User with code " + userCode + " was successfully deleted")
            .build();
    }
}
