package rizkigunawan.spring.restful.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.Address;
import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.mapper.address.AddressCommonMapper;
import rizkigunawan.spring.restful.mapper.address.AddressCreationMapper;
import rizkigunawan.spring.restful.mapper.address.AddressSearchMapper;
import rizkigunawan.spring.restful.mapper.address.AddressUpdateMapper;
import rizkigunawan.spring.restful.model.request.address.AddressCommonPathParam;
import rizkigunawan.spring.restful.model.request.address.AddressCreationRequest;
import rizkigunawan.spring.restful.model.request.address.AddressSearchRequest;
import rizkigunawan.spring.restful.model.request.address.AddressUpdateRequest;
import rizkigunawan.spring.restful.model.response.AddressResponse;
import rizkigunawan.spring.restful.model.response.AddressSearchResponse;
import rizkigunawan.spring.restful.repository.AddressRepository;
import rizkigunawan.spring.restful.repository.ContactRepository;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final ValidationService validationService;

    private final AddressCommonMapper addressCommonMapper;

    private final AddressCreationMapper addressCreationMapper;

    private final AddressUpdateMapper addressUpdateMapper;

    private final AddressSearchMapper addressSearchMapper;

    private final AddressRepository addressRepository;

    private final ContactRepository contactRepository;

    @Override
    @Transactional
    public AddressResponse create(User user, AddressCreationRequest request) {
        validationService.validate(request);

        UUID contactId = UUID.fromString(request.contactId());
        
        Contact contact = contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Contact is not found, please use available contacts."));

        Address address = addressCreationMapper.toEntity(contact, request);

        addressRepository.save(address);

        return addressCommonMapper.toResponse(address);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressResponse get(User user, AddressCommonPathParam pathParam) {
        validationService.validate(pathParam);

        UUID contactId = UUID.fromString(pathParam.contactId());
        UUID addressId = UUID.fromString(pathParam.addressId());

        contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));
        
        Address address = addressRepository.findByIdAndContact_Id(addressId, contactId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Address is not found, please use available contacts."));

        return addressCommonMapper.toResponse(address);
    }

    @Override
    @Transactional
    public AddressResponse update(User user, AddressUpdateRequest request) {
        validationService.validate(request);

        UUID contactId = UUID.fromString(request.contactId());
        UUID addressId = UUID.fromString(request.addressId());

        contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));
        
        Address address = addressRepository.findByIdAndContact_Id(addressId, contactId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Address is not found, please use available contacts."));

        address = addressUpdateMapper.updateEntity(request, address);

        addressRepository.save(address);
        
        return addressCommonMapper.toResponse(address);
    }

    @Override
    @Transactional
    public void delete(User user, AddressCommonPathParam pathParam) {
        validationService.validate(pathParam);

        UUID contactId = UUID.fromString(pathParam.contactId());
        UUID addressId = UUID.fromString(pathParam.addressId());

        contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));
        
        Address address = addressRepository.findByIdAndContact_Id(addressId, contactId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, 
                        "Address is not found, please use available contacts."));

        addressRepository.delete(address);
    }

    @Override
    @Transactional(readOnly = true)
    public AddressSearchResponse search(User user, AddressSearchRequest request) {
        validationService.validate(request);

        UUID contactId = UUID.fromString(request.contactId());

        contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));

        Pageable pageable = PageRequest.of(request.page(), request.size());

        Page<Address> addresses = addressRepository.findAllByContact_Id(contactId, pageable);

        return addressSearchMapper.toResponse(addresses);
    }

}
