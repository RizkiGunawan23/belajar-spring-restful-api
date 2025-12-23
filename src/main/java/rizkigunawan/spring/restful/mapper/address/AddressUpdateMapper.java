package rizkigunawan.spring.restful.mapper.address;

import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.model.request.address.AddressUpdateRequest;

@Component
public class AddressUpdateMapper {
    
    public Address updateEntity(AddressUpdateRequest request, Address address) {
        address.setStreet(request.street());
        address.setSubdistrict(request.subdistrict());
        address.setDistrict(request.district());
        address.setCity(request.city());
        address.setProvince(request.province());
        address.setPostalCode(request.postalCode());

        return address;
    }
    
}
