package com.example.studentrecords.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

@Composable
fun EditStudentScreen(viewModel: StudentViewModel, studentId: Int, onDone: () -> Unit) {
    var student by remember(studentId) { mutableStateOf<Student?>(null) }
    var isLoading by remember(studentId) { mutableStateOf(true) }
    var name by remember(studentId) { mutableStateOf("") }
    var course by remember(studentId) { mutableStateOf("") }
    var yearText by remember(studentId) { mutableStateOf("") }
    var errorMessage by remember(studentId) { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember(studentId) { mutableStateOf(false) }

    // Load the record once, then prefill the fields.
    LaunchedEffect(studentId) {
        val record = viewModel.getStudent(studentId)
        if (record != null) {
            name = record.name
            course = record.course
            yearText = record.yearLevel.toString()
        }
        student = record
        isLoading = false
    }

    // The phone's Back button returns to the list instead of closing the app.
    BackHandler(onBack = onDone)

    EditStudentContent(
        isLoading = isLoading,
        isFound = student != null,
        name = name,
        course = course,
        yearText = yearText,
        errorMessage = errorMessage,
        onNameChange = { name = it; errorMessage = null },
        onCourseChange = { course = it; errorMessage = null },
        onYearChange = { yearText = it; errorMessage = null },
        onSave = save@{
            val current = student ?: return@save
            val error = validateStudent(name.trim(), course.trim(), yearText.trim())
            val year = yearText.trim().toIntOrNull()
            if (error != null || year == null) {
                errorMessage = error ?: "Year level must be a number from 1 to 5"
                return@save
            }
            viewModel.updateStudent(
                current.copy(name = name.trim(), course = course.trim(), yearLevel = year)
            )
            onDone()
        },
        onDeleteClick = { showDeleteDialog = true },
        onCancel = onDone
    )

    val current = student
    if (showDeleteDialog && current != null) {
        DeleteConfirmDialog(
            studentName = current.name,
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteStudent(current)
                onDone()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

// UI only (no ViewModel), so it can be shown in @Preview.
@Composable
private fun EditStudentContent(
    isLoading: Boolean,
    isFound: Boolean,
    name: String,
    course: String,
    yearText: String,
    errorMessage: String?,
    onNameChange: (String) -> Unit,
    onCourseChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteClick: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Edit student", style = MaterialTheme.typography.headlineSmall)

            when {
                isLoading -> CircularProgressIndicator()
                !isFound -> Text("Student not found.")
                else -> {
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = course,
                        onValueChange = onCourseChange,
                        label = { Text("Course") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = onYearChange,
                        label = { Text("Year level (1-5)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage != null) {
                        Text(errorMessage, color = MaterialTheme.colorScheme.error)
                    }

                    Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                        Text("Save")
                    }
                    OutlinedButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Delete")
                    }
                }
            }

            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditStudentPreview() {
    MaterialTheme {
        EditStudentContent(
            isLoading = false,
            isFound = true,
            name = "Juan Dela Cruz",
            course = "BSIT",
            yearText = "2",
            errorMessage = null,
            onNameChange = {},
            onCourseChange = {},
            onYearChange = {},
            onSave = {},
            onDeleteClick = {},
            onCancel = {}
        )
    }
}