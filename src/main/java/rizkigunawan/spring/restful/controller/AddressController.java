package rizkigunawan.spring.restful.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.address.AddressCommonPathParam;
import rizkigunawan.spring.restful.model.request.address.AddressCreationRequest;
import rizkigunawan.spring.restful.model.request.address.AddressSearchRequest;
import rizkigunawan.spring.restful.model.request.address.AddressUpdateRequest;
import rizkigunawan.spring.restful.model.response.AddressResponse;
import rizkigunawan.spring.restful.model.response.AddressSearchResponse;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.service.AddressService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/contacts/{contactId}")
@RequiredArgsConstructor
public class AddressController {
    
    private final AddressService addressService;

    @PostMapping(
        path = "/addresses",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AddressResponse> create(
        User user, 
        @PathVariable String contactId,
        @RequestBody AddressCreationRequest request
    ) {
        request = request.withContactId(contactId);
        AddressResponse response = addressService.create(user, request);

        return ApiResponse.<AddressResponse>builder()
                .message("Address created successfully.")
                .data(response)
                .build();
    }
    
    @GetMapping(
        path = "/addresses/{addressId}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AddressResponse> get(
        User user, 
        @PathVariable String contactId,
        @PathVariable String addressId
    ) {
        AddressCommonPathParam pathParam = new AddressCommonPathParam(contactId, addressId);
        AddressResponse response = addressService.get(user, pathParam);

        return ApiResponse.<AddressResponse>builder()
                .message("Address received successfully.")
                .data(response)
                .build();
    }

    @PutMapping(
        path = "/addresses/{addressId}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AddressResponse> update(
        User user, 
        @PathVariable String contactId,
        @PathVariable String addressId,
        @RequestBody AddressUpdateRequest request
    ) {
        request = request.withContactId(contactId);
        request = request.withAddressId(addressId);
        AddressResponse response = addressService.update(user, request);

        return ApiResponse.<AddressResponse>builder()
                .message("Address updated successfully.")
                .data(response)
                .build();
    }

    @DeleteMapping("/addresses/{addressId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        User user, 
        @PathVariable String contactId,
        @PathVariable String addressId
    ) {
        AddressCommonPathParam pathParam = new AddressCommonPathParam(contactId, addressId);
        addressService.delete(user, pathParam);
    }

    @GetMapping(
        path = "/addresses", 
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<AddressSearchResponse> search(
        User user,
        @PathVariable String contactId,
        @ModelAttribute AddressSearchRequest request
    ) {
        request = request.withContactId(contactId);
        AddressSearchResponse response = addressService.search(user, request);
        
        return ApiResponse.<AddressSearchResponse>builder()
                .message("Addresses searched successfully.")
                .data(response)
                .build();
    }
    
}
