package com.example.baitapdidongcuoiki.data.mapper

import com.example.baitapdidongcuoiki.data.local.entity.TransactionEntity
import com.example.baitapdidongcuoiki.domain.model.Transaction

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = note, // Lưu ý: Đảm bảo trong Entity của bạn trường này tên là 'note'
        amount = amount,
        type = type,
        date = date
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        // QUAN TRỌNG:
        // Nếu id là null (giao dịch mới), ta gán là 0 và ĐỂ ROOM TỰ TẠO ID (AutoGenerate).
        // Nếu id đã có (giao dịch từ DB), ta phải giữ nguyên id đó.
        id = this.id ?: 0,
        note = title,
        amount = amount,
        type = type,
        date = date
    )
}