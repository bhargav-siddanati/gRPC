package com.stock.trading.client.service;

import com.grpc.stock.trading.StockRequest;
import com.grpc.stock.trading.StockResponse;
import com.grpc.stock.trading.StockTreadingServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class StockClientService {

  /*@Autowired
  @Qualifier("blockingClient")
  private StockTreadingServiceGrpc.StockTreadingServiceBlockingStub stockTradingServiceSingleDirectionalClient;*/

  @Autowired
  //    @Qualifier("asyncStub")
  private StockTreadingServiceGrpc.StockTreadingServiceStub stockTradingServiceBiDirectionalClient;

  /**
   * This method demonstrates a simple unary gRPC call to fetch stock price details for a given
   * stock symbol.
   *
   * @param stockSymbol
   * @return
   */
  /*public StockResponse getStockPriceDetails(String stockSymbol){
      StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
      return stockTradingServiceSingleDirectionalClient.getStockPrice(request);
  }*/

  /**
   * This method demonstrates a server streaming gRPC call to subscribe to stock price updates for
   * a given stock symbol. It uses a StreamObserver to handle incoming stock price updates from the
   * server.
   *
   * @param stockSymbol
   */

  public void subScribeStockPrice(String stockSymbol) {
    StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
    stockTradingServiceBiDirectionalClient.subscribeStockPrice(
        request,
        new StreamObserver<StockResponse>() {
          @Override
          public void onNext(StockResponse stockResponse) {
            System.out.println(
                "Received Stock Price Update: "
                    + stockResponse.getStockSymbol()
                    + " - Price: "
                    + stockResponse.getPrice()
                    + " at "
                    + stockResponse.getTimestamp());
          }

          @Override
          public void onError(Throwable throwable) {
            System.out.println(
                "Error occurred during the subscription price Client Streaming process: "
                    + throwable.getMessage());
          }

          @Override
          public void onCompleted() {
            System.out.println("Subscription completed.");
          }
        });
  }
}
