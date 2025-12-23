package rizkigunawan.spring.restful.service;

import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.contact.ContactCommonPathParam;
import rizkigunawan.spring.restful.model.request.contact.ContactCreationRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactSearchRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactUpdateRequest;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;

public interface ContactService {

    ContactResponse create(User user, ContactCreationRequest request);

    ContactResponse get(User user, ContactCommonPathParam pathParam);

    ContactResponse update(User user, ContactUpdateRequest request);

    void delete(User user, ContactCommonPathParam pathParam);

    ContactSearchResponse search(User user, ContactSearchRequest request);

}