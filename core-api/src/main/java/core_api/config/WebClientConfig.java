package core_api.config;

import core_api.fakturownia.FakturowniaProps;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
@EnableConfigurationProperties(FakturowniaProps.class)
public class WebClientConfig {

    private static final Logger log = LoggerFactory.getLogger("http.client");

    @Bean
    public  WebClient webClient(WebClient.Builder builder, FakturowniaProps props){
        return builder
                .baseUrl(props.baseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
//                 .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .filter((req, next) -> {
                    String safeUrl = redact(req.url().toString());
                    log.info("REQ {} {}", req.method(), safeUrl);
                    return next.exchange(req)
                            .doOnNext(res -> log.info("RES {}", res.statusCode()));
                })
                .build();
    }

    private static String redact(String url) {
        return url.replaceAll("(?i)(api_token|token|key|secret)=([^&]+)", "$1=****");
    }

}










//private static final Logger log = LoggerFactory.getLogger("http.client");
//
//@Bean
//public WebClient webClient(WebClient.Builder builder, FakturowniaProps props) {
//    return builder
//            .baseUrl(props.baseUrl())
//            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
//            .exchangeStrategies(ExchangeStrategies.builder()
//                    .codecs(cfg -> cfg
//                            .defaultCodecs()
//                            .maxInMemorySize(2 * 1024 * 1024) // 2 MB
//                    )
//                    .build()
//            )
//            .filter((ClientRequest req, ExchangeFunction next) -> {
//                String safeUrl = redact(req.url().toString());
//                log.info("REQ {} {}", req.method(), safeUrl);
//                return next.exchange(req)
//                        .doOnNext(res -> log.info("RES {}", res.statusCode()));
//            })
//            .build();
//}
//
//private static String redact(String url) {
//    return url.replaceAll("(?i)(api_token|token|key|secret)=([^&]+)", "$1=****");
//}
