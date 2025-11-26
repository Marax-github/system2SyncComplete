package core_api.fakturownia.scheduling;

import core_api.fakturownia.service.ClientSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
@Slf4j
class ClientJobs {

    private final ClientSyncService sync;
    private final AtomicBoolean running = new AtomicBoolean(false);

    @Scheduled(fixedDelayString = "PT30M")
    public void run() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Client sync skipped – previous run still in progress");
            return;
        }

        sync.incrementalSync(200)
                .doOnSuccess(count -> log.info("Client sync completed, rows={}", count))
                .doOnError(ex -> log.error("Client sync failed", ex))
                .doFinally(signal -> running.set(false))
                .subscribe();
    }
}
