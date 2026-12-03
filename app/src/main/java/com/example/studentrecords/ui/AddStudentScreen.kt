package com.example.studentrecords.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.studentrecords.StudentViewModel
import com.example.studentrecords.data.Student
import com.example.studentrecords.util.validateStudent

// ui/AddStudentScreen.kt (Member 2)
@Composable
fun AddStudentScreen(viewModel: StudentViewModel, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }

    var error by remember { mutableStateOf<String?>(null) }


    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add Student", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Full name") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = course, onValueChange = { course = it },
            label = { Text("Course (e.g. BSIT)") }, modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = yearText, onValueChange = { yearText = it },
            label = { Text("Year level (1-5)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val message = validateStudent(name, course, yearText)
                if (message != null) {
                    error = message
                } else {
                    viewModel.addStudent(
                        Student(
                            name = name.trim(),
                            course = course.trim(),
                            yearLevel = yearText.trim().toInt()
                        )
                    )
                    onDone()
                }
            }) { Text("Save") }
            OutlinedButton(onClick = onDone) { Text("Cancel") }
        }
    }
}