package rizkigunawan.spring.restful.mapper.address;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.model.response.AddressResponse;
import rizkigunawan.spring.restful.model.response.AddressSearchResponse;

@Component
public class AddressSearchMapper {
    
    public AddressSearchResponse toResponse(Page<Address> addressPages) {
        List<AddressResponse> addressResponses = addressPages.getContent()
                .stream()
                .map(address -> 
                        AddressResponse.builder()
                                .addressId(address.getId())
                                .street(address.getStreet())
                                .subdistrict(address.getSubdistrict())
                                .district(address.getDistrict())
                                .city(address.getCity())
                                .province(address.getProvince())
                                .postalCode(address.getPostalCode())
                                .build()
                )
                .toList();
        
        return AddressSearchResponse.builder()
                .elements(addressResponses)
                .totalPages(addressPages.getTotalPages())
                .totalElements(addressPages.getTotalElements())
                .numberOfElements(addressPages.getNumberOfElements())
                .pageNumber(addressPages.getNumber())
                .pageSize(addressPages.getSize()) 
                .isFirst(addressPages.isFirst())
                .isLast(addressPages.isLast())
                .hasPrevious(addressPages.hasPrevious())
                .hasNext(addressPages.hasNext())
                .build();
    }

}
