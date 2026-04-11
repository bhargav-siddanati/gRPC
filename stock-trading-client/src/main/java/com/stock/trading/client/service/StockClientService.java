package com.stock.trading.client.service;

import com.grpc.stock.trading.StockRequest;
import com.grpc.stock.trading.StockResponse;
import com.grpc.stock.trading.StockTreadingServiceGrpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StockClientService {

    @Autowired
    private StockTreadingServiceGrpc.StockTreadingServiceBlockingStub stockTradingServiceSingleDirectionalClient;

    public StockResponse getStockPriceDetails(String stockSymbol){
        StockRequest request = StockRequest.newBuilder().setStockSymbol(stockSymbol).build();
        return stockTradingServiceSingleDirectionalClient.getStockPrice(request);
    }
}
