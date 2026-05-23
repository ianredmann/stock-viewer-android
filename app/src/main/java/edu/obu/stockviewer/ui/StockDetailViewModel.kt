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
import edu.obu.stockviewer.data.StockProfile
import edu.obu.stockviewer.data.StockQuote
import edu.obu.stockviewer.data.StockRepository
import kotlinx.coroutines.launch

sealed class StockDetailUiState {
    data class Success(
        val quote: StockQuote,
        val profile: StockProfile
    ) : StockDetailUiState()
    data object Error: StockDetailUiState()
    data object Loading: StockDetailUiState()
}

class StockDetailViewModel(
    private val stocksRepository: StockRepository
): ViewModel() {
    var stockDetailUiState: StockDetailUiState by mutableStateOf(StockDetailUiState.Loading)
        private set

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as StocksApplication)
                StockDetailViewModel(application.stocksRepository)
            }
        }
    }

    fun loadStockDetail(symbol: String){
        viewModelScope.launch {
            stockDetailUiState = StockDetailUiState.Loading
            stockDetailUiState = try {
                val quote = stocksRepository.getStockQuote(symbol)
                val profile = stocksRepository.getStockProfile(symbol)
                StockDetailUiState.Success(quote, profile)
            } catch (ex: Exception) {
                StockDetailUiState.Error
            }
        }
    }
}