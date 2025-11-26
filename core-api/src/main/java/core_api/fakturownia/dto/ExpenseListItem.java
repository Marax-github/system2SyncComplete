package core_api.fakturownia.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExpenseListItem(

        Long id,
        String number,
        @JsonProperty("user_id") String userId,
        @JsonProperty("client_id") Long clientId,
        @JsonProperty("buyer_name") String buyerName,
        @JsonProperty("issue_date") String issueDate,
        @JsonProperty("price_gross") String priceGross,
        String currency,
        @JsonProperty("created_at") String createdAt,
        @JsonProperty("sell_date") String sellDate,
        @JsonProperty("view_url") String viewUrl


) {}

