package com.example.taskwithcoordinatesapp.view.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taskwithcoordinatesapp.Utils.TimeUtils
import com.example.taskwithcoordinatesapp.model.TaskItem

@Composable
fun TaskCard(
    task: TaskItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),

    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = task.title,
                fontSize = 24.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = task.description,
            )
            Text(TimeUtils.formatDateTime(task.dateTimeMillis))

            Row(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Text("Latitude: ${task.latitude}")
                    Text("Longitude: ${task.longitude}")
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit task")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete task")
                }
            }
        }
    }
}