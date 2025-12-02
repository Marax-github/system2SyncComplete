package core_api.fakturownia.repo;

import core_api.fakturownia.entity.ClientEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ClientRepo extends JpaRepository<ClientEntity, Long> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO clients (ext_id, client_id, name, tax_no, post_code, city, street,
                                 first_name, last_name, country, email, phone, www,
                                 created_at_api, created_at_raw, updated_at_api, kind, shortcut, note,
                                 use_delivery_address, delivery_address, company, mobile_phone,
                                 tax_no_check, balance, inserted_at, updated_at)
            VALUES (:extId, :clientId, :name, :taxNo, :postCode, :city, :street,
                    :firstName, :lastName, :country, :email, :phone, :www,
                    :createdAtApi, :createdAt, :updatedAtApi, :kind, :shortcut, :note,
                    :useDeliveryAddress, :deliveryAddress, :company, :mobilePhone,
                    :taxNoCheck, :balance, now(), now())
            ON CONFLICT (ext_id) DO UPDATE SET
              client_id           = EXCLUDED.client_id,
              name                = EXCLUDED.name,
              tax_no              = EXCLUDED.tax_no,
              post_code           = EXCLUDED.post_code,
              city                = EXCLUDED.city,
              street              = EXCLUDED.street,
              first_name          = EXCLUDED.first_name,
              last_name           = EXCLUDED.last_name,
              country             = EXCLUDED.country,
              email               = EXCLUDED.email,
              phone               = EXCLUDED.phone,
              www                 = EXCLUDED.www,
              created_at_api      = EXCLUDED.created_at_api,
              created_at_raw      = EXCLUDED.created_at_raw,
              updated_at_api      = EXCLUDED.updated_at_api,
              kind                = EXCLUDED.kind,
              shortcut            = EXCLUDED.shortcut,
              note                = EXCLUDED.note,
              use_delivery_address= EXCLUDED.use_delivery_address,
              delivery_address    = EXCLUDED.delivery_address,
              company             = EXCLUDED.company,
              mobile_phone        = EXCLUDED.mobile_phone,
              tax_no_check        = EXCLUDED.tax_no_check,
              balance             = EXCLUDED.balance,
              updated_at          = now()
            """, nativeQuery = true)
    void upsert(@Param("extId") Long extId,
                @Param("clientId") String clientId,
                @Param("name") String name,
                @Param("taxNo") String taxNo,
                @Param("postCode") String postCode,
                @Param("city") String city,
                @Param("street") String street,
                @Param("firstName") String firstName,
                @Param("lastName") String lastName,
                @Param("country") String country,
                @Param("email") String email,
                @Param("phone") String phone,
                @Param("www") String www,
                @Param("createdAtApi") java.time.OffsetDateTime createdAtApi,
                @Param("createdAt") java.time.OffsetDateTime createdAt,
                @Param("updatedAtApi") java.time.OffsetDateTime updatedAtApi,
                @Param("kind") String kind,
                @Param("shortcut") String shortcut,
                @Param("note") String note,
                @Param("useDeliveryAddress") String useDeliveryAddress,
                @Param("deliveryAddress") String deliveryAddress,
                @Param("company") String company,
                    @Param("mobilePhone") String mobilePhone,
                    @Param("taxNoCheck") String taxNoCheck,
                    @Param("balance") String balance);

    Page<ClientEntity> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<ClientEntity> findByExtId(Long extId);
}
