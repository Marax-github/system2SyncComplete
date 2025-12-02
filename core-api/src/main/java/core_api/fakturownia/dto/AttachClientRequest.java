package core_api.fakturownia.dto;

import java.math.BigDecimal;

public record AttachClientRequest(
        Long clientExtId,
        BigDecimal collectionAmount,
        String collectionCurrency,
        String collectionNote
) {
}
