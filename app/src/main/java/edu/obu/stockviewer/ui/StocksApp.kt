package edu.obu.stockviewer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import edu.obu.stockviewer.data.Stock
import kotlinx.serialization.Serializable

sealed class Routes {
    @Serializable
    data object StockList

    @Serializable
    data class StockDetail(val symbol: String)
}

@Composable
fun StocksApp(
    viewModel: StocksViewModel = viewModel(
        factory = StocksViewModel.Factory
    )
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.StockList
    ) {
        composable<Routes.StockList> {
            StockListScreen(
                viewModel = viewModel,
                onStockClick = { symbol ->
                    navController.navigate(Routes.StockDetail(symbol))
                }
            )
        }
        composable<Routes.StockDetail> { backStackEntry ->
            val route: Routes.StockDetail = backStackEntry.toRoute()
            StockDetailScreen(
                symbol = route.symbol,
                onUpClick = { navController.navigateUp() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockAppBar(
    title: String,
    modifier: Modifier = Modifier,
    canNavigateBack: Boolean = false,
    onUpClick: () -> Unit = {},
    showSearch: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onSearchToggle: () -> Unit = {}
) {
    if (showSearch && !canNavigateBack) {
        TopAppBar(
            title = {
                TextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search stocks...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    )
                )
            },
            navigationIcon = {
                IconButton(onClick = onSearchToggle) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Close search")
                }
            },
            modifier = modifier,
        )
    } else {
        TopAppBar(
            title = { Text(title) },
            modifier = modifier,
            navigationIcon = {
                if (canNavigateBack) {
                    IconButton(onClick = onUpClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            },
            actions = {
                if (!canNavigateBack) {
                    IconButton(onClick = onSearchToggle) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }
                }
            }
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockListScreen(
    viewModel: StocksViewModel,
    onStockClick: (String) -> Unit
) {
    var isSearchActive by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            StockAppBar(
                title = "Stock Viewer",
                showSearch = isSearchActive,
                searchQuery = viewModel.searchQuery,
                onSearchQueryChange = {viewModel.updateSearchQuery(it)},
                onSearchToggle = {
                    isSearchActive = !isSearchActive
                    if (!isSearchActive) viewModel.updateSearchQuery("")
                }
            )
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            when (val uiState = viewModel.stocksUiState) {
                is StocksUiState.Loading -> LoadingScreen()
                is StocksUiState.Success -> StockGrid(
                    stocks = viewModel.filteredStocks,
                    onStockClick = onStockClick
                )

                is StocksUiState.Error -> ErrorScreen()
            }
        }
    }
}

@Composable
fun StockGrid(
    stocks: List<Stock>,
    onStockClick: (String) -> Unit
) {
    LazyColumn {
        items(items = stocks, key = { stock -> stock.symbol }) { stock ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onStockClick(stock.symbol) }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stock.symbol,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stock.description,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(
            modifier = Modifier
                .padding(bottom = 20.dp)
                .size(60.dp)
        )
        Text(text = "Loading...", fontSize = 30.sp)
    }
}

@Composable
fun ErrorScreen() {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = "Error loading data.", fontSize = 18.sp)
        Text(text = "Check your internet connection.")
    }
}