package core_api.fakturownia.repo;

import core_api.fakturownia.entity.SyncCursor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursorRepo extends JpaRepository<SyncCursor, String> {
}
