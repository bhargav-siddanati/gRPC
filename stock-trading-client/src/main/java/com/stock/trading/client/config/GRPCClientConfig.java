package com.stock.trading.client.config;

import com.grpc.stock.trading.StockTreadingServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.grpc.client.ImportGrpcClients;

@Configuration
@ImportGrpcClients(basePackages = "com.grpc.stock.trading")
public class GRPCClientConfig {
    /*@Bean
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub userServiceStub(GrpcChannelFactory channels) {
        // This "user-service" string must exactly match the key in your application.yml
        return StockTreadingServiceGrpc.newBlockingStub(channels.createChannel("stock-treading-service"));
    }*/
}
