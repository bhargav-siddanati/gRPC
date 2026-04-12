package com.stock.trading.client.config;

import com.grpc.stock.trading.StockTreadingServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;
import org.springframework.grpc.client.ImportGrpcClients;

/**
 * This configuration class sets up the gRPC client stubs for the Stock Trading application. It uses
 * Spring's gRPC support to create and manage the gRPC channels and stubs. The @ImportGrpcClients
 * annotation automatically scans for gRPC client interfaces in the specified package and creates
 * corresponding stubs. @ImportGrpcClients scanner is designed to automatically register Blocking
 * Stubs (...BlockingStub) and Future Stubs, but it does not automatically register the
 * Async/Bi-Directional Stubs (...Stub) that you are now trying to use for your streaming call. So,
 * when you are working on the Async stub you should create the Async stub manually as shown in the
 * code below.
 */
@Configuration
@ImportGrpcClients(basePackages = "com.grpc.stock.trading")
public class GRPCClientConfig {

  /**
   * Manual way of creating the GRPCClient id. This can be mapped in the application.yml to redirect
   * the traffic to the server. This bean creates a blocking stub for the StockTreadingService using
   * Spring gRPC's channel factory. The channel is created based on the configuration specified in
   * application.yml, where "stock-treading-service" should match the key defined for the gRPC
   * service.
   *
   * @param channels
   * @return
   */
  /*@Bean
  public StockTreadingServiceGrpc.StockTreadingServiceBlockingStub userServiceStub(GrpcChannelFactory channels) {
      // This "user-service" string must exactly match the key in your application.yml
      return StockTreadingServiceGrpc.newBlockingStub(channels.createChannel("stock-treading-service"));
  }*/

  /**
   * The below two beans are used when you want to crate the stubs two beans of Blocking and Async
   * stubs using the ManagedChannel.
   */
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

  /**
   * Manual way of creating the GRPC client due to the ImportGrpcClient does not create the Async
   * stub by default.
   *
   * @param channels
   * @return
   */
  @Bean
  public StockTreadingServiceGrpc.StockTreadingServiceStub asyncStub(GrpcChannelFactory channels) {
    // This creates the async stub using Spring gRPC's channel factory
    return StockTreadingServiceGrpc.newStub(channels.createChannel("stock-treading-service"));
  }
}
