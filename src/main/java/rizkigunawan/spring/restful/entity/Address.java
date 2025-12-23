package rizkigunawan.spring.restful.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "addresses")
public class Address{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(
        nullable = false, 
        updatable = false, 
        length = 100
    )
    private UUID id;

    @Column(length = 200)
    private String street;

    @Column(length = 100)
    private String subdistrict;

    @Column(length = 100)
    private String district;

    @Column(length = 100)
    private String city;

    @Column(
        nullable = false,
        length = 100
    )
    private String province;

    @Column(length = 10)
    private String postalCode;

    @ManyToOne
    @JoinColumn(
        name = "contact_id",
        referencedColumnName = "id",
        nullable = false
    )
    private Contact contact;

}
