package com.afrouzi.mycard.data.db

import android.content.Context
import androidx.room.Room
import com.afrouzi.mycard.security.SecurityStore
import kotlinx.coroutines.runBlocking
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import java.io.File
import java.io.FileInputStream

object DatabaseFactory {
    const val LEGACY_PLAIN_NAME = "mycard.db"
    const val ENCRYPTED_NAME = "mycard_secure.db"

    fun create(context: Context, security: SecurityStore): AppDatabase {
        System.loadLibrary("sqlcipher")
        val passphrase = security.getOrCreateDbPassphrase()
        migrateLegacyPlaintextIfNeeded(context, passphrase)
        val factory = SupportOpenHelperFactory(passphrase.copyOf())
        return Room.databaseBuilder(context, AppDatabase::class.java, ENCRYPTED_NAME)
            .openHelperFactory(factory)
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
    }

    private fun migrateLegacyPlaintextIfNeeded(context: Context, passphrase: ByteArray) {
        val legacy = context.getDatabasePath(LEGACY_PLAIN_NAME)
        val secure = context.getDatabasePath(ENCRYPTED_NAME)
        if (!legacy.exists() || secure.exists()) return
        if (!looksLikePlainSqlite(legacy)) {
            legacy.delete()
            File("${legacy.path}-wal").delete()
            File("${legacy.path}-shm").delete()
            return
        }

        val plainDb = Room.databaseBuilder(context, AppDatabase::class.java, LEGACY_PLAIN_NAME)
            .addMigrations(MIGRATION_1_2)
            .fallbackToDestructiveMigration()
            .build()
        try {
            val cards = runBlocking { plainDb.cardDao().getAll() }
            plainDb.close()
            val factory = SupportOpenHelperFactory(passphrase.copyOf())
            val encDb = Room.databaseBuilder(context, AppDatabase::class.java, ENCRYPTED_NAME)
                .openHelperFactory(factory)
                .addMigrations(MIGRATION_1_2)
                .fallbackToDestructiveMigration()
                .build()
            try {
                if (cards.isNotEmpty()) {
                    runBlocking { encDb.cardDao().upsertAll(cards) }
                }
            } finally {
                encDb.close()
            }
        } catch (_: Exception) {
            // If migrate fails, keep legacy file for next attempt; secure file may be partial.
            secure.delete()
            File("${secure.path}-wal").delete()
            File("${secure.path}-shm").delete()
            return
        }

        legacy.delete()
        File("${legacy.path}-wal").delete()
        File("${legacy.path}-shm").delete()
        File("${legacy.path}-journal").delete()
    }

    private fun looksLikePlainSqlite(file: File): Boolean {
        if (!file.exists() || file.length() < 16) return false
        return FileInputStream(file).use { input ->
            val header = ByteArray(16)
            val read = input.read(header)
            read == 16 && header.decodeToString() == "SQLite format 3\u0000"
        }
    }
}
