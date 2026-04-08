package com.example.taskscheduler.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val DATABASE_NAME = "taskscheduler.db"
        const val DATABASE_VERSION = 2

        const val TABLE_TASKS = "tasks"
        const val COL_TASK_ID = "id"
        const val COL_TITLE = "title"
        const val COL_DESCRIPTION = "description"
        const val COL_DATE = "date"
        const val COL_START_TIME = "start_time"
        const val COL_END_TIME = "end_time"
        const val COL_CATEGORY = "category"
        const val COL_PRIORITY = "priority"
        const val COL_COMPLETED = "is_completed"
        const val COL_REMIND = "remind_me"
        const val COL_PROJECT_ID = "project_id"

        const val TABLE_PROJECTS = "projects"
        const val COL_PROJECT_ID_PK = "id"
        const val COL_PROJECT_TITLE = "title"
        const val COL_PROJECT_DESC = "description"
        const val COL_PROJECT_DEADLINE = "deadline"
        const val COL_PROJECT_COLOR = "color"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createProjectsTable = """
            CREATE TABLE $TABLE_PROJECTS (
                $COL_PROJECT_ID_PK INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PROJECT_TITLE TEXT NOT NULL,
                $COL_PROJECT_DESC TEXT,
                $COL_PROJECT_DEADLINE TEXT,
                $COL_PROJECT_COLOR TEXT DEFAULT '#E8536A'
            )
        """.trimIndent()

        // Tasks хүснэгт — project_id нь FOREIGN KEY болно
        val createTasksTable = """
            CREATE TABLE $TABLE_TASKS  (
                $COL_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT,
                $COL_DATE TEXT,
                $COL_START_TIME TEXT,
                $COL_END_TIME TEXT,
                $COL_CATEGORY TEXT DEFAULT 'Work',
                $COL_PRIORITY INTEGER DEFAULT 1,
                $COL_COMPLETED INTEGER DEFAULT 0,
                $COL_REMIND INTEGER DEFAULT 0,
                $COL_PROJECT_ID INTEGER DEFAULT -1,
                FOREIGN KEY($COL_P ROJECT_ID) REFERENCES $TABLE_PROJECTS($COL_PROJECT_ID_PK) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL("PRAGMA foreign_keys = ON")
        db.execSQL(createProjectsTable)
        db.execSQL(createTasksTable)

    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASKS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PROJECTS")
        onCreate(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)

        db.execSQL("PRAGMA foreign_keys = ON")
    }

    // ========== TASK CRUD ==========

    fun insertTask(task: Task): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_TITLE, task.title)
            put(COL_DESCRIPTION, task.description)
            put(COL_DATE, task.date)
            put(COL_START_TIME, task.startTime)
            put(COL_END_TIME, task.endTime)
            put(COL_CATEGORY, task.category)
            put(COL_PRIORITY, task.priority)
            put(COL_COMPLETED, if (task.isCompleted) 1 else 0)
            put(COL_REMIND, if (task.remindMe) 1 else 0)
            put(COL_PROJECT_ID, task.projectId)
        }
        return db.insert(TABLE_TASKS, null, cv)
    }

    fun getAllTasks(): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TASKS ORDER BY $COL_DATE ASC", null)
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor))
        }
        cursor.close()
        return tasks
    }

    // Project-д хамаарах tasks — HomeFragment болон ProjectsFragment дуудна
    fun getTasksByProject(projectId: Int): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TASKS WHERE $COL_PROJECT_ID = ? ORDER BY $COL_DATE ASC",
            arrayOf(projectId.toString())
        )
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor))
        }
        cursor.close()
        return tasks
    }

    // Project-д хамааргүй tasks (project_id = -1)
    fun getIndependentTasks(): List<Task> {
        val tasks = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TASKS WHERE $COL_PROJECT_ID = -1 ORDER BY $COL_DATE ASC",
            null
        )
        while (cursor.moveToNext()) {
            tasks.add(cursorToTask(cursor))
        }
        cursor.close()
        return tasks
    }

    fun updateTaskCompleted(taskId: Int, completed: Boolean) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_COMPLETED, if (completed) 1 else 0)
        }
        db.update(TABLE_TASKS, cv, "$COL_TASK_ID = ?", arrayOf(taskId.toString()))
    }

    fun deleteTask(taskId: Int) {
        writableDatabase.delete(TABLE_TASKS, "$COL_TASK_ID = ?", arrayOf(taskId.toString()))
    }

    private fun cursorToTask(cursor: android.database.Cursor): Task {
        return Task(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_TASK_ID)),
            title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)) ?: "",
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)) ?: "",
            date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE)) ?: "",
            startTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_START_TIME)) ?: "",
            endTime = cursor.getString(cursor.getColumnIndexOrThrow(COL_END_TIME)) ?: "",
            category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)) ?: "Work",
            priority = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
            isCompleted = cursor.getInt(cursor.getColumnIndexOrThrow(COL_COMPLETED)) == 1,
            remindMe = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REMIND)) == 1,
            projectId = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROJECT_ID))
        )
    }

    // ========== PROJECT CRUD ==========

    fun insertProject(project: Project): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_PROJECT_TITLE, project.title)
            put(COL_PROJECT_DESC, project.description)
            put(COL_PROJECT_DEADLINE, project.deadline)
            put(COL_PROJECT_COLOR, project.color)
        }
        return db.insert(TABLE_PROJECTS, null, cv)
    }

    fun getAllProjects(): List<Project> {
        val projects = mutableListOf<Project>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PROJECTS", null)
        while (cursor.moveToNext()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PROJECT_ID_PK))

            // Тухайн project-д хэдэн task байгааг тоолно
            val totalCursor = db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_TASKS WHERE $COL_PROJECT_ID = ?",
                arrayOf(id.toString())
            )
            totalCursor.moveToFirst()
            val total = totalCursor.getInt(0)
            totalCursor.close()

            // Тухайн project-д хэдэн task дууссанг тоолно
            val completedCursor = db.rawQuery(
                "SELECT COUNT(*) FROM $TABLE_TASKS WHERE $COL_PROJECT_ID = ? AND $COL_COMPLETED = 1",
                arrayOf(id.toString())
            )
            completedCursor.moveToFirst()
            val completed = completedCursor.getInt(0)
            completedCursor.close()

            projects.add(Project(
                id = id,
                title = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROJECT_TITLE)) ?: "",
                description = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROJECT_DESC)) ?: "",
                deadline = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROJECT_DEADLINE)) ?: "",
                totalTasks = total,
                completedTasks = completed,
                color = cursor.getString(cursor.getColumnIndexOrThrow(COL_PROJECT_COLOR)) ?: "#E8536A"
            ))
        }
        cursor.close()
        return projects
    }

    fun deleteProject(projectId: Int) {
        // FOREIGN KEY ON DELETE CASCADE тул project устгахад
        // түүнд хамаарах бүх task автоматаар устана
        writableDatabase.delete(TABLE_PROJECTS, "$COL_PROJECT_ID_PK = ?", arrayOf(projectId.toString()))
    }
}