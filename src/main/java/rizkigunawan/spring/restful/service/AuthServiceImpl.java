package rizkigunawan.spring.restful.service;

import java.time.Duration;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.mapper.auth.LoginMapper;
import rizkigunawan.spring.restful.mapper.auth.RegistrationMapper;
import rizkigunawan.spring.restful.mapper.user.UserCommonMapper;
import rizkigunawan.spring.restful.model.request.auth.LoginRequest;
import rizkigunawan.spring.restful.model.request.auth.RegistrationRequest;
import rizkigunawan.spring.restful.model.response.TokenResponse;
import rizkigunawan.spring.restful.model.response.UserResponse;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final ValidationService validationService;

    private final UserCommonMapper userCommonMapper;

    private final RegistrationMapper userRegistrationMapper;

    private final LoginMapper userLoginMapper;
    
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void register(RegistrationRequest request) {
        validationService.validate(request);

        if (userRepository.existsById(request.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already registered.");
        }

        User user = userRegistrationMapper.toEntity(request);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public TokenResponse login(LoginRequest request) {
        validationService.validate(request);

        User user = userRepository.findById(request.username()).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect username or password.")
        );

        if (!BCrypt.checkpw(request.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Incorrect username or password.");
        }

        user.setToken(UUID.randomUUID().toString());
        user.setTokenExpiredAt(System.currentTimeMillis() + Duration.ofDays(30).toMillis());

        userRepository.save(user);

        return userLoginMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(User user) {
        return userCommonMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void logout(User user) {
        user.setToken(null);
        user.setTokenExpiredAt(null);
        
        userRepository.save(user);
    }

}
