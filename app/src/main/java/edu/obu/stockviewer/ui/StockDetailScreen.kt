package edu.obu.stockviewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.obu.stockviewer.data.StockProfile
import edu.obu.stockviewer.data.StockQuote

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockDetailScreen(
    symbol: String,
    onUpClick: () -> Unit,
    viewModel: StockDetailViewModel = viewModel(
        factory = StockDetailViewModel.Factory
    )
) {
    LaunchedEffect(symbol) {
        viewModel.loadStockDetail(symbol)
    }

    Scaffold(
        topBar = {
            StockAppBar(
                title = symbol,
                canNavigateBack = true,
                onUpClick = onUpClick
            )
        }
    ) { innerPadding ->
        when(val uiState = viewModel.stockDetailUiState){
            is StockDetailUiState.Loading -> LoadingScreen()
            is StockDetailUiState.Error -> ErrorScreen()
            is StockDetailUiState.Success -> StockDetailContent(
                quote = uiState.quote,
                profile = uiState.profile,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
fun StockDetailContent(
    quote: StockQuote,
    profile: StockProfile,
    modifier: Modifier = Modifier
){
    val changeColor = if ((quote.d ?: 0.0) >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = profile.name ?: "Unknown Company",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "${profile.exchange ?: "N/A"} · ${profile.finnhubIndustry ?: "N/A"} · ${profile.country ?: "N/A"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        Text(
            text = "${quote.c ?: "N/A"}",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "${quote.d ?: "N/A"} (${quote.dp ?: "N/A"}%)",
            style = MaterialTheme.typography.bodyLarge,
            color = changeColor
        )

        HorizontalDivider()

        DetailRow(label = "Open", value = "$${quote.o ?: "N/A"}")
        DetailRow(label = "High", value = "$${quote.h ?: "N/A"}")
        DetailRow(label = "Low", value = "$${quote.l ?: "N/A"}")
        DetailRow(label = "Prev. Close", value = "$${quote.pc ?: "N/A"}")

        HorizontalDivider()

        DetailRow(label = "Currency", value = profile.currency ?: "N/A")
        DetailRow(label = "Website", value = profile.weburl ?: "N/A")
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}