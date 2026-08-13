package com.afrouzi.mycard.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.afrouzi.mycard.data.model.BankCard
import com.afrouzi.mycard.data.model.CardOwnerType

class Converters {
    @TypeConverter
    fun toOwnerType(value: String): CardOwnerType = CardOwnerType.valueOf(value)

    @TypeConverter
    fun fromOwnerType(value: CardOwnerType): String = value.name
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE cards ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
        db.execSQL(
            """
            UPDATE cards SET sortOrder = (
                SELECT COUNT(*) FROM cards AS c2
                WHERE c2.ownerType = cards.ownerType
                  AND (
                    c2.updatedAt > cards.updatedAt
                    OR (c2.updatedAt = cards.updatedAt AND c2.id > cards.id)
                  )
            )
            """.trimIndent(),
        )
    }
}

@Database(entities = [BankCard::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao
}
