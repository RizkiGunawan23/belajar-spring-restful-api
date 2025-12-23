package rizkigunawan.spring.restful.mapper.address;

import org.springframework.stereotype.Component;
import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.model.request.address.AddressCreationRequest;

@Component
public class AddressCreationMapper {
    
    public Address toEntity(Contact contact, AddressCreationRequest request) {
        return Address.builder()
                .street(request.street())
                .subdistrict(request.subdistrict())
                .district(request.district())
                .city(request.city())
                .province(request.province())
                .postalCode(request.postalCode())
                .contact(contact)
                .build();
    }

}
