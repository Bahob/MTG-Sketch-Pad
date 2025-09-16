package com.alpha.mtgsketchpad.database

import androidx.room.*
import com.alpha.mtgsketchpad.model.Cards

@Dao
interface CardDao {

    @Query("SELECT * FROM cards")
    suspend fun getAllCards(): List<Cards>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: Cards)

    @Update
    suspend fun updateCard(card: Cards)

    @Delete
    suspend fun deleteCard(card: Cards)
}
