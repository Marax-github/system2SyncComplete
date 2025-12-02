package core_api.fakturownia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "expense_enrichment")
@Getter
@Setter
public class ExpenseEnrichmentEntity {

    @Id
    @Column(name = "expense_ext_id", nullable = false)
    private Long expenseExtId;

    @Column(name = "client_ext_id")
    private Long clientExtId;

    @Column(name = "collection_amount", precision = 12, scale = 2)
    private BigDecimal collectionAmount;

    @Column(name = "collection_currency")
    private String collectionCurrency;

    @Column(name = "collection_note")
    private String collectionNote;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @PrePersist
    @PreUpdate
    public void touchUpdatedAt() {
        updatedAt = OffsetDateTime.now();
    }
}
