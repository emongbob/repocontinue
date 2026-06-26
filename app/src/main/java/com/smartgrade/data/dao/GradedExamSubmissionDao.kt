package com.smartgrade.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.smartgrade.data.entity.GradedExamSubmissionEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object (DAO) for GradedExamSubmission entity operations.
 * Provides CRUD operations and queries for exam submission data.
 */
@Dao
interface GradedExamSubmissionDao {
    
    /**
     * Insert a single exam submission into the database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: GradedExamSubmissionEntity): Long
    
    /**
     * Retrieve a submission by its ID.
     */
    @Query("SELECT * FROM graded_exam_submissions WHERE id = :submissionId")
    suspend fun getSubmissionById(submissionId: Long): GradedExamSubmissionEntity?
    
    /**
     * Retrieve a submission for a specific student and exam.
     */
    @Query("""
        SELECT * FROM graded_exam_submissions 
        WHERE studentId = :studentId AND examId = :examId
    """)
    suspend fun getSubmissionByStudentAndExam(
        studentId: Long,
        examId: Long
    ): GradedExamSubmissionEntity?
    
    /**
     * Retrieve all submissions for a specific exam, ordered by total score descending.
     */
    @Query("""
        SELECT * FROM graded_exam_submissions 
        WHERE examId = :examId 
        ORDER BY totalScoreAchieved DESC
    """)
    fun getSubmissionsByExam(examId: Long): Flow<List<GradedExamSubmissionEntity>>
    
    /**
     * Retrieve all submissions for a specific student, ordered by date scanned descending.
     */
    @Query("""
        SELECT * FROM graded_exam_submissions 
        WHERE studentId = :studentId 
        ORDER BY dateScanned DESC
    """)
    fun getSubmissionsByStudent(studentId: Long): Flow<List<GradedExamSubmissionEntity>>
    
    /**
     * Update an existing submission (e.g., update the total score).
     */
    @Update
    suspend fun updateSubmission(submission: GradedExamSubmissionEntity)
    
    /**
     * Delete a submission by ID. This will cascade delete related section scores.
     */
    @Query("DELETE FROM graded_exam_submissions WHERE id = :submissionId")
    suspend fun deleteSubmission(submissionId: Long)
    
    /**
     * Delete all submissions for a specific exam.
     */
    @Query("DELETE FROM graded_exam_submissions WHERE examId = :examId")
    suspend fun deleteSubmissionsByExam(examId: Long)
    
    /**
     * Delete all submissions for a specific student.
     */
    @Query("DELETE FROM graded_exam_submissions WHERE studentId = :studentId")
    suspend fun deleteSubmissionsByStudent(studentId: Long)
    
    /**
     * Get the average score for an exam.
     */
    @Query("""
        SELECT AVG(totalScoreAchieved) FROM graded_exam_submissions 
        WHERE examId = :examId
    """)
    fun getAverageScoreByExam(examId: Long): Flow<Float?>
    
    /**
     * Get the highest score for an exam.
     */
    @Query("""
        SELECT MAX(totalScoreAchieved) FROM graded_exam_submissions 
        WHERE examId = :examId
    """)
    fun getHighestScoreByExam(examId: Long): Flow<Float?>
    
    /**
     * Get the lowest score for an exam.
     */
    @Query("""
        SELECT MIN(totalScoreAchieved) FROM graded_exam_submissions 
        WHERE examId = :examId
    """)
    fun getLowestScoreByExam(examId: Long): Flow<Float?>
}
