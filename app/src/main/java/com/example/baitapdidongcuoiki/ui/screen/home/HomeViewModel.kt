package com.example.baitapdidongcuoiki.ui.screen.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.baitapdidongcuoiki.data.repository.RemoteRepository
import com.example.baitapdidongcuoiki.domain.model.Transaction
import com.example.baitapdidongcuoiki.domain.usecase.UseCases
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val transactions: List<Transaction> = emptyList(),
    val isLoading: Boolean = true,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val error: String? = null
    // Bạn có thể thêm sau này: val exchangeRates: Map<String, Double> = emptyMap()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val useCases: UseCases,
    private val remoteRepository: RemoteRepository   // ← RemoteRepository bạn đã có sẵn
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init {
        observeTransactions()
        syncWithBackend()           // 🔥 Kết nối API tỷ giá + backend ngay khi mở Home
    }

    private fun observeTransactions() {
        useCases.getTransactionsUseCase()
            .onEach { list ->
                val income = calculateIncome(list)
                val expense = calculateExpense(list)

                _state.update {
                    it.copy(
                        transactions = list,
                        totalIncome = income,
                        totalExpense = expense,
                        balance = income - expense,
                        isLoading = false
                    )
                }
            }
            .catch { e ->
                _state.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun calculateIncome(list: List<Transaction>): Double =
        list.filter { it.type.equals("income", ignoreCase = true) }.sumOf { it.amount }

    private fun calculateExpense(list: List<Transaction>): Double =
        list.filter { it.type.equals("expense", ignoreCase = true) }.sumOf { it.amount }

    // ==================== KẾT NỐI API TỶ GIÁ + BACKEND SYNC ====================
    private fun syncWithBackend() {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isLoading = true) }

                // Gọi sync backend (cập nhật giao dịch từ server + lấy tỷ giá vàng/ngoại tệ)
                remoteRepository.syncWithBackend()

                // Nếu bạn có hàm lấy tỷ giá riêng (ExchangeApi):
                // val rates = remoteRepository.fetchExchangeRates()
                // _state.update { it.copy(exchangeRates = rates) }   // sau này thêm field vào HomeState

                Log.d("HomeViewModel", "✅ Sync backend & tỷ giá thành công")
            } catch (e: Exception) {
                Log.e("HomeViewModel", "❌ Sync thất bại: ${e.message}")
                _state.update { it.copy(error = e.message) }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    // Hàm refresh thủ công (dùng cho Pull-to-Refresh hoặc nút reload)
    fun refresh() {
        syncWithBackend()
    }

    // ==================== ADD TRANSACTION (giữ nguyên) ====================
    fun addTransaction(title: String, amount: Double, type: String) {
        viewModelScope.launch {
            val newTransaction = Transaction(
                id = null,
                title = title,
                amount = amount,
                type = type.trim().lowercase(),
                date = System.currentTimeMillis()
            )

            // Optimistic update
            val currentList = _state.value.transactions
            val updatedList = (currentList + newTransaction)
                .sortedByDescending { it.date }

            val newIncome = calculateIncome(updatedList)
            val newExpense = calculateExpense(updatedList)

            _state.update {
                it.copy(
                    transactions = updatedList,
                    totalIncome = newIncome,
                    totalExpense = newExpense,
                    balance = newIncome - newExpense
                )
            }

            // Insert thật vào Room
            try {
                useCases.addTransactionUseCase(newTransaction)
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message) }
            }
        }
    }
}