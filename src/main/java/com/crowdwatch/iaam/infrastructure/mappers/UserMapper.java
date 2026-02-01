package com.crowdwatch.iaam.infrastructure.mappers;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.domain.model.enums.Role;
import com.crowdwatch.iaam.presentation.resources.request.SaveUserRequest;
import com.crowdwatch.iaam.presentation.resources.request.UpdateUserDataRequest;
import com.crowdwatch.iaam.presentation.resources.response.UserResponse;

import java.util.List;
public abstract class UserMapper {
    public static User mapFromSaveRequestToUser(SaveUserRequest request) {
        return User
            .builder()
            .firstName(request.firstName())
            .lastName(request.lastName())
            .username(request.username())
            .emailAddress(request.emailAddress())
            .password(request.password())
            .role(Role.fromValue(request.role()))
            .mustActivateRealTimeLocation(request.mustActivateRealTimeLocation())
            .build();
    }
    public static User mapFromUpdateDataRequestToUser(UpdateUserDataRequest request) {
        return User
            .builder()
            .firstName(request.firstName())
            .lastName(request.lastName())
            .username(request.username())
            .password(request.password())
            .build();
    }
    public static UserResponse mapFromUserToUserResponse(User user) {
        return UserResponse
            .builder()
            .code(user.getCode())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .username(user.getUsername())
            .emailAddress(user.getEmailAddress())
            .role(user.getRole().toString())
            .mustActivateRealTimeLocation(user.isMustActivateRealTimeLocation())
            .build();
    }
    public static List<UserResponse> mapListFromUserToUserResponse(
        List<User> users
    ) {
        return users.stream().map(UserMapper::mapFromUserToUserResponse).toList();
    }
}
