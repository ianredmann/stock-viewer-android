package edu.obu.stockviewer.data

class StockRepository(private val stockApiService: StockApiService){
    suspend fun getStocks(): List <Stock> = stockApiService.getStocks()

    suspend fun getStockQuote(symbol: String): StockQuote =
        stockApiService.getStockQuote(symbol)

    suspend fun getStockProfile(symbol: String): StockProfile =
        stockApiService.getStockProfile(symbol)
}