package core_api.fakturownia;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fakturownia")
public record FakturowniaProps(String baseUrl, String apiToken) {
}
