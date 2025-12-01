package core_api.fakturownia.controller;

import com.fasterxml.jackson.databind.JsonNode;
import core_api.fakturownia.dto.ClientListItem;
import core_api.fakturownia.dto.ExpenseListItem;
import core_api.fakturownia.entity.ClientEntity;
import core_api.fakturownia.entity.ExpenseEntity;
import core_api.fakturownia.repo.CursorRepo;
import core_api.fakturownia.repo.ClientRepo;
import core_api.fakturownia.repo.ExpenseRepo;
import core_api.fakturownia.service.ClientSyncService;
import core_api.fakturownia.service.ExpenseSyncService;
import core_api.fakturownia.service.FakturowniaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fakturownia")
@RequiredArgsConstructor
@Slf4j
public class FakturowniaController {

    private final FakturowniaService fakturowniaService;
    private final ExpenseSyncService expenseSyncService;
    private final ClientSyncService clientSyncService;
    private final CursorRepo cursorRepo;
    private final ClientRepo clientRepo;
    private final ExpenseRepo expenseRepo;

    @GetMapping("/ping")
    public Mono<Boolean> ping(){
        return fakturowniaService.ping();
    }

    @GetMapping("/clients")
    public Mono<List<ClientListItem>> clientList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int perPage
    ){
        return fakturowniaService.clientList(page, perPage)
                .doOnNext(list -> log.info("LIST clients page={} size={}",page, list.size()));
    }

    @GetMapping("/clients/searchByName")
    public Mono<Page<ClientEntity>> searchClientsByName(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer limit // backward compatibility
    ) {
        String query = name == null ? "" : name.trim();

        int effectiveSize = size > 0 ? size : (limit != null ? limit : 10);
        effectiveSize = Math.min(Math.max(effectiveSize, 1), 50);
        int safePage = Math.max(page, 0);
        var pageable = PageRequest.of(safePage, effectiveSize, Sort.by("name").ascending());

        return Mono.fromCallable(() ->
                        query.length() < 2
                                ? clientRepo.findAll(pageable)
                                : clientRepo.findByNameContainingIgnoreCase(query, pageable))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/clients/sync")
    public Mono<Long> syncClients(@RequestParam(defaultValue = "100") int perPage) {
        return clientSyncService.incrementalSync(perPage);
    }

    @GetMapping("/clients/{extId}/expenses")
    public Mono<Page<ExpenseEntity>> expensesForClient(
            @PathVariable Long extId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "issueDate,desc") String sort
    ) {
        int safeSize = Math.min(Math.max(size, 1), 100);
        int safePage = Math.max(page, 0);
        Sort sortSpec = resolveSort(sort);
        var pageable = PageRequest.of(safePage, safeSize, sortSpec);

        return Mono.fromCallable(() -> expenseRepo.findByClientExtId(extId, pageable))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @GetMapping("/expense")
    public Mono<List<ExpenseListItem>> expenseList(
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "10") int perPage,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ){
        // domyślny zakres: ostatnie 2 miesiące do dziś
        if (to == null)   to = LocalDate.now();
        if (from == null) from = to.minusMonths(2);

        // prosta walidacja
        if (from.isAfter(to)) {
            var tmp = from; from = to; to = tmp; // albo rzuć 400
        }

        return fakturowniaService
                .expenseList(from, to, page, perPage) // UWAGA: kolejność from, to
                .doOnNext(list -> log.info("LIST expenses page={} size={}", page, list.size()));
    }

    @GetMapping("/expense/sync")
    public Mono<Long> sync(@RequestParam(defaultValue = "50") int perPage) {
        return expenseSyncService.syncLastTwoMonths(perPage);
    }

    @GetMapping("/expense/{id}/raw")
    public Mono<JsonNode> getExpense(@PathVariable Long id){
        return fakturowniaService.getExpense(id);
    }

    @GetMapping("/expense/cursor")
    public Map<String,Object> cursor() {
        var c = cursorRepo.findById("expenses").orElseThrow();
        var max = expenseRepo.findTopByOrderByCreatedAtApiDesc()
                .map(ExpenseEntity::getCreatedAtApi)
                .orElse(null);
        return Map.of("cursor", c.getLastCreatedAt(), "max_created_at_api", max, "rows", expenseRepo.count());
    }

    private Sort resolveSort(String raw) {
        if (raw == null || raw.isBlank()) {
            return Sort.by(Sort.Order.desc("issueDate"));
        }

        var parts = raw.split(",", 2);
        String property = normalizeSortProperty(parts[0]);
        var direction = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1]))
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return Sort.by(new Sort.Order(direction, property));
    }

    private String normalizeSortProperty(String property) {
        return switch (property == null ? "" : property.trim()) {
            case "sellDate" -> "sellDate";
            case "createdAtApi" -> "createdAtApi";
            case "priceGross" -> "priceGross";
            case "number" -> "number";
            default -> "issueDate"; // domyślne i fallback
        };
    }
}
