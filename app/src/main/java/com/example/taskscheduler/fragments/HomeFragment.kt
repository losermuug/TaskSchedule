package com.example.taskscheduler.fragments

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskscheduler.adapters.ProjectAdapter
import com.example.taskscheduler.adapters.TaskAdapter
import com.example.taskscheduler.database.DatabaseHelper
import com.example.taskscheduler.database.Project
import com.example.taskscheduler.database.Task
import com.example.taskscheduler.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var taskAdapter: TaskAdapter
    private lateinit var projectAdapter: ProjectAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DatabaseHelper(requireContext())

        setupDateHeader()
        setupProjectsRecycler()
        setupTasksRecycler()
        loadData()

        binding.btnCreateTask.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(com.example.taskscheduler.R.id.fragmentContainer, CreateTaskFragment())
                .addToBackStack(null)
                .commit()
        }

        binding.btnCreateProject.setOnClickListener {
            showCreateProjectDialog()
        }

        binding.tvSeeMoreProjects.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(com.example.taskscheduler.R.id.fragmentContainer, ProjectsFragment())
                .addToBackStack(null)
                .commit()
        }
    }

    private fun setupDateHeader() {
        val sdf = SimpleDateFormat("EEE, MMM dd yyyy", Locale.ENGLISH)
        binding.tvDate.text = sdf.format(Date())
        binding.tvGreeting.text = "Hello, "
        binding.tvUserName.text = "Task Manager!"
        binding.tvSubGreeting.text = "Have a nice day!"
    }

    private fun setupProjectsRecycler() {
        projectAdapter = ProjectAdapter(
            projects = emptyList(),
            onDelete = { project -> showDeleteProjectDialog(project) }
        )
        binding.rvProjects.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = projectAdapter
        }
    }

    private fun setupTasksRecycler() {
        taskAdapter = TaskAdapter(
            emptyList(),
            onTaskChecked = { task, checked ->
                dbHelper.updateTaskCompleted(task.id, checked)
                loadData()
            },
            onTaskDeleted = { task -> showDeleteTaskDialog(task) }
        )
        binding.rvOngoingTasks.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = taskAdapter
        }
    }

    private fun loadData() {
        taskAdapter.updateTasks(dbHelper.getAllTasks())
        projectAdapter.updateProjects(dbHelper.getAllProjects())
    }

    private fun showDeleteTaskDialog(task: Task) {
        AlertDialog.Builder(requireContext())
            .setTitle("Даалгавар устгах")
            .setMessage("\"${task.title}\"\nустгах уу? Энэ үйлдлийг буцааж болохгүй.")
            .setPositiveButton("Устгах") { _, _ ->
                dbHelper.deleteTask(task.id)
                loadData()
                Toast.makeText(context, "Устгагдлаа", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Болих", null)
            .show()
    }

    private fun showDeleteProjectDialog(project: Project) {
        AlertDialog.Builder(requireContext())
            .setTitle("Төсөл устгах")
            .setMessage("\"${project.title}\"\nтөслийг устгах уу?")
            .setPositiveButton("Устгах") { _, _ ->
                dbHelper.deleteProject(project.id)
                loadData()
                Toast.makeText(context, "Төсөл устгагдлаа", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Болих", null)
            .show()
    }

    private fun showCreateProjectDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 40, 60, 20)
        }
        val etTitle = EditText(requireContext()).apply { hint = "Төслийн нэр" }
        val etDesc = EditText(requireContext()).apply { hint = "Тайлбар" }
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
            .setTitle("Шинэ Төсөл үүсгэх")
            .setView(layout)
            .setPositiveButton("Үүсгэх") { _, _ ->
                val title = etTitle.text.toString().trim()
                if (title.isNotEmpty()) {
                    dbHelper.insertProject(
                        Project(title = title, description = etDesc.text.toString(),
                            deadline = etDeadline.text.toString())
                    )
                    loadData()
                    Toast.makeText(context, "Төсөл үүслээ!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Нэр оруулна уу", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Болих", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}