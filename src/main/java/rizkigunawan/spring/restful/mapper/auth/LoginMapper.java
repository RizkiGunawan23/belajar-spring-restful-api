package rizkigunawan.spring.restful.mapper.auth;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.response.TokenResponse;

@Component
public class LoginMapper {
    
    public TokenResponse toResponse(User user) {
        return TokenResponse.builder()
                .token(user.getToken())
                .expiredAt(user.getTokenExpiredAt())
                .build();
    }

}
