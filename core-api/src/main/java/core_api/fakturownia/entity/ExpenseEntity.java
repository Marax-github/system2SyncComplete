package core_api.fakturownia.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "expenses", uniqueConstraints = @UniqueConstraint(columnNames = "ext_id"))
@Getter
@Setter
public class ExpenseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="ext_id", nullable=false)
    private Long extId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "client_ext_id")
    private Long clientExtId;

    @Column(nullable=false) private String number;
    private String buyerName;

    @Column(name = "sell_date")
    private LocalDate sellDate;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name="created_at_api")
    private OffsetDateTime createdAtApi;

    @Column(nullable=false, precision=12, scale=2)
    private BigDecimal priceGross;

    @Column(nullable=false, length=8)
    private String currency;

    @Column(name = "view_url")
    private String viewUrl;

    @Column(nullable=false) private OffsetDateTime insertedAt = OffsetDateTime.now();
    @Column(nullable=false) private OffsetDateTime updatedAt = OffsetDateTime.now();
}
