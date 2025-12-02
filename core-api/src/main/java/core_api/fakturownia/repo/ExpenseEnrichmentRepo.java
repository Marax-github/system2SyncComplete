package core_api.fakturownia.repo;

import core_api.fakturownia.entity.ExpenseEnrichmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseEnrichmentRepo extends JpaRepository<ExpenseEnrichmentEntity, Long> {
}
