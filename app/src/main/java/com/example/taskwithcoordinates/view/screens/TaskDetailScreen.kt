package com.example.taskwithcoordinatesapp.view.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.taskwithcoordinatesapp.utils.TimeUtils
import com.example.taskwithcoordinatesapp.viewmodel.TaskViewModel
import java.util.Calendar
import java.util.UUID

@Composable
fun TaskDetailScreen(
    taskId: String?,
    viewModel: TaskViewModel,
    onBack: (snackbarMessage: String?) -> Unit
) {
    val context = LocalContext.current

    val currentTask = remember(taskId) {
        taskId?.let { viewModel.tasks.find { task -> task.id == UUID.fromString(it) } }
    }

    var title by remember { mutableStateOf(currentTask?.title ?: "") }
    var description by remember { mutableStateOf(currentTask?.description ?: "") }
    var latitudeText by remember { mutableStateOf(currentTask?.latitude?.toString() ?: "") }
    var longitudeText by remember { mutableStateOf(currentTask?.longitude?.toString() ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val calendar = remember { Calendar.getInstance() }

    var selectedDateTimeMillis by remember {
        mutableLongStateOf(TimeUtils.isoStringToMillis(currentTask?.datetime))
    }

    LaunchedEffect(selectedDateTimeMillis) {
        calendar.timeInMillis = selectedDateTimeMillis
    }

    val timePickerDialog = TimePickerDialog(context, { _, hour, minute ->
        calendar.set(Calendar.HOUR_OF_DAY, hour)
        calendar.set(Calendar.MINUTE, minute)
        selectedDateTimeMillis = calendar.timeInMillis
    }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true)

    val datePickerDialog = DatePickerDialog(context, { _, year, month, day ->
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, day)
        timePickerDialog.show()
    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = if (currentTask == null) "Create task" else "Edit task", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp))
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = latitudeText, onValueChange = { latitudeText = it }, label = { Text("Latitude") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(32.dp))
            OutlinedTextField(value = longitudeText, onValueChange = { longitudeText = it }, label = { Text("Longitude") }, modifier = Modifier.weight(1f), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), shape = RoundedCornerShape(32.dp))
        }

        Button(onClick = { datePickerDialog.show() }, modifier = Modifier.fillMaxWidth()) {
            Text(TimeUtils.formatDateTime(TimeUtils.millisToIsoString(selectedDateTimeMillis)))
        }

        errorText?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
        Spacer(modifier = Modifier.weight(1f))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            TextButton(onClick = { onBack(null) }, modifier = Modifier.weight(1f)) { Text("Exit") }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    val lat = latitudeText.toDoubleOrNull()
                    val lon = longitudeText.toDoubleOrNull()
                    when {
                        title.isBlank() -> errorText = "Enter name"
                        description.isBlank() -> errorText = "Enter description"
                        lat == null || lat !in -90.0..90.0 -> errorText = "Incorrect latitude"
                        lon == null || lon !in -180.0..180.0 -> errorText = "Incorrect longitude"
                        else -> {
                            errorText = null

                            val isoDateTimeString = TimeUtils.millisToIsoString(selectedDateTimeMillis)

                            val msg = if (currentTask == null) {
                                viewModel.addTask(title, description, isoDateTimeString, lat, lon)
                                "Task created"
                            } else {
                                viewModel.updateTask(currentTask.id, title, description, isoDateTimeString, lat, lon)
                                "Task updated"
                            }
                            onBack(msg)
                        }
                    }
                }
            ) { Text("Save") }
        }
    }
}