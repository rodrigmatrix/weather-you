package com.rodrigmatrix.weatheryou.addlocation

import com.rodrigmatrix.weatheryou.core.viewmodel.ViewState
import com.rodrigmatrix.weatheryou.domain.model.City
import com.rodrigmatrix.weatheryou.domain.model.SearchAutocompleteLocation

data class AddLocationViewState(
    val searchText: String = "",
    val isLoading: Boolean = false,
    val showKeepTyping: Boolean = false,
    val showEmptyState: Boolean = false,
    val showClickToSearch: Boolean = false,
    /** The city that is added after an ad, while the user decides about it. */
    val adOfferCity: String? = null,
    val locationsList: List<SearchAutocompleteLocation> = emptyList(),
    val famousLocationsList: List<City> = emptyList(),
    /**
     * Incremented when an add attempt ends without a loading transition (e.g. the free location
     * limit was hit before starting). UI can key local "adding" indicators off this tick so they
     * clear even when no navigation happens (TV dialog, debug/no-op callback).
     */
    val addAttemptFinishedTick: Int = 0,
): ViewState