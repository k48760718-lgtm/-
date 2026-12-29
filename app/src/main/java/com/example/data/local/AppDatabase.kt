package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val dayOfWeek: String,
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val gradeNumber: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectTitle: String,
    val gradeNumber: Int,
    val score: Int,
    val totalQuestions: Int,
    val isAiGenerated: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val gradeNumber: Int,
    val subjectTitle: String,
    val lessonNumber: Int,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long = 0,
    val role: String, // "user" or "model"
    val text: String,
    val gradeNumber: Int,
    val subjectTitle: String,
    val lessonNumber: Int,
    val timestamp: Long = System.currentTimeMillis(),
)

@Dao
interface StudyDao {
    @Query("SELECT * FROM study_tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun getAllTasks(): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: StudyTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<StudyTaskEntity>)

    @Query("UPDATE study_tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun updateTaskCompletion(id: Long, completed: Boolean)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM study_tasks WHERE isCompleted = 0 AND gradeNumber = :grade")
    suspend fun clearPendingTasksForGrade(grade: Int)

    @Query("SELECT * FROM quiz_records ORDER BY timestamp DESC")
    fun getQuizRecords(): Flow<List<QuizRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizRecord(record: QuizRecordEntity)

    // Multi-session ChatGPT-style conversation queries
    @Query("SELECT * FROM chat_sessions ORDER BY updatedAt DESC")
    fun getAllSessions(): Flow<List<ChatSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ChatSessionEntity): Long

    @Query("UPDATE chat_sessions SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateSessionTitleAndTime(id: Long, title: String, updatedAt: Long)

    @Query("UPDATE chat_sessions SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touchSession(id: Long, updatedAt: Long)

    @Query("DELETE FROM chat_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)

    @Query("SELECT * FROM chat_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC, id ASC")
    fun getMessagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE sessionId = :sessionId")
    suspend fun deleteMessagesForSession(sessionId: Long)
}

@Database(
    entities = [
        StudyTaskEntity::class,
        QuizRecordEntity::class,
        ChatSessionEntity::class,
        ChatMessageEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "darsyar_local.db",
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

class StudyRepository(private val dao: StudyDao) {
    val allTasks: Flow<List<StudyTaskEntity>> = dao.getAllTasks()
    val quizRecords: Flow<List<QuizRecordEntity>> = dao.getQuizRecords()
    val allSessions: Flow<List<ChatSessionEntity>> = dao.getAllSessions()

    suspend fun addTask(
        title: String,
        subject: String,
        dayOfWeek: String,
        durationMinutes: Int,
        gradeNumber: Int,
    ) {
        dao.insertTask(
            StudyTaskEntity(
                title = title.trim(),
                subject = subject.trim(),
                dayOfWeek = dayOfWeek,
                durationMinutes = durationMinutes.coerceIn(10, 300),
                gradeNumber = gradeNumber,
            )
        )
    }

    suspend fun addTasksBatch(tasks: List<StudyTaskEntity>, replacePendingForGrade: Int? = null) {
        if (replacePendingForGrade != null) {
            dao.clearPendingTasksForGrade(replacePendingForGrade)
        }
        dao.insertTasks(tasks)
    }

    suspend fun toggleTask(id: Long, completed: Boolean) = dao.updateTaskCompletion(id, completed)

    suspend fun deleteTask(id: Long) = dao.deleteTask(id)

    suspend fun saveQuizRecord(
        subjectTitle: String,
        gradeNumber: Int,
        score: Int,
        totalQuestions: Int,
        isAiGenerated: Boolean,
    ) {
        dao.insertQuizRecord(
            QuizRecordEntity(
                subjectTitle = subjectTitle,
                gradeNumber = gradeNumber,
                score = score,
                totalQuestions = totalQuestions,
                isAiGenerated = isAiGenerated,
            )
        )
    }

    suspend fun createSession(
        title: String,
        gradeNumber: Int,
        subjectTitle: String,
        lessonNumber: Int,
    ): Long {
        return dao.insertSession(
            ChatSessionEntity(
                title = title,
                gradeNumber = gradeNumber,
                subjectTitle = subjectTitle,
                lessonNumber = lessonNumber,
            )
        )
    }

    suspend fun updateSessionTitle(sessionId: Long, title: String) {
        dao.updateSessionTitleAndTime(sessionId, title, System.currentTimeMillis())
    }

    suspend fun touchSession(sessionId: Long) {
        dao.touchSession(sessionId, System.currentTimeMillis())
    }

    suspend fun deleteSession(sessionId: Long) {
        dao.deleteMessagesForSession(sessionId)
        dao.deleteSession(sessionId)
    }

    fun messagesForSession(sessionId: Long): Flow<List<ChatMessageEntity>> =
        dao.getMessagesForSession(sessionId)

    suspend fun saveChatMessage(
        sessionId: Long,
        role: String,
        text: String,
        grade: Int,
        subject: String,
        lesson: Int,
    ) {
        dao.insertChatMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = role,
                text = text,
                gradeNumber = grade,
                subjectTitle = subject,
                lessonNumber = lesson,
            )
        )
        dao.touchSession(sessionId, System.currentTimeMillis())
    }

    suspend fun clearMessagesForSession(sessionId: Long) {
        dao.deleteMessagesForSession(sessionId)
    }
}
