/*
Copyright (C) 2025 aaimran236

   Licensed under the Apache License, Version 2.0 (the "License");
   you may not use this file except in compliance with the License.
   You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
 */
package com.example.flightsearch.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.flightsearch.R
import com.example.flightsearch.data.AirportInfo
import com.example.flightsearch.ui.AppViewModelProvider
import com.example.flightsearch.ui.FavoriteRoutes
import com.example.flightsearch.ui.allPossibleFlights


@Composable
fun HomeScreen( // establish view model and various uistates for instant updates
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.suggestionUiState.collectAsState()
    val searchTerm by viewModel.searchQuery.collectAsState()
    val resultUiState = viewModel.resultUiState
    val favoriteRouteUiState by viewModel.favoriteRouteUiState.collectAsState()

    Scaffold(
        topBar = {
            FlightSearchTopAppBar()
        }
    ) { innerPadding ->

        Column(
            modifier= Modifier.fillMaxSize()
                .padding( innerPadding)
        ) {
            searchFlight( // search bar
                searchText = searchTerm,
                onValueChange = viewModel::onQueryChanged,
            )

            Spacer(Modifier.height(10.dp))

            if (resultUiState.isDepartureSelected){
                val availableFlightList by viewModel.getListOfAvailableFlights().collectAsState(emptyList())
                allPossibleFlights(
                    departureInfo = resultUiState.departureInfo,
                    availableFlights = availableFlightList,

                    onFavoriteClick = viewModel::addToFavorites,

                    title = "Flight from ${resultUiState.departureInfo.iataCode}",
                    isFavorite = false
                )
            }else{
                if (searchTerm.isEmpty() && favoriteRouteUiState.routeList.isNotEmpty()){
                    FavoriteRoutes(
                        title = stringResource(R.string.favorite_routes),
                        favoriteRouteLIst = favoriteRouteUiState.routeList,
                        onRemoveClick = viewModel::removeFromFavorites,
                        isFavorite = true
                    )
                }else{
                    FlightSuggestions(
                        onSuggestionClick={iataCode,name->
                            viewModel.updateDeparture(iataCode,name)
                        },
                        suggestions = uiState.suggestionList,
                    )
                }
            }
        }
    }
}


@Composable
fun searchFlight( // search bar
    searchText: String,
    onValueChange:(String)-> Unit,
){
    Column() {
        OutlinedTextField(
            value = searchText,
            onValueChange=onValueChange,
            placeholder = { Text(stringResource(R.string.search_flight)) },

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            singleLine = true,
            shape = RoundedCornerShape(50),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search, // search leading icon
                    contentDescription = "Search Icon"
                )
            },

            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer, // Light blue-ish background
                unfocusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                focusedIndicatorColor = Color.Transparent, // Hide the outline line if you want purely flat look
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent
            )
        )
    }
}

// populates list of FlightSuggestionItems for each relevant suggestion when typing
@Composable
fun FlightSuggestions(
    suggestions: List<AirportInfo>,
    onSuggestionClick:(String, String)-> Unit,

){
    LazyColumn(
    ) {
        items(suggestions, key = { it.iataCode }) {
                suggestion->
            FlightSuggestionItem(
                suggestion=suggestion,
                modifier=Modifier
                    .fillMaxWidth()
                    .clickable {
                        onSuggestionClick(suggestion.iataCode,suggestion.fullAirportName)
                    },

            )
        }
    }
}

// each item that includes iata code and full name
@Composable
fun FlightSuggestionItem(
    suggestion: AirportInfo,
    modifier: Modifier= Modifier,
){
    Row(
        modifier = modifier
            .padding(vertical = 5.dp, horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text( // iata code
            text = suggestion.iataCode,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(10.dp))
        Text( // full name
            text = suggestion.fullAirportName,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            maxLines = 1, // Truncate if too long
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchTopAppBar(){
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.app_name)
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = Color.White
        ),
    )
}