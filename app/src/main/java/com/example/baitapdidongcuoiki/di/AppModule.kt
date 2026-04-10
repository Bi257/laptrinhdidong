package com.example.baitapdidongcuoiki.di

import android.app.Application
import androidx.room.Room
import com.example.baitapdidongcuoiki.data.local.AppDatabase
import com.example.baitapdidongcuoiki.data.repository.TransactionRepositoryImpl
import com.example.baitapdidongcuoiki.domain.repository.TransactionRepository
import com.example.baitapdidongcuoiki.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // ===== 🗄 ROOM DATABASE =====
    @Provides
    @Singleton
    fun provideAppDatabase(app: Application): AppDatabase {
        return Room.databaseBuilder(
            app,
            AppDatabase::class.java,
            "finance_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // ===== 📦 DAO =====
    @Provides
    @Singleton
    fun provideTransactionDao(db: AppDatabase) = db.transactionDao()

    // ===== 🧠 REPOSITORY =====
    @Provides
    @Singleton
    fun provideRepository(
        dao: com.example.baitapdidongcuoiki.data.local.TransactionDao
    ): TransactionRepository {
        return TransactionRepositoryImpl(dao)
    }

    // ===== 💰 USE CASES =====
    @Provides
    @Singleton
    fun provideUseCases(
        repository: TransactionRepository
    ): UseCases {
        return UseCases(
            getTransactionsUseCase = GetTransactionsUseCase(repository),
            addTransactionUseCase = AddTransactionUseCase(repository),
            calculateTaxUseCase = CalculateTaxUseCase()
        )
    }
}