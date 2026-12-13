package com.chiroot.android.feature.recap.yearly

import com.chiroot.android.data.model.YearlyRecap

/** Render state of the yearly recap surface. */
sealed interface YearlyRecapUiState {
    data object Loading : YearlyRecapUiState

    data class Ready(val recap: YearlyRecap) : YearlyRecapUiState

    data class Empty(
        val year: Int,
        val reason: String = "Riwayat dengar tahun ini belum cukup untuk membuat recap. " +
            "Putar beberapa lagu dulu, lalu buka lagi."
    ) : YearlyRecapUiState

    data class Failed(val message: String) : YearlyRecapUiState
}
