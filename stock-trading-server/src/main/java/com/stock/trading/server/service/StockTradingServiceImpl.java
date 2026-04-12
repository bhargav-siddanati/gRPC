package com.stock.trading.server.service;

import com.grpc.stock.trading.*;
import com.stock.trading.server.entity.Stock;
import com.stock.trading.server.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;


import java.time.Instant;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@GrpcService
public class StockTradingServiceImpl extends StockTreadingServiceGrpc.StockTreadingServiceImplBase{
    private final StockRepository repository;

    public StockTradingServiceImpl(StockRepository repository){
        this.repository = repository;
    }

    @Override
    public void getStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        Stock stockData = repository.getStockById(request.getStockSymbol());
        StockResponse response = StockResponse.newBuilder()
                .setStockSymbol(stockData.stockSymbol())
                .setPrice(stockData.price())
                .setTimestamp(stockData.timestamp())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void subscribeStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        String symbol = request.getStockSymbol();
        try{
            for(int i=0; i<10; i++){
                StockResponse response = StockResponse.newBuilder()
                        .setStockSymbol(symbol)
                        .setPrice(new Random().nextDouble() * 2000)
                        .setTimestamp(Instant.now().toString())
                        .build();
                responseObserver.onNext(response);
                TimeUnit.SECONDS.sleep(2);
            }
            responseObserver.onCompleted();
        } catch(Exception e){
            System.out.println("Exception occurred during the subscription price Server Streaming process: " + e.getMessage());
            responseObserver.onError(e);
        }
    }
    /*
        grpcurl -d @ \
        -plaintext \
        -import-path~/<Path> \
        -proto stock-trading.proto \
        localhost:9090 \
        stocktrading.StockTreadingService/bulkStockOrders < order.txt

        Request Body:
        {"order_id": "1", "order_type": "BUY", "price": 67, "quantity":100, "stock_symbol": "AAPL"}
     */
    @Override
    public StreamObserver<StockOrder> bulkStockOrders(StreamObserver<OrderSummary> responseObserver) {
        return new StreamObserver<StockOrder>() {
            private int totalOrders = 0;
            private double totalAmount = 0;
            private int successCount = 0;
            @Override
            public void onNext(StockOrder stockOrder) {
                totalOrders++;
                totalAmount = stockOrder.getPrice() * stockOrder.getQuantity();
                successCount++;
                System.out.println("Received Order : " + stockOrder);
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Error occurred during bulk stock orders processing: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                OrderSummary build = OrderSummary.newBuilder()
                        .setTotalOrders(totalOrders)
                        .setTotalAmount(totalAmount)
                        .setSuccessfulOrders(successCount)
                        .build();
                responseObserver.onNext(build);
                responseObserver.onCompleted();
            }
        };
    }

    /*
        grpcurl -d @ \
        -plaintext \
        -import-path~/<Path> \
        -proto stock-trading.proto \
        localhost:9090 \
        stocktrading.StockTreadingService/liveTrading < order.txt

        Request Body:
        {"order_id": "1", "order_type": "BUY", "price": 67, "quantity":100, "stock_symbol": "AAPL"}
     */

    @Override
    public StreamObserver<com.grpc.stock.trading.StockOrder> liveTrading(StreamObserver<com.grpc.stock.trading.TradeStatus> responseObserver) {
        return new StreamObserver<com.grpc.stock.trading.StockOrder>() {
            @Override
            public void onNext(com.grpc.stock.trading.StockOrder stockOrder) {
                System.out.println("Received live trading order: " + stockOrder);
                String orderStatus = "Success";
                String message = "Order processed successfully";
                if(stockOrder.getQuantity()<=0){
                    orderStatus = "Failed";
                    message = "Invalid quantity. Order failed.";
                }
                TradeStatus tradeStatus = TradeStatus.newBuilder()
                        .setOrderId(stockOrder.getOrderId())
                        .setStatus(orderStatus)
                        .setMessage(message)
                        .setTimestamp(Instant.now().toString())
                        .build();
                responseObserver.onNext(tradeStatus);
            }

            @Override
            public void onError(Throwable throwable) {
                System.out.println("Error occurred during live trading processing: " + throwable.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Live trading session completed.");
                responseObserver.onCompleted();
            }
        };
    }
}
