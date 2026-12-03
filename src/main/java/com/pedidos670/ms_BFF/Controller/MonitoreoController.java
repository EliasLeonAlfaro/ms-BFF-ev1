
package com.pedidos670.ms_BFF.Controller;

import com.pedidos670.ms_BFF.clients.MonitoreoClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@RestController
@RequestMapping("/api/bff/monitoreo")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class MonitoreoController {

    private final MonitoreoClient monitoreoClient;

    @GetMapping("/kafka/resumen")
    public Object kafkaResumen() {
        return monitoreoClient.analyticsResumen();
    }

    @GetMapping("/kafka/productos")
    public Object kafkaProductos() {
        return monitoreoClient.analyticsProductos();
    }

    @GetMapping("/kafka/cluster")
    public Object kafkaCluster() {
        return monitoreoClient.kafkaCluster();
    }

    @GetMapping("/kafka/topics")
    public Object kafkaTopics() {
        return monitoreoClient.kafkaTopics();
    }

    @GetMapping("/kafka/groups")
    public Object kafkaGroups() {
        return monitoreoClient.kafkaGroups();
    }

    @GetMapping("/rabbit/resumen")
    public Object rabbitResumen() {
        return monitoreoClient.rabbitResumen();
    }

    @GetMapping("/rabbit/queues")
    public Object rabbitQueues() {
        return monitoreoClient.rabbitQueues();
    }

    @GetMapping("/rabbit/nodes")
    public Object rabbitNodes() {
        return monitoreoClient.rabbitNodes();
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<Map<String, String>> manejarError() {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error",
                        "Servicio de monitoreo no disponible"
                ));
    }
}
