package edu.obu.stockviewer.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.obu.stockviewer.StocksApplication
import edu.obu.stockviewer.data.Stock
import edu.obu.stockviewer.data.StockRepository
import kotlinx.coroutines.launch

sealed class StocksUiState {
    data class Success(val stocks: List<Stock>) : StocksUiState()
    data object Error : StocksUiState()
    data object Loading : StocksUiState()
}

class StocksViewModel(private val stocksRepository: StockRepository) : ViewModel() {
    var stocksUiState: StocksUiState by mutableStateOf(StocksUiState.Loading)
        private set

    var searchQuery: String by mutableStateOf("")

    val filteredStocks: List<Stock>
        get() {
            val currentState = stocksUiState
            if(currentState !is StocksUiState.Success) return emptyList()
            if (searchQuery.isBlank()) return currentState.stocks
            return currentState.stocks.filter { stock ->
                stock.symbol.contains(searchQuery, ignoreCase = true) ||
                stock.description.contains(searchQuery, ignoreCase = true)
            }
        }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as StocksApplication)
                StocksViewModel(application.stocksRepository)
            }
        }
    }

    init {
        getStocks()
    }

    fun getStocks() {
        viewModelScope.launch {
            stocksUiState = StocksUiState.Loading
            stocksUiState = try {
                StocksUiState.Success(stocksRepository.getStocks())
            } catch (ex: Exception) {
                StocksUiState.Error
            }
        }
    }

    fun updateSearchQuery(query: String){
        searchQuery = query
    }
}