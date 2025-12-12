package com.example.collegeapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val groupName: String,
    val course: Int, // 1–4
    val birthDate: String, // "yyyy-MM-dd"
    val photoName: String // имя файла в drawable
)