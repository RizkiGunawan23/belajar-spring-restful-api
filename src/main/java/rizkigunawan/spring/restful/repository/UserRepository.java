package rizkigunawan.spring.restful.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import rizkigunawan.spring.restful.entity.User;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {   

    Optional<User> findByToken(String token);

}
