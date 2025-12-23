package rizkigunawan.spring.restful.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rizkigunawan.spring.restful.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

    Optional<Address> findByIdAndContact_Id(UUID addressId, UUID contactId);

    List<Address> findAllByContact_Id(UUID contactId);

    Page<Address> findAllByContact_Id(UUID contactId, Pageable pageable);

}
