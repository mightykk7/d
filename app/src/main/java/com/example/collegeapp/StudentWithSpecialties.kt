package com.example.collegeapp

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.collegeapp.Student
import com.example.collegeapp.Specialty
import com.example.collegeapp.StudentSpecialtyCrossRef

data class StudentWithSpecialties(
    @Embedded val student: Student,
    @Relation(
        entity = Specialty::class,
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            StudentSpecialtyCrossRef::class,
            parentColumn = "studentId",
            entityColumn = "specialtyId"
        )
    )
    val specialties: List<Specialty>
)
