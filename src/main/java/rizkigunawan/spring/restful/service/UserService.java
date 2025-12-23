package rizkigunawan.spring.restful.service;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.user.UserUpdateRequest;
import rizkigunawan.spring.restful.model.response.UserResponse;

public interface UserService {
    
    UserResponse update(User user, UserUpdateRequest request);

}
