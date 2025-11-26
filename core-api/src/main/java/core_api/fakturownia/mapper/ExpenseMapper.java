package core_api.fakturownia.mapper;

import core_api.fakturownia.dto.ExpenseListItem;
import core_api.fakturownia.entity.ExpenseEntity;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public final class ExpenseMapper {
    private ExpenseMapper() {}

    public static ExpenseEntity map(ExpenseListItem dto) {
        var e = new ExpenseEntity();

        e.setPriceGross(parseMoney(dto.priceGross()));
        e.setExtId(dto.id());
        e.setUserId(parseLongSafe(dto.userId()));   // ⬅️ tu
        e.setClientExtId(dto.clientId());
        e.setNumber(dto.number());
        e.setBuyerName(dto.buyerName());
        e.setSellDate(parseDate(dto.sellDate()));
        e.setIssueDate(parseDate(dto.issueDate()));
        e.setCreatedAtApi(parseOffset(dto.createdAt()));
        e.setCurrency(dto.currency());
        e.setViewUrl(dto.viewUrl());
        return e;
    }

    private static BigDecimal parseMoney(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("priceGross is null");
        }

        String t = raw.trim();
        if (t.isEmpty()) {
            throw new IllegalArgumentException("priceGross is blank");
        }

        t = t.replace("\u00A0", "")                  // NBSP
                .replace(" ", "")
                .replaceAll("[^0-9,.-]", "");           // usuń symbole walut

        boolean negative = t.startsWith("-");
        if (negative) {
            t = t.substring(1);
        }
        t = t.replace("-", "");

        int commaCount = countOccurrences(t, ',');
        int dotCount   = countOccurrences(t, '.');
        int lastComma  = t.lastIndexOf(',');
        int lastDot    = t.lastIndexOf('.');

        String normalized = t;

        if (commaCount > 0 && dotCount > 0) {
            if (lastComma > lastDot) {
                normalized = normalized.replace(".", "");
                normalized = normalized.replace(',', '.');
            } else {
                normalized = normalized.replace(",", "");
            }
        } else if (commaCount > 0) {
            if (looksLikeDecimalPart(t, ',')) {
                normalized = normalized.replace(',', '.');
            } else {
                normalized = normalized.replace(",", "");
            }
        } else if (dotCount > 0) {
            if (!looksLikeDecimalPart(t, '.')) {
                normalized = normalized.replace(".", "");
            }
        }

        if (normalized.isEmpty() || !normalized.matches("\\d+(\\.\\d+)?")) {
            throw new IllegalArgumentException("priceGross has invalid format: " + raw);
        }

        var value = new BigDecimal(normalized).setScale(2, RoundingMode.HALF_UP);
        if (negative) {
            value = value.negate();
        }
        return value;
    }

    private static boolean looksLikeDecimalPart(String value, char separator) {
        int idx = value.lastIndexOf(separator);
        if (idx < 0) return false;
        int decimals = value.length() - idx - 1;
        return decimals > 0 && decimals <= 2;
    }

    private static int countOccurrences(String value, char ch) {
        int count = 0;
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) == ch) count++;
        }
        return count;
    }

    private static LocalDate parseDate(String s) {
        return (s == null || s.isBlank()) ? null : LocalDate.parse(s);
    }

    private static OffsetDateTime parseOffset(String s) {
        return (s == null || s.isBlank()) ? null : OffsetDateTime.parse(s);
    }

    private static Long parseLongSafe(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty() || !s.chars().allMatch(Character::isDigit)) return null;
        try { return Long.parseLong(s); } catch (NumberFormatException ex) { return null; }
    }


}
