package rizkigunawan.spring.restful.mapper.contact;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.model.response.ContactResponse;

@Component
public class ContactCommonMapper {
    
    public ContactResponse toResponse(Contact contact) {
        return ContactResponse.builder()
                .contactId(contact.getId())
                .firstName(contact.getFirstName())
                .lastName(contact.getLastName())
                .email(contact.getEmail())
                .phoneNumber(contact.getPhoneNumber())
                .build();
    }

}
