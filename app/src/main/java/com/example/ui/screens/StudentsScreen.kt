package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AttendanceViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsScreen(
    viewModel: AttendanceViewModel,
    onRegisterStudentClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val students by viewModel.students.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    val filteredStudents = students.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.rollNo.contains(searchQuery, ignoreCase = true)
    }

    val primaryColor = Color(0xFF1B5E20)
    val borderCol = Color(0xFFDDE4D7)
    val darkTextColor = Color(0xFF191C17)
    val subTextColor = Color(0xFF43493E)
    val containerBgColor = Color(0xFFD7E8CD)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF2)) // High Density Bg
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // App bar
        TopAppBar(
            title = { Text("Student Registry", fontWeight = FontWeight.Bold, color = darkTextColor) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FBF2)),
            actions = {
                IconButton(onClick = onRegisterStudentClick) {
                    Icon(Icons.Default.PersonAdd, contentDescription = "Add Student", tint = primaryColor)
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // High Density Styled Search field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search by name or roll number...", color = subTextColor.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = primaryColor) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = subTextColor)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryColor,
                    unfocusedBorderColor = borderCol,
                    focusedLabelColor = primaryColor,
                    unfocusedLabelColor = subTextColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                singleLine = true
            )

            // Students directory list
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredStudents.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Groups,
                                    contentDescription = "Empty",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "No students found matching '$searchQuery'.",
                                    fontSize = 13.sp,
                                    color = subTextColor,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredStudents) { student ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // High Density Styled Simulated Avatar
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(containerBgColor, CircleShape)
                                            .border(1.dp, primaryColor.copy(alpha = 0.1f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.name.firstOrNull()?.toString() ?: "S",
                                            color = primaryColor,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = student.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = darkTextColor
                                        )
                                        Text(
                                            text = "Roll: ${student.rollNo} | Batch: ${student.batch}",
                                            fontSize = 11.sp,
                                            color = subTextColor
                                        )
                                        Text(
                                            text = "Major: ${student.course}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryColor
                                        )
                                    }
                                }

                                // Delete option shortcut (Warm red color)
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            viewModel.repository.studentDao.deleteStudent(student.rollNo)
                                            viewModel.showToast("Removed ${student.name} from Registry.")
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete Student",
                                        tint = Color(0xFFBA1A1A).copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}
