package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChessGameEntity
import com.example.data.model.SolvedPuzzleEntity
import com.example.data.model.UserProfile

@Database(
    entities = [UserProfile::class, ChessGameEntity::class, SolvedPuzzleEntity::class],
    version = 2,
    exportSchema = false
)
abstract class ChessDatabase : RoomDatabase() {
    abstract val chessDao: ChessDao

    companion object {
        @Volatile
        private var INSTANCE: ChessDatabase? = null

        fun getInstance(context: Context): ChessDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChessDatabase::class.java,
                    "chess_arena.db"
                ).fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
