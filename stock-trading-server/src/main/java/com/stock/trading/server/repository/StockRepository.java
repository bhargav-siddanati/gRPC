package com.stock.trading.server.repository;

import com.stock.trading.server.entity.Stock;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Random;
@Repository
public class StockRepository {
    public Stock getStockById(String stockSymbol) {
        return new Stock(stockSymbol, new Random().nextDouble()*100, String.valueOf(Instant.now()));
    }
}
