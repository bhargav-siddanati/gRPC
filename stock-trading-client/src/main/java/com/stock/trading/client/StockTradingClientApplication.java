package com.stock.trading.client;

import com.stock.trading.client.service.StockClientService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StockTradingClientApplication implements CommandLineRunner {

	private final StockClientService stockClientService;

    public StockTradingClientApplication(StockClientService stockClientService) {
        this.stockClientService = stockClientService;
    }


    public static void main(String[] args) {
		SpringApplication.run(StockTradingClientApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		// get stock price details for a specific stock symbol
    	// System.out.println("Stock Details for the AAPL : " + stockClientService.getStockPriceDetails("AAPL"));

		// subscribe to stock price updates for a specific stock symbol
		stockClientService.subScribeStockPrice("AAPL");

		// bulk stock orders example
		stockClientService.placeBulkStockOrders();

		//live stock price updates example
		stockClientService.liveStatus();
	}
}
