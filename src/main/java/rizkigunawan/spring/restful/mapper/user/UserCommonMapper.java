package rizkigunawan.spring.restful.mapper.user;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.response.UserResponse;

@Component
public class UserCommonMapper {
    
    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .username(user.getUsername())
                .name(user.getName())
                .build();
    }

}
