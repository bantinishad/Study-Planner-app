package com.banti.studyplanner.data



import androidx.room.*

@Dao
interface TaskDao {

    @Insert
    suspend fun insertTask(task: TaskEntity)

    @Query("SELECT * FROM task_table")
    suspend fun getAllTasks(): List<TaskEntity>

    @Update
    suspend fun updateTask(task: TaskEntity)
    @Query("SELECT COUNT(*) FROM task_table")
    suspend fun totalTasks(): Int

    @Query("SELECT COUNT(*) FROM task_table WHERE completed = 1")
    suspend fun completedTasks(): Int

    @Delete
    suspend fun deleteTask(task: TaskEntity)

}
