package rizkigunawan.spring.restful.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.user.UserUpdateRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.UserResponse;
import rizkigunawan.spring.restful.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;

    @PatchMapping(
        path = "/current",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<UserResponse> update(
        User user, 
        @RequestBody UserUpdateRequest request
    ) {
        UserResponse response = userService.update(user, request);
        
        return ApiResponse.<UserResponse>builder()
                .message("Current user information updated successfully.")
                .data(response)
                .build();
    }

}
