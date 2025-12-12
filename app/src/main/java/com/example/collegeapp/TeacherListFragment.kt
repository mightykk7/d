package com.example.collegeapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.collegeapp.databinding.FragmentTeacherListBinding
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class TeacherListFragment : Fragment() {

    private var _binding: FragmentTeacherListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = binding.recyclerView
        val adapter = TeacherAdapter(
            onEdit = { teacher ->
                Toast.makeText(context, "Редактирование — в разработке", Toast.LENGTH_SHORT).show()
            },
            onDelete = { teacher ->
                viewLifecycleOwner.lifecycleScope.launch {
                    val db = CollegeDatabase.getDatabase(requireContext())
                    db.teacherDao().deleteTeacher(teacher)
                    Toast.makeText(context, "Преподаватель удалён", Toast.LENGTH_SHORT).show()
                }
            }
        )
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(context)

        viewLifecycleOwner.lifecycleScope.launch {
            CollegeDatabase.getDatabase(requireContext())
                .teacherDao()
                .getAllTeachersWithSpecialties()
                .collect { list ->
                    adapter.submitList(list.map { it.teacher })
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}