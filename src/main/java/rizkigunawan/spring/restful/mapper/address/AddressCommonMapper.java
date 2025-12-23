package rizkigunawan.spring.restful.mapper.address;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.model.response.AddressResponse;

@Component
public class AddressCommonMapper {
    
    public AddressResponse toResponse(Address address) {
        return AddressResponse.builder()
                .addressId(address.getId())
                .street(address.getStreet())
                .subdistrict(address.getSubdistrict())
                .district(address.getDistrict())
                .city(address.getCity())
                .province(address.getProvince())
                .postalCode(address.getPostalCode())
                .build();
    }

}
