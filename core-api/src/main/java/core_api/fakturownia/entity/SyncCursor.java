package core_api.fakturownia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Entity
@Table(name = "sync_cursor")
@Getter
@Setter
public class SyncCursor {

    @Id
    private String name;
    @Column(name="last_created_at", nullable = false)
    private OffsetDateTime lastCreatedAt;
}
