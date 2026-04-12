package com.stock.trading.client.service;

import com.grpc.stock.trading.*;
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
   * This method demonstrates a server streaming gRPC call to subscribe to stock price updates for a
   * given stock symbol. It uses a StreamObserver to handle incoming stock price updates from the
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

  public void placeBulkStockOrders(){
      StreamObserver<OrderSummary> responseObserver = new StreamObserver<OrderSummary>() {
          @Override
          public void onNext(OrderSummary orderSummary) {
            System.out.println("Order summary received from the server");
            System.out.println("Received Order Summary: " + orderSummary);
          }

          @Override
          public void onError(Throwable throwable) {
            System.out.println("Error occurred during bulk stock orders processing: " + throwable.getMessage());
          }

          @Override
          public void onCompleted() {
            System.out.println("Bulk stock orders processing completed.");
          }
      };
      StreamObserver<StockOrder> stockOrderStreamObserver = stockTradingServiceBiDirectionalClient.bulkStockOrders(responseObserver);

      try{
          stockOrderStreamObserver.onNext(StockOrder.newBuilder()
                  .setOrderId("1")
                  .setStockSymbol("AAPL")
                  .setPrice(150.0)
                  .setOrderType("BUY")
                  .setQuantity(100)
                  .build());
          stockOrderStreamObserver.onNext(StockOrder.newBuilder()
                  .setOrderId("2")
                  .setStockSymbol("PL")
                  .setPrice(10.0)
                  .setOrderType("BUY")
                  .setQuantity(10)
                  .build());
          stockOrderStreamObserver.onNext(StockOrder.newBuilder()
                  .setOrderId("3")
                  .setStockSymbol("AL")
                  .setPrice(250.0)
                  .setOrderType("BUY")
                  .setQuantity(1000)
                  .build());
          stockOrderStreamObserver.onCompleted();
      }catch(Exception e){
            System.out.println("Exception occurred during the bulk stock orders Client Streaming process: " + e.getMessage());
            stockOrderStreamObserver.onError(e);
      }
  }

  public void liveStatus() throws InterruptedException {
      StreamObserver<com.grpc.stock.trading.StockOrder> stockOrderStreamObserver = stockTradingServiceBiDirectionalClient.liveTrading(new StreamObserver<TradeStatus>() {
          @Override
          public void onNext(TradeStatus tradeStatus) {
              System.out.println("Received Trade Status Update: " + tradeStatus);
          }

          @Override
          public void onError(Throwable throwable) {
              System.out.println("Error occurred during live trading Client Streaming process: " + throwable.getMessage());
          }

          @Override
          public void onCompleted() {
              System.out.println("Live trading subscription completed.");
          }
      });
      for(int i=0; i<10; i++){
          StockOrder order = StockOrder.newBuilder()
                    .setOrderId(String.valueOf(i))
                    .setStockSymbol("AAPL")
                    .setPrice(150.0 + i)
                    .setOrderType("BUY")
                    .setQuantity(100 + i)
                    .build();
          stockOrderStreamObserver.onNext(order);
          Thread.sleep(2000);
      }
      stockOrderStreamObserver.onCompleted();
  }
}
