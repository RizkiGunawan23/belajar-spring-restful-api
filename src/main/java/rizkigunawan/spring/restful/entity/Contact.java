package rizkigunawan.spring.restful.entity;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "contacts")
public class Contact {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
        nullable = false, 
        updatable = false, 
        length = 100
    )
    private UUID id;

    @Column(
        nullable = false,
        length = 100
    )
    private String firstName;

    @Column(length = 100)
    private String lastName;

    @Column(length = 100)
    private String email;

    @Column(length = 100)
    private String phoneNumber;

    @ManyToOne
    @JoinColumn(
        name = "username",
        referencedColumnName = "username",
        nullable = false
    )
    private User user;

    @OneToMany(
        cascade = CascadeType.ALL,
        mappedBy = "contact",
        orphanRemoval = true
    )
    private List<Address> addresses;
        
}
