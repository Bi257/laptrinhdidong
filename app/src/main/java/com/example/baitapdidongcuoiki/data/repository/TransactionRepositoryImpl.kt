package com.example.baitapdidongcuoiki.data.repository

import com.example.baitapdidongcuoiki.data.local.TransactionDao
import com.example.baitapdidongcuoiki.data.mapper.toDomain
import com.example.baitapdidongcuoiki.data.mapper.toEntity
import com.example.baitapdidongcuoiki.domain.model.Transaction
import com.example.baitapdidongcuoiki.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val dao: TransactionDao
) : TransactionRepository {

    // 👉 Insert từ UI hoặc SMS đều dùng chung
    override suspend fun addTransaction(transaction: Transaction) {
        dao.insert(transaction.toEntity())
    }

    // 👉 Flow realtime từ Room → UI auto update
    override fun getTransactions(): Flow<List<Transaction>> {
        return dao.getAll()
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }

    // 👉 (OPTIONAL) hỗ trợ insert từ SMS parser
    suspend fun insertFromSms(
        title: String,
        amount: Double,
        type: String
    ) {
        dao.insert(
            Transaction(
                title = title,
                amount = amount,
                type = type,
                date = System.currentTimeMillis()
            ).toEntity()
        )
    }
}