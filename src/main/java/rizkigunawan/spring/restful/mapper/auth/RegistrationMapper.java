package rizkigunawan.spring.restful.mapper.auth;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.auth.RegistrationRequest;
import rizkigunawan.spring.restful.security.BCrypt;

@Component
public class RegistrationMapper {

    public User toEntity(RegistrationRequest request) {
        return User.builder()
                .username(request.username())
                .password(BCrypt.hashpw(request.password(), BCrypt.gensalt()))
                .name(request.name())
                .build();
    }

}