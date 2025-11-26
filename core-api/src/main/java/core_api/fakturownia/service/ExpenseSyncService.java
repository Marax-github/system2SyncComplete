package core_api.fakturownia.service;

import core_api.fakturownia.entity.ExpenseEntity;
import core_api.fakturownia.entity.SyncCursor;
import core_api.fakturownia.mapper.ExpenseMapper;
import core_api.fakturownia.repo.CursorRepo;
import core_api.fakturownia.repo.ExpenseRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExpenseSyncService {
    private static final int MAX_PAGES = 40;
    private static final Duration REQ_TIMEOUT = Duration.ofSeconds(10);
    private static final Duration PAGE_PAUSE  = Duration.ofMillis(200);

    private final FakturowniaService api; // Twój WebClient serwis (pobranie listy)
    private final ExpenseRepo repo;
    private final CursorRepo cursorRepo;

    public Mono<Long> incrementalSync(int perPage) {
        SyncCursor cursor = cursorRepo.findById("expenses")
                .orElseThrow(() -> new IllegalStateException("Brak kursora 'expenses'"));

        LocalDate from = cursor.getLastCreatedAt().toLocalDate();
        LocalDate to   = LocalDate.now();

        return Flux.range(1, MAX_PAGES)
                .concatMap(page -> api.expenseList(from, to, page, perPage)
                        .timeout(REQ_TIMEOUT)
                        .map(list -> reactor.util.function.Tuples.of(page, list))
                        .delayElement(PAGE_PAUSE))
                .takeUntil(t -> t.getT2().isEmpty())
                .doOnNext(t -> log.info("page={} size={}", t.getT1(), t.getT2().size()))
                .flatMapIterable(t -> t.getT2())
                .map(ExpenseMapper::map)
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(e -> repo.upsert(
                        e.getExtId(), e.getUserId(), e.getNumber(), e.getBuyerName(),
                        e.getSellDate(), e.getIssueDate(), e.getCreatedAtApi(),
                        e.getPriceGross(), e.getCurrency(), e.getViewUrl(), e.getClientExtId()))
                .count()
                .doOnSuccess(cnt -> advanceCursorSafely());
    }

    private void advanceCursorSafely() {
        repo.findTopByOrderByCreatedAtApiDesc()
                .map(ExpenseEntity::getCreatedAtApi)
                .ifPresent(max -> {
                    var c = cursorRepo.findById("expenses").orElseThrow();
                    if (max != null && max.isAfter(c.getLastCreatedAt())) {
                        c.setLastCreatedAt(max);
                        cursorRepo.save(c);
                        log.info("Cursor moved to {}", max);
                    }
                });
    }

    public Mono<Long> syncLastTwoMonths(int perPage) {
        final int MAX_PAGES  = 20;            // twardy limit
        final int MAX_ITEMS  = 1000;          // twardy limit rekordów
        final Duration PAGE_PAUSE = Duration.ofMillis(200);
        final Duration REQ_TIMEOUT = Duration.ofSeconds(10);

        LocalDate to = LocalDate.now();
        LocalDate from = to.minusMonths(2);

        return Flux.range(1, MAX_PAGES)                           // 1..MAX_PAGES
                .concatMap(page -> api.expenseList(from, to, page, perPage)
                        .timeout(REQ_TIMEOUT)
                        .doOnNext(list -> log.info("page={} size={}", page, list.size()))
                        .map(list -> reactor.util.function.Tuples.of(page, list))
                        .delayElement(PAGE_PAUSE))
                .takeUntil(t -> t.getT2().isEmpty())   // pusta strona => stop
                .flatMapIterable(t -> t.getT2())
                .take(MAX_ITEMS)
                .map(ExpenseMapper::map)
                .publishOn(Schedulers.boundedElastic())
                .doOnNext(e -> repo.upsert(
                        e.getExtId(), e.getUserId(), e.getNumber(), e.getBuyerName(),
                        e.getSellDate(), e.getIssueDate(), e.getCreatedAtApi(),
                        e.getPriceGross(), e.getCurrency(), e.getViewUrl(), e.getClientExtId()
                ))
                .count(); // Mono<Long>
    }
}
