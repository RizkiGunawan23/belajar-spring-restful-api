package rizkigunawan.spring.restful.mapper.contact;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;

@Component
public class ContactSearchMapper {
    
    public ContactSearchResponse toResponse(Page<Contact> contactPages) {
        List<ContactResponse> contactResponses = contactPages.getContent()
                .stream()
                .map(contact -> 
                        ContactResponse.builder()
                                .contactId(contact.getId())
                                .firstName(contact.getFirstName())
                                .lastName(contact.getLastName())
                                .email(contact.getEmail())
                                .phoneNumber(contact.getPhoneNumber())
                                .build()
                )
                .toList();
        
        return ContactSearchResponse.builder()
                .elements(contactResponses)
                .totalPages(contactPages.getTotalPages())
                .totalElements(contactPages.getTotalElements())
                .numberOfElements(contactPages.getNumberOfElements())
                .pageNumber(contactPages.getNumber())
                .pageSize(contactPages.getSize()) 
                .isFirst(contactPages.isFirst())
                .isLast(contactPages.isLast())
                .hasPrevious(contactPages.hasPrevious())
                .hasNext(contactPages.hasNext())
                .build();
    }

}
