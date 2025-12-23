package rizkigunawan.spring.restful.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import rizkigunawan.spring.restful.entity.Contact;
import rizkigunawan.spring.restful.entity.User;
import rizkigunawan.spring.restful.mapper.contact.ContactCommonMapper;
import rizkigunawan.spring.restful.mapper.contact.ContactCreationMapper;
import rizkigunawan.spring.restful.mapper.contact.ContactSearchMapper;
import rizkigunawan.spring.restful.model.request.contact.ContactCommonPathParam;
import rizkigunawan.spring.restful.model.request.contact.ContactCreationRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactSearchRequest;
import rizkigunawan.spring.restful.model.request.contact.ContactUpdateRequest;
import rizkigunawan.spring.restful.model.response.ContactResponse;
import rizkigunawan.spring.restful.model.response.ContactSearchResponse;
import rizkigunawan.spring.restful.repository.ContactRepository;

@Service
@RequiredArgsConstructor
public class ContactServiceImpl implements ContactService {

    private final ValidationService validationService;

    private final ContactCommonMapper contactCommonMapper;

    private final ContactCreationMapper contactCreationMapper;

    private final ContactSearchMapper contactSearchMapper;

    private final ContactRepository contactRepository;

    @Override
    @Transactional
    public ContactResponse create(User user, ContactCreationRequest request) {
        validationService.validate(request);

        Contact contact = contactCreationMapper.toEntity(request, user);

        contactRepository.save(contact);

        return contactCommonMapper.toResponse(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public ContactResponse get(User user, ContactCommonPathParam pathParam) {
        validationService.validate(pathParam);

        UUID contactId = UUID.fromString(pathParam.contactId());

        Contact contact = contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));

        return contactCommonMapper.toResponse(contact);
    }

    @Override
    @Transactional
    public ContactResponse update(User user, ContactUpdateRequest request) {
        validationService.validate(request);

        UUID contactId = UUID.fromString(request.contactId());

        Contact contact = contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));
        
        if (Objects.nonNull(request.firstName())) {
            contact.setFirstName(request.firstName());
        }

        if (Objects.nonNull(request.lastName())) {
            contact.setLastName(request.lastName());
        }

        if (Objects.nonNull(request.email())) {
            contact.setEmail(request.email());
        }

        if (Objects.nonNull(request.phoneNumber())) {
            contact.setPhoneNumber(request.phoneNumber());
        }

        contactRepository.save(contact);

        return contactCommonMapper.toResponse(contact);
    }

    @Override
    @Transactional
    public void delete(User user, ContactCommonPathParam pathParam) {
        validationService.validate(pathParam);

        UUID contactId = UUID.fromString(pathParam.contactId());

        Contact contact = contactRepository.findByIdAndUser_Username(contactId, user.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Contact is not found, please use available contacts."));

        contactRepository.delete(contact);
    }

    @Override
    @Transactional(readOnly = true)
    public ContactSearchResponse search(User user, ContactSearchRequest request) {
        validationService.validate(request);

        Specification<Contact> specification = (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(builder.equal(root.get("user"), user));

            if (Objects.nonNull(request.name())) {
                predicates.add(builder.or(
                    builder.like(root.get("firstName"), "%" + request.name() + "%"),
                    builder.like(root.get("lastName"), "%" + request.name() + "%")
                ));
            }

            if (Objects.nonNull(request.email())) {
                predicates.add(builder.like(root.get("email"), "%" + request.email() + "%"));
            }
            
            if (Objects.nonNull(request.phoneNumber())) {
                predicates.add(builder.like(root.get("phoneNumber"), "%" + request.phoneNumber() + "%"));
            }

            return query.where(predicates).getRestriction();
        };

        Pageable pageable = PageRequest.of(request.page(), request.size());

        Page<Contact> contacts = contactRepository.findAll(specification, pageable);

        return contactSearchMapper.toResponse(contacts);
    }

}
