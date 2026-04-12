package com.stock.trading.server.service;

import com.grpc.stock.trading.StockRequest;
import com.grpc.stock.trading.StockResponse;
import com.stock.trading.server.entity.Stock;
import com.stock.trading.server.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
import com.grpc.stock.trading.StockTreadingServiceGrpc;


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
}
