package com.pedidos670.ms_BFF.clients;


import tools.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class MonitoreoClient {

    private final RestClient analytics;
    private final RestClient kafka;
    private final RestClient eventos;
    private final RestClient rabbit;

    public MonitoreoClient(
            @Value("${monitoreo.analytics.url:http://ms-analytics:8086}") String analyticsUrl,
            @Value("${monitoreo.kafka.url:http://ms-kafka-admin:8085}") String kafkaUrl,
            @Value("${monitoreo.eventos.url:http://ms-eventos-rabbit:8087}") String eventosUrl,
            @Value("${monitoreo.rabbit.url:http://rabbitmq:15672}") String rabbitUrl,
            @Value("${monitoreo.rabbit.username:}") String rabbitUsername,
            @Value("${monitoreo.rabbit.password:}") String rabbitPassword
    ) {
        analytics = cliente(analyticsUrl).build();
        kafka = cliente(kafkaUrl).build();
        eventos = cliente(eventosUrl).build();

        rabbit = cliente(rabbitUrl)
                .defaultHeaders(headers ->
                        headers.setBasicAuth(
                                rabbitUsername,
                                rabbitPassword
                        ))
                .build();
    }

    private RestClient.Builder cliente(String url) {
        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);

        return RestClient.builder()
                .baseUrl(url)
                .requestFactory(factory);
    }

    private JsonNode consultar(RestClient client, String ruta) {
        return client.get()
                .uri(ruta)
                .retrieve()
                .body(JsonNode.class);
    }

    public JsonNode analyticsResumen() {
        return consultar(analytics, "/api/analytics/resumen");
    }

    public JsonNode analyticsProductos() {
        return consultar(analytics, "/api/analytics/productos");
    }

    public JsonNode kafkaCluster() {
        return consultar(kafka, "/api/kafka-admin/cluster");
    }

    public List<JsonNode> kafkaTopics() {
        return List.of(
                consultar(kafka,
                        "/api/kafka-admin/topics/pedidos.analytics.v1"),
                consultar(kafka,
                        "/api/kafka-admin/topics/catalogo.analytics.v1")
        );
    }

    public List<JsonNode> kafkaGroups() {
        return List.of(
                consultar(kafka,
                        "/api/kafka-admin/consumer-groups/pedidos-analytics-group"),
                consultar(kafka,
                        "/api/kafka-admin/consumer-groups/catalogo-analytics-group")
        );
    }

    public JsonNode rabbitResumen() {
        return consultar(eventos, "/api/eventos/resumen");
    }

    public JsonNode rabbitQueues() {
        return consultar(rabbit, "/api/queues/pedidos670");
    }

    public JsonNode rabbitNodes() {
        return consultar(rabbit, "/api/nodes");
    }
}
