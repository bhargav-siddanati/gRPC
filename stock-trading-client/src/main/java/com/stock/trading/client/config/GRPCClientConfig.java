package com.stock.trading.client.config;

import com.grpc.stock.trading.StockTreadingServiceGrpc;
import io.grpc.ManagedChannel;
import org.springframework.beans.factory.annotation.Qualifier;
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

    /*@Bean
    @Qualifier("blockingStub")
    public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub blockingStub(
            @Qualifier("primaryChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    @Qualifier("asyncStub")
    public StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub(
            @Qualifier("primaryChannel") ManagedChannel channel) {
        return StockTreadingServiceGrpc.newStub(channel);
    }*/

    /*@Bean
    public StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub(GrpcChannelFactory channels) {
        // This creates the async stub using Spring gRPC's channel factory
        return StockTreadingServiceGrpc.newStub(channels.createChannel("stock-treading-service"));
    }*/
}
