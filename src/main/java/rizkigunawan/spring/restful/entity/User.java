package rizkigunawan.spring.restful.entity;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(length = 100)
    private String username;

    @Column(
        nullable = false,
        length = 100
    )
    private String password;
    
    @Column(
        nullable = false,
        length = 100
    )
    private String name;

    @Column(
        unique = true,
        nullable = false,
        length = 100
    )
    private String token;

    private Long tokenExpiredAt;

    @OneToMany(
        cascade = CascadeType.ALL, 
        mappedBy = "user",
        orphanRemoval = true
    )
    private List<Contact> contacts;

}
