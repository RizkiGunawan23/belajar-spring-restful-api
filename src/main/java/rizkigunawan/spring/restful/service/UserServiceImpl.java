package rizkigunawan.spring.restful.service;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.mapper.user.UserCommonMapper;
import rizkigunawan.spring.restful.model.request.user.UserUpdateRequest;
import rizkigunawan.spring.restful.model.response.UserResponse;
import rizkigunawan.spring.restful.repository.UserRepository;
import rizkigunawan.spring.restful.security.BCrypt;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final ValidationService validationService;

    private final UserCommonMapper userCommonMapper;

    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserResponse update(User user, UserUpdateRequest request) {
        validationService.validate(request);

        if (Objects.nonNull(request.name())) {
            user.setName(request.name());
        }

        if (Objects.nonNull(request.password())) {
            user.setPassword(BCrypt.hashpw(request.password(), BCrypt.gensalt()));
        }

        userRepository.save(user);

        return userCommonMapper.toResponse(user);
    }

}
