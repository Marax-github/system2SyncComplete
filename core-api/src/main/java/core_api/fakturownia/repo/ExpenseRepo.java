package core_api.fakturownia.repo;

import core_api.fakturownia.entity.ExpenseEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface ExpenseRepo extends JpaRepository<ExpenseEntity, Long> {

    Optional<ExpenseEntity> findTopByOrderByCreatedAtApiDesc();

    @Transactional
    @Modifying
    @Query(value = """
  INSERT INTO expenses (ext_id, user_id, number, buyer_name, sell_date, issue_date, created_at_api,
                        price_gross, currency, view_url, client_ext_id, inserted_at, updated_at)
  VALUES (:extId, :userId, :number, :buyerName, :sellDate, :issueDate, :createdAtApi,
          :priceGross, :currency, :viewUrl, :clientExtId, now(), now())
  ON CONFLICT (ext_id) DO UPDATE SET
    user_id       = EXCLUDED.user_id,
    number        = EXCLUDED.number,
    buyer_name    = EXCLUDED.buyer_name,
    sell_date     = EXCLUDED.sell_date,
    issue_date    = EXCLUDED.issue_date,
    created_at_api= EXCLUDED.created_at_api,
    price_gross   = EXCLUDED.price_gross,
    currency      = EXCLUDED.currency,
    view_url      = EXCLUDED.view_url,
    client_ext_id = EXCLUDED.client_ext_id,
    updated_at    = now()
  """, nativeQuery = true)
    void upsert(@Param("extId") Long extId,
                @Param("userId") Long userId,          // ⬅️ NOWE
                @Param("number") String number,
                @Param("buyerName") String buyerName,
                @Param("sellDate") LocalDate sellDate,
                @Param("issueDate") LocalDate issueDate,
                @Param("createdAtApi") OffsetDateTime createdAtApi,
                @Param("priceGross") BigDecimal priceGross,
                @Param("currency") String currency,
                @Param("viewUrl") String viewUrl,
                @Param("clientExtId") Long clientExtId);

    Page<ExpenseEntity> findByClientExtId(Long clientExtId, Pageable pageable);

    Page<ExpenseEntity> findByClientExtIdIsNull(Pageable pageable);

    Optional<ExpenseEntity> findByExtId(Long extId);

    @Query("""
            SELECT e FROM ExpenseEntity e
            WHERE (:q = '' OR lower(e.number) LIKE lower(concat('%', :q, '%'))
                   OR lower(e.buyerName) LIKE lower(concat('%', :q, '%')))
              AND (:unassigned = false OR e.clientExtId IS NULL)
            """)
    Page<ExpenseEntity> search(
            @Param("q") String query,
            @Param("unassigned") boolean onlyUnassigned,
            Pageable pageable);
}
