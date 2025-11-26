package core_api.fakturownia.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "clients", uniqueConstraints = @UniqueConstraint(columnNames = "ext_id"))
@Getter
@Setter
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ext_id", nullable = false)
    private Long extId;

    @Column(name = "client_id")
    private String clientId;

    private String name;
    @Column(name = "tax_no")
    private String taxNo;
    @Column(name = "post_code")
    private String postCode;
    private String city;
    private String street;
    @Column(name = "first_name")
    private String firstName;
    @Column(name = "last_name")
    private String lastName;
    private String country;
    private String email;
    private String phone;
    private String www;

    @Column(name = "created_at_api")
    private OffsetDateTime createdAtApi;
    @Column(name = "created_at_raw")
    private OffsetDateTime createdAt;
    @Column(name = "updated_at_api")
    private OffsetDateTime updatedAt;

    private String kind;
    private String shortcut;
    private String note;
    @Column(name = "use_delivery_address")
    private String useDeliveryAddress;
    @Column(name = "delivery_address")
    private String deliveryAddress;
    private String company;
    @Column(name = "mobile_phone")
    private String mobilePhone;
    @Column(name = "tax_no_check")
    private String taxNoCheck;
    private String balance;

    @Column(name = "inserted_at", nullable = false)
    private OffsetDateTime insertedAt = OffsetDateTime.now();
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAtRow = OffsetDateTime.now();
}
