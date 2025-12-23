package rizkigunawan.spring.restful.service;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.address.AddressCommonPathParam;
import rizkigunawan.spring.restful.model.request.address.AddressCreationRequest;
import rizkigunawan.spring.restful.model.request.address.AddressSearchRequest;
import rizkigunawan.spring.restful.model.request.address.AddressUpdateRequest;
import rizkigunawan.spring.restful.model.response.AddressResponse;
import rizkigunawan.spring.restful.model.response.AddressSearchResponse;

public interface AddressService {
    
    AddressResponse create(User user, AddressCreationRequest request);

    AddressResponse get(User user, AddressCommonPathParam pathParam);

    AddressResponse update(User user, AddressUpdateRequest request);

    void delete(User user, AddressCommonPathParam pathParam);

    AddressSearchResponse search(User user, AddressSearchRequest request);

}
