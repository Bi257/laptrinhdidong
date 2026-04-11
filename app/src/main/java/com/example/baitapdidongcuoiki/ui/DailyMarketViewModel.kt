package com.example.baitapdidongcuoiki.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.baitapdidongcuoiki.api.BinanceApi
import com.example.baitapdidongcuoiki.data.repository.ExchangeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

data class DailyMarketUiState(
    val showDialog: Boolean = false,
    val dialogTitle: String = "Cập nhật từ nguồn dữ liệu",
    val message: String = "",
    val isLoading: Boolean = false,
    val isFailure: Boolean = false
)

@HiltViewModel
class DailyMarketViewModel @Inject constructor(
    private val exchangeRepository: ExchangeRepository,
    private val binanceApi: BinanceApi
) : ViewModel() {

    private val _ui = MutableStateFlow(DailyMarketUiState())
    val ui: StateFlow<DailyMarketUiState> = _ui.asStateFlow()

    private val nf = NumberFormat.getNumberInstance(Locale("vi", "VN"))

    private var initialRequested = false

    fun loadAndShowOnce() {
        if (initialRequested) return
        initialRequested = true
        refreshMarketData()
    }

    fun refreshMarketData() {
        viewModelScope.launch {
            _ui.update {
                it.copy(
                    isLoading = true,
                    showDialog = true,
                    dialogTitle = "Đang tải…",
                    message = "",
                    isFailure = false
                )
            }
            try {
                val blocks = mutableListOf<String>()
                var usdOk = false
                var goldOk = false

                val usdVnd = runCatching { exchangeRepository.getUsdToVndRate() }.getOrNull()
                if (usdVnd != null) {
                    usdOk = true
                    blocks.add(
                        "Hôm nay 1 USD bằng ${nf.format(usdVnd)} đồng.\n" +
                            "(Nguồn: Frankfurter — tham khảo.)"
                    )
                } else {
                    blocks.add(
                        "Không lấy được tỷ giá USD/VND. Kiểm tra Wi‑Fi hoặc dữ liệu di động, rồi bấm «Thử lại»."
                    )
                }

                if (usdVnd != null) {
                    runCatching {
                        val paxgUsd = binanceApi.getTickerPrice("PAXGUSDT").price?.toDoubleOrNull()
                        if (paxgUsd != null) {
                            val ozGrams = 31.1034768
                            val luongGrams = 37.5
                            val vndPerLuong = paxgUsd * usdVnd * (luongGrams / ozGrams)
                            goldOk = true
                            blocks.add(
                                "Giá vàng SJC niêm yết trong nước: app không có API chính thức từ SJC — " +
                                    "vui lòng xem sjc.com.vn hoặc ngân hàng.\n\n" +
                                    "Tham khảo quốc tế (PAXG): khoảng ${nf.format(vndPerLuong)} VND/lượng " +
                                    "(37,5 g; không phải bảng SJC)."
                            )
                        } else {
                            blocks.add("Không đọc được giá PAXG từ máy chủ.")
                        }
                    }.onFailure { e ->
                        blocks.add(
                            "Không lấy được giá vàng tham chiếu: ${e.message ?: "Lỗi không xác định"}"
                        )
                    }
                }

                val partialOrFullFail = !usdOk || !goldOk
                val title = when {
                    !usdOk -> "Đã xảy ra sự cố"
                    !goldOk -> "Một phần dữ liệu không tải được"
                    else -> "Cập nhật từ nguồn dữ liệu"
                }

                val intro = if (!usdOk) {
                    "Không kết nối được nguồn dữ liệu (tương tự «Something went wrong»).\n\n"
                } else ""

                _ui.update {
                    it.copy(
                        dialogTitle = title,
                        message = intro + blocks.joinToString("\n\n"),
                        isLoading = false,
                        showDialog = true,
                        isFailure = partialOrFullFail
                    )
                }
            } catch (e: Exception) {
                _ui.update {
                    it.copy(
                        dialogTitle = "Đã xảy ra sự cố",
                        message = "Không tải được dữ liệu thị trường.\n\n${e.message ?: "Lỗi không xác định"}\n\n" +
                            "Kiểm tra mạng và bấm «Thử lại».",
                        isLoading = false,
                        showDialog = true,
                        isFailure = true
                    )
                }
            }
        }
    }

    fun dismissDialog() {
        _ui.update { it.copy(showDialog = false) }
    }
}
