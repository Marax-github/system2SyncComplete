package core_api.fakturownia.service;

import core_api.fakturownia.mapper.ClientMapper;
import core_api.fakturownia.repo.ClientRepo;
import core_api.fakturownia.repo.CursorRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import reactor.util.function.Tuples;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClientSyncService {

    private static final int MAX_PAGES = 200;
    private static final Duration REQ_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration PAGE_PAUSE  = Duration.ofMillis(200);

    private final FakturowniaService api;
    private final ClientRepo repo;
    private final CursorRepo cursorRepo;

    public Mono<Long> syncAll(int perPage) {
        return Flux.range(1, MAX_PAGES)
                .concatMap(page -> api.clientList(page, perPage)
                        .timeout(REQ_TIMEOUT)
                        .map(list -> Tuples.of(page, list))
                        .delayElement(PAGE_PAUSE))
                .takeUntil(tuple -> tuple.getT2().isEmpty())
                .doOnNext(t -> log.info("LIST clients page={} size={}", t.getT1(), t.getT2().size()))
                .flatMapIterable(tuple -> tuple.getT2())
                .map(ClientMapper::map)
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(c -> repo.upsert(
                        c.getExtId(), c.getClientId(), c.getName(), c.getTaxNo(), c.getPostCode(),
                        c.getCity(), c.getStreet(), c.getFirstName(), c.getLastName(),
                        c.getCountry(), c.getEmail(), c.getPhone(), c.getWww(),
                        c.getCreatedAtApi(), c.getCreatedAt(), c.getUpdatedAt(),
                        c.getKind(), c.getShortcut(), c.getNote(), c.getUseDeliveryAddress(),
                        c.getDeliveryAddress(), c.getCompany(), c.getMobilePhone(),
                        c.getTaxNoCheck(), c.getBalance()
                ))
                .count();
    }

    public Mono<Long> incrementalSync(int perPage) {
        var cursor = cursorRepo.findById("clients").orElseGet(() -> {
            var c = new core_api.fakturownia.entity.SyncCursor();
            c.setName("clients");
            c.setLastCreatedAt(OffsetDateTime.parse("1970-01-01T00:00:00Z"));
            return cursorRepo.save(c);
        });

        OffsetDateTime threshold = cursor.getLastCreatedAt();
        var latestSeen = new AtomicReference<>(threshold);

        return Flux.range(1, MAX_PAGES)
                .concatMap(page -> api.clientList(page, perPage)
                        .timeout(REQ_TIMEOUT)
                        .map(list -> Tuples.of(page, list))
                        .delayElement(PAGE_PAUSE))
                .takeUntil(tuple -> tuple.getT2().isEmpty())
                .doOnNext(t -> log.info("LIST clients page={} size={}", t.getT1(), t.getT2().size()))
                .flatMapIterable(tuple -> tuple.getT2())
                .filter(dto -> isAfter(dto.updatedAt(), threshold))
                .map(ClientMapper::map)
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(c -> {
                    repo.upsert(
                            c.getExtId(), c.getClientId(), c.getName(), c.getTaxNo(), c.getPostCode(),
                            c.getCity(), c.getStreet(), c.getFirstName(), c.getLastName(),
                            c.getCountry(), c.getEmail(), c.getPhone(), c.getWww(),
                            c.getCreatedAtApi(), c.getCreatedAt(), c.getUpdatedAt(),
                            c.getKind(), c.getShortcut(), c.getNote(), c.getUseDeliveryAddress(),
                            c.getDeliveryAddress(), c.getCompany(), c.getMobilePhone(),
                            c.getTaxNoCheck(), c.getBalance()
                    );
                    if (c.getUpdatedAt() != null && c.getUpdatedAt().isAfter(latestSeen.get())) {
                        latestSeen.set(c.getUpdatedAt());
                    }
                })
                .count()
                .doOnSuccess(cnt -> advanceCursor(cursor.getName(), cursor.getLastCreatedAt(), latestSeen.get()));
    }

    private void advanceCursor(String name, OffsetDateTime previous, OffsetDateTime latest) {
        if (latest != null && latest.isAfter(previous)) {
            var c = cursorRepo.findById(name).orElseThrow();
            c.setLastCreatedAt(latest);
            cursorRepo.save(c);
            log.info("Client cursor moved to {}", latest);
        }
    }

    private boolean isAfter(String rawUpdatedAt, OffsetDateTime threshold) {
        if (rawUpdatedAt == null || rawUpdatedAt.isBlank()) return false;
        try {
            var parsed = OffsetDateTime.parse(rawUpdatedAt);
            return parsed.isAfter(threshold);
        } catch (Exception ex) {
            log.warn("Cannot parse updated_at='{}'", rawUpdatedAt);
            return false;
        }
    }
}
