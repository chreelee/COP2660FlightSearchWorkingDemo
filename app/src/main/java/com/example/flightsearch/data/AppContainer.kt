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
package com.example.flightsearch.data

import android.content.Context

interface AppContainer {
    val airportRepository: AirportRepository
}

class AppdataContainer(private val context: Context) : AppContainer {

    override val airportRepository: AirportRepository by lazy {
        // lazy searching of repository to use both DAOs to access favorite and airport database
        OfflineAirportRepository(
            AirportDatabase.getDatabase(context = context).airportDAO(),
            AirportDatabase.getDatabase(context = context).favoriteAirportsDAO()
        )
    }
}