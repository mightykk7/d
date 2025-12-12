package com.example.collegeapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegeapp.CollegeDatabase
import com.example.collegeapp.Student
import com.example.collegeapp.StudentAdapter
import com.example.collegeapp.databinding.FragmentMainBinding
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainFragment : Fragment() {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = binding.recyclerView
        val searchEdit = binding.editSearch

        val adapter = StudentAdapter(
            onEdit = { student ->
                Toast.makeText(context, "Редактирование", Toast.LENGTH_SHORT).show()
            },
            onDelete = { student ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val db = CollegeDatabase.getDatabase(requireContext())
                    db.studentDao().deleteStudent(student) // ← Исправлено: deleteStudent
                    Toast.makeText(context, "Удалено", Toast.LENGTH_SHORT).show()
                }
            }
        )

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        val db = CollegeDatabase.getDatabase(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            db.studentDao().getAllStudentsWithSpecialties().collect { list ->
                val students = list.map { it.student } // ← it — это StudentWithSpecialties, .student — это Student
                adapter.submitList(students)
            }
        }

        searchEdit.setOnKeyListener { _, keyCode, event ->
            if (event?.action == android.view.KeyEvent.ACTION_UP &&
                keyCode == android.view.KeyEvent.KEYCODE_ENTER) {
                val query = searchEdit.text.toString().trim()
                viewLifecycleOwner.lifecycleScope.launch {
                    db.studentDao().searchStudents(query).collect { list ->
                        val students = list.map { it.student }
                        adapter.submitList(students)
                    }
                }
                return@setOnKeyListener true
            }
            false
        }

        binding.buttonStudents.setOnClickListener {
            findNavController().navigate(R.id.studentListFragment)
        }
        binding.buttonTeachers.setOnClickListener {
            findNavController().navigate(R.id.teacherListFragment)
        }
        binding.buttonAddStudent.setOnClickListener {
            findNavController().navigate(R.id.addStudentFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

