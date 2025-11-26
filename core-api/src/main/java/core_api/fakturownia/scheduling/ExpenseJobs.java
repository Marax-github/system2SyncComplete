package core_api.fakturownia.scheduling;

import core_api.fakturownia.service.ExpenseSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
@Slf4j
class ExpenseJobs {

    private final ExpenseSyncService sync;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Scheduled(fixedDelayString = "PT5M")
    public void run() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Incremental sync skipped – previous run still in progress");
            return;
        }

        sync.incrementalSync(50)
                .doOnSuccess(count -> log.info("Incremental sync completed, rows={}", count))
                .doOnError(ex -> log.error("Incremental sync failed", ex))
                .doFinally(signal -> running.set(false))
                .subscribe();
    }
}
