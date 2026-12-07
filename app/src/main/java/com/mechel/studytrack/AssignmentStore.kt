package com.mechel.studytrack

import android.util.AtomicFile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.time.LocalDate

internal class AssignmentStore(directory: File) {
    private val file = AtomicFile(File(directory, "assignments.json"))

    fun load(): List<Assignment> {
        val json = try {
            file.readFully().toString(Charsets.UTF_8)
        } catch (error: FileNotFoundException) {
            if (file.baseFile.exists()) throw error
            return emptyList()
        }
        val rows = JSONArray(json)
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            Assignment(
                id = row.getLong("id"),
                title = row.getString("title"),
                course = row.getString("course"),
                dueDate = LocalDate.ofEpochDay(row.getLong("dueDateEpochDay")),
                priority = row.getString("priority"),
                notes = row.getString("notes"),
                isCompleted = row.getBoolean("isCompleted")
            )
        }
    }

    fun save(assignments: List<Assignment>) {
        val rows = JSONArray()
        assignments.forEach { assignment ->
            rows.put(JSONObject().apply {
                put("id", assignment.id)
                put("title", assignment.title)
                put("course", assignment.course)
                put("dueDateEpochDay", assignment.dueDate.toEpochDay())
                put("priority", assignment.priority)
                put("notes", assignment.notes)
                put("isCompleted", assignment.isCompleted)
            })
        }
        val output = file.startWrite()
        try {
            output.write(rows.toString().toByteArray(Charsets.UTF_8))
            output.fd.sync()
            file.finishWrite(output)
        } catch (error: java.io.IOException) {
            file.failWrite(output)
            throw error
        }
    }
}
