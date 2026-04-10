package com.example.baitapdidongcuoiki.ui.screen.tax

import androidx.lifecycle.ViewModel
import com.example.baitapdidongcuoiki.domain.usecase.CalculateTaxUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class TaxState(
    val grossIncome: Double = 0.0,
    val dependents: Int = 0,
    val tax: Double = 0.0,
    val taxableIncome: Double = 0.0,
    val dependantDeduction: Double = 0.0,
    val personalDeduction: Double = 11_000_000.0 // 🔥 thêm
)

@HiltViewModel
class TaxViewModel @Inject constructor(
    private val calculateTaxUseCase: CalculateTaxUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TaxState())
    val state: StateFlow<TaxState> = _state.asStateFlow()

    fun onGrossIncomeChange(input: String) {
        val value = input.toDoubleOrNull() ?: 0.0
        _state.update { it.copy(grossIncome = value) }
    }

    fun onDependentsChange(input: String) {
        val value = input.toIntOrNull() ?: 0
        _state.update { it.copy(dependents = value) }
    }

    fun calculateTax() {
        val result = calculateTaxUseCase(
            grossIncome = _state.value.grossIncome,
            dependents = _state.value.dependents
        )

        _state.update {
            it.copy(
                tax = result.taxAmount,
                taxableIncome = result.taxableIncome,
                dependantDeduction = result.dependantDeduction,
                personalDeduction = result.personalDeduction // 🔥 thêm
            )
        }
    }
}