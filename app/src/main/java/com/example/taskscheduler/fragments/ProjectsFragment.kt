package com.example.taskscheduler.fragments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskscheduler.adapters.ProjectAdapter
import com.example.taskscheduler.database.DatabaseHelper
import com.example.taskscheduler.database.Project
import com.example.taskscheduler.databinding.FragmentProjectsBinding
import java.util.*

class ProjectsFragment : Fragment() {
    private var _binding: FragmentProjectsBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProjectsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())
        adapter = ProjectAdapter(
            projects = emptyList(),
            onDelete = { project ->
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("🗑Төсөл устгах")
                    .setMessage("\"${project.title}\" устгах уу?")
                    .setPositiveButton("Устгах") { _, _ ->
                        dbHelper.deleteProject(project.id)
                        loadProjects()
                        android.widget.Toast.makeText(context, "Устгагдлаа", android.widget.Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Болих", null)
                    .show()
            }
        )
        binding.rvProjects.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@ProjectsFragment.adapter
        }

        binding.fabAddProject.setOnClickListener { showAddProjectDialog() }
        loadProjects()
    }

    private fun loadProjects() {
        adapter.updateProjects(dbHelper.getAllProjects())
    }

    private fun showAddProjectDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 40, 60, 20)
        }

        val etTitle = EditText(requireContext()).apply {
            hint = "Төслийн нэр"
        }
        val etDesc = EditText(requireContext()).apply {
            hint = "Тайлбар"
        }
        val etDeadline = EditText(requireContext()).apply {
            hint = "Дуусах огноо сонгох"
            isFocusable = false
            setOnClickListener {
                val cal = Calendar.getInstance()
                DatePickerDialog(requireContext(), { _, y, m, d ->
                    this.setText(String.format(Locale.getDefault(), "%d-%02d-%02d", y, m + 1, d))
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }

        layout.addView(etTitle)
        layout.addView(etDesc)
        layout.addView(etDeadline)

        AlertDialog.Builder(requireContext())
            .setTitle("Шинэ Төсөл")
            .setView(layout)
            .setPositiveButton("Үүсгэх") { _, _ ->
                val title = etTitle.text.toString()
                val desc = etDesc.text.toString()
                val deadline = etDeadline.text.toString()
                if (title.isNotEmpty()) {
                    dbHelper.insertProject(Project(title = title, description = desc, deadline = deadline))
                    loadProjects()
                }
            }
            .setNegativeButton("Болих", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadProjects()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}