package com.example.collegeapp

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.collegeapp.Teacher
import com.example.collegeapp.Specialty
import com.example.collegeapp.TeacherSpecialtyCrossRef

data class TeacherWithSpecialties(
    @Embedded val teacher: Teacher,
    @Relation(
        entity = Specialty::class,
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            TeacherSpecialtyCrossRef::class,
            parentColumn = "teacherId",
            entityColumn = "specialtyId"
        )
    )
    val specialties: List<Specialty>
)
