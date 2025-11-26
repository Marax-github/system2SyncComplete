package core_api.fakturownia.controller;

import com.fasterxml.jackson.databind.JsonNode;
import core_api.fakturownia.dto.ClientListItem;
import core_api.fakturownia.dto.ExpenseListItem;
import core_api.fakturownia.entity.ExpenseEntity;
import core_api.fakturownia.repo.CursorRepo;
import core_api.fakturownia.repo.ExpenseRepo;
import core_api.fakturownia.service.ClientSyncService;
import core_api.fakturownia.service.ExpenseSyncService;
import core_api.fakturownia.service.FakturowniaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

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
    private final ExpenseRepo repo;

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

    @GetMapping("/clients/sync")
    public Mono<Long> syncClients(@RequestParam(defaultValue = "100") int perPage) {
        return clientSyncService.incrementalSync(perPage);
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
        var max = repo.findTopByOrderByCreatedAtApiDesc()
                .map(ExpenseEntity::getCreatedAtApi)
                .orElse(null);
        return Map.of("cursor", c.getLastCreatedAt(), "max_created_at_api", max, "rows", repo.count());
    }



}
