package edu.obu.stockviewer.data

data class StockProfile(
    val name: String? = null,
    val ticker: String? = null,
    val exchange: String? = null,
    val finnhubIndustry: String? = null,
    val weburl: String? = null,
    val country: String? = null,
    val currency: String? = null
)