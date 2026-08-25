package com.vcarrin87.order.grpc;

import java.io.IOException;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import io.grpc.Server;
import io.grpc.ServerBuilder;

@Component
@EnableConfigurationProperties(GrpcServerProperties.class)
public class GrpcServerRunner {

    private final OrderGrpcEndpoint endpoint;
    private final GrpcServerProperties properties;
    private Server server;

    public GrpcServerRunner(OrderGrpcEndpoint endpoint, GrpcServerProperties properties) {
        this.endpoint = endpoint;
        this.properties = properties;
    }

    @PostConstruct
    public void start() throws IOException {
        server = ServerBuilder.forPort(properties.port()).addService(endpoint).build().start();
        Thread awaitThread = new Thread(() -> {
            try {
                server.awaitTermination();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }, "grpc-server-await");
        awaitThread.setDaemon(false);
        awaitThread.start();
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }
}
