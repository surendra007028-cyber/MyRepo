package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val rollNo: String,
    val name: String,
    val course: String,
    val batch: String,
    val faceImageURL: String = "",
    val faceEmbedding: String = "", // Comma-separated 128-d vector
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val rollNo: String,
    val name: String,
    val date: String, // YYYY-MM-DD
    val time: String, // HH:MM:SS
    val status: String, // "Present" or "Absent"
    val imageURL: String = "",
    val classroomImageURL: String = "",
    val markedBy: String = ""
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val role: String, // "faculty" or "admin"
    val department: String
)
