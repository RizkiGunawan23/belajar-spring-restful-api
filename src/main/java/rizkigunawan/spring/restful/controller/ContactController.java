package rizkigunawan.spring.restful.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.model.request.contact.ContactCommonPathParam;
import rizkigunawan.spring.restful.model.request.contact.ContactCreationRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactSearchRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactUpdateRequest;
import rizkigunawan.spring.restful.model.response.ApiResponse;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;
import rizkigunawan.spring.restful.service.ContactService;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {
    
    private final ContactService contactService;

    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ContactResponse> create(
        User user, 
        @RequestBody ContactCreationRequest request
    ) {
        ContactResponse response = contactService.create(user, request);
        
        return ApiResponse.<ContactResponse>builder()
                .message("Contact created successfully.")
                .data(response)
                .build();
    }

    @GetMapping(
        path = "/{contactId}",
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ContactResponse> get(
        User user, 
        @PathVariable String contactId
    ) {
        ContactCommonPathParam pathParam = new ContactCommonPathParam(contactId);
        ContactResponse response = contactService.get(user, pathParam);

        return ApiResponse.<ContactResponse>builder()
                .message("Contact received successfully.")
                .data(response)
                .build();
    }

    @PutMapping(
        path = "/{contactId}",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ContactResponse> update(
        User user,
        @PathVariable String contactId,
        @RequestBody ContactUpdateRequest request
    ) {
        request = request.withContactId(contactId);
        ContactResponse response = contactService.update(user, request);

        return ApiResponse.<ContactResponse>builder()
                .message("Contact updated successfully.")
                .data(response)
                .build();
    }

    @DeleteMapping("/{contactId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
        User user, 
        @PathVariable String contactId
    ) {
        ContactCommonPathParam pathParam = new ContactCommonPathParam(contactId);
        contactService.delete(user, pathParam);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ContactSearchResponse> search(
        User user, 
        @ModelAttribute ContactSearchRequest request
    ) {
        ContactSearchResponse response = contactService.search(user, request);
        
        return ApiResponse.<ContactSearchResponse>builder()
                .message("Contacts searched successfully.")
                .data(response)
                .build();
    }

}
