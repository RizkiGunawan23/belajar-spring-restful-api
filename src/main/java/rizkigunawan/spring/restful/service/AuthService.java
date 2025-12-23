package rizkigunawan.spring.restful.service;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.auth.RegistrationRequest;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.model.response.UserResponse;

public interface AuthService {
    
    void register(RegistrationRequest request);

    TokenResponse login(LoginRequest request);

    UserResponse getCurrentUser(User user);

    void logout(User user);

}
