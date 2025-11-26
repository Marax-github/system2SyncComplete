package core_api.fakturownia.service;

import com.fasterxml.jackson.databind.JsonNode;
import core_api.fakturownia.FakturowniaProps;
import core_api.fakturownia.dto.ClientListItem;
import core_api.fakturownia.dto.ExpenseListItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FakturowniaService {

    private final WebClient webClient;
    private final FakturowniaProps props;

    public Mono<Boolean> ping(){
        return webClient.get()
                .uri(u -> u.path("/invoices.json")
                        .queryParam("period", "this_month")
                        .queryParam("page", 1)
                        .queryParam("perPage", 10)
                        .queryParam("api_token", props.apiToken())
                        .build())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .toBodilessEntity()
                .map(resp -> true)
                .onErrorReturn(false);
    }

    public Mono<List<ClientListItem>> clientList(int page, int perPage){
        return webClient.get()
                .uri(u -> u.path("/clients.json")
                        .queryParam("page", page)
                        .queryParam("per_page", perPage)
                        .queryParam("api_token", props.apiToken())
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ClientListItem>>() {});
    }
    public Mono<List<ExpenseListItem>> expenseList(LocalDate from, LocalDate to, int page, int perPage) {
        return webClient.get()
                .uri(u -> u.path("/invoices.json")
                        .queryParam("income", "no")                  // tylko wydatki
                        .queryParam("from", from)                    // LocalDate -> ISO yyyy-MM-dd
                        .queryParam("to", to)
                        .queryParam("page", page)
                        .queryParam("per_page", perPage)
                        .queryParam("api_token", props.apiToken())
                        .build())
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<ExpenseListItem>>() {});
    }

    public Mono<JsonNode> expenseList(){
        return webClient.get()
                .uri(u -> u.path("/invoices.json")
                        .queryParam("income", "no")
                        .queryParam("period", "this_month")
                        .queryParam("page", 1)
                        .queryParam("per_page",10)
                        .queryParam("api_token", props.apiToken())
                        .build())
                .retrieve()
                .bodyToMono(JsonNode.class);
    }

    public Mono<JsonNode> getExpense(Long id) {
        return webClient.get()
                .uri(u -> u.path("/invoices/{id}.json")
                        .queryParam("income", "no")
                        .queryParam("api_token", props.apiToken())
                        .build(id))
                .retrieve()
                .bodyToMono(JsonNode.class);
    }

}