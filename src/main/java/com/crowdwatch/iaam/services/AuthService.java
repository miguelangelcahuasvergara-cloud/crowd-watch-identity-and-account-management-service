package com.crowdwatch.iaam.services;

import java.util.Optional;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.domain.model.enums.Role;
import com.crowdwatch.iaam.infrastructure.repositories.UserRepository;
import com.crowdwatch.iaam.presentation.resources.Result;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response.Status;

@ApplicationScoped
public class AuthService {
    @Inject
    JwtService jwtService;

    @Inject
    UserRepository userRepository;

    public Result<String> login(String emailAdress, String password) {
        Optional<User> existingUser = userRepository.findByEmailAdrress(emailAdress);
        if(!existingUser.isPresent()) {
            return Result
                .<String>builder()
                .httpStatus(Status.BAD_REQUEST)
                .message("User with email address " + emailAdress + " does not exists")
                .build();
        }
        boolean passwordMatches = BCrypt.verifyer()
            .verify(password.toCharArray(), existingUser.get().getPassword())
            .verified;
        if(!passwordMatches) {
            return Result
                .<String>builder()
                .httpStatus(Status.BAD_REQUEST)
                .message("User password does not matches")
                .build();
        }
        User user = existingUser.get();
        Role userRole = user.getRole();
        if(userRole.equals(Role.BUS_DRIVER)) {
            String token = jwtService.generateJwtTokenForBusDriver(user);
            return Result.<String>builder().data(token).build();
        }
        String token = jwtService.generateJwtToken(user);
        return Result.<String>builder().data(token).build();
    }
}
