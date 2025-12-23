package rizkigunawan.spring.restful.mapper.contact;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.contact.ContactCreationRequest;

@Component
public class ContactCreationMapper {
    
    public Contact toEntity(ContactCreationRequest request, User user) {
        return Contact.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .phoneNumber(request.phoneNumber())
                .user(user)
                .build();
    }

}
