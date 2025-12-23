package rizkigunawan.spring.restful.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.auth.RegistrationRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.model.response.UserResponse;
import rizkigunawan.spring.restful.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequestMapping(path = "/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;

    @PostMapping(
        path = "/register",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> register (@RequestBody RegistrationRequest request) {
        authService.register(request);

        return ApiResponse.<Void>builder()
                .message("User registered successfully.")
                .build();
    }

    @PostMapping(
        path = "/login",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<TokenResponse> login(@RequestBody LoginRequest request) {
        TokenResponse response = authService.login(request);

        return ApiResponse.<TokenResponse>builder()
                .message("User logged in successfully.")
                .data(response)
                .build();
    }
    
    @GetMapping(
        path = "/current",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserResponse> getCurrentUser(User user) {
        UserResponse response = authService.getCurrentUser(user);

        return ApiResponse.<UserResponse>builder()
                .message("Current user information received successfully.")
                .data(response)
                .build();
    }

    @PostMapping(
        path = "/logout",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> logout(User user) {
        authService.logout(user);
        
        return ApiResponse.<Void>builder()
                .message("User logged out successfully.")
                .build();
    }

}
