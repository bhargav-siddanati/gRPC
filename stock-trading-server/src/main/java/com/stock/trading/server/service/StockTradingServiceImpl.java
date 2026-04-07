package com.stock.trading.server.service;

import com.grpc.stock.trading.StockRequest;
import com.grpc.stock.trading.StockResponse;
import com.stock.trading.server.entity.Stock;
import com.stock.trading.server.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;
import com.grpc.stock.trading.StockTreadingServiceGrpc;

@GrpcService
public class StockTradingServiceImpl extends StockTreadingServiceGrpc.StockTreadingServiceImplBase{
    private final StockRepository repository;
    public StockTradingServiceImpl(StockRepository repository){
        this.repository = repository;
    }
    @Override
    public void getStockPrice(StockRequest request, StreamObserver<StockResponse> responseObserver) {
        // super.getStockPrice(request, responseObserver);
        Stock stockData = repository.getStockById(request.getStockSymbol());
        StockResponse response = StockResponse.newBuilder()
                .setStockSymbol(stockData.stockSymbol())
                .setPrice(stockData.price())
                .setTimestamp(stockData.timestamp())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
