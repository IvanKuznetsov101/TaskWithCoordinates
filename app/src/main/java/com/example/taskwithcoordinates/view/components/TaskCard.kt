package com.example.taskwithcoordinatesapp.view.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskwithcoordinatesapp.model.TaskItem
import com.example.taskwithcoordinatesapp.utils.TimeUtils

@Composable
fun TaskCard(
    task: TaskItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = task.title,
                    fontSize = 24.sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Checkbox(checked = task.isCompleted, onCheckedChange = { onToggleComplete() })
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = task.description)
            Text(text = TimeUtils.formatDateTime(task.datetime), style = MaterialTheme.typography.bodySmall)
            Text(text = "Updated at: " + TimeUtils.formatDateTime(task.updatedAt), style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("Latitude: ${task.latitude}", fontSize = 12.sp)
                    Text("Longitude: ${task.longitude}", fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Delete") }
            }
        }
    }
}