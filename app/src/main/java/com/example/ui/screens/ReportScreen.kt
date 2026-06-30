package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: AttendanceViewModel,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendanceLogs by viewModel.attendanceList.collectAsStateWithLifecycle()

    val filterDate by viewModel.reportDate.collectAsStateWithLifecycle()
    val filterClass by viewModel.reportClass.collectAsStateWithLifecycle()

    // Filter attendance records by selected date
    val dayRecords = attendanceLogs.filter { it.date == filterDate }
    
    // Construct list of students paired with their attendance status
    val reportRecords = students.map { student ->
        val record = dayRecords.find { it.rollNo == student.rollNo }
        student to (record?.status ?: "Absent")
    }

    val totalCount = students.size
    val presentCount = reportRecords.count { it.second == "Present" }
    val absentCount = totalCount - presentCount
    val attendanceRate = if (totalCount > 0) (presentCount.toFloat() / totalCount) else 0f

    val primaryColor = Color(0xFF1B5E20)
    val secondaryColor = Color(0xFF388E3C)
    val borderCol = Color(0xFFDDE4D7)
    val darkTextColor = Color(0xFF191C17)
    val subTextColor = Color(0xFF43493E)
    val containerBgColor = Color(0xFFD7E8CD)
    val errorColor = Color(0xFFBA1A1A)

    var showStudentList by remember { mutableStateOf(true) }

    // Date Dialog picker setup
    val calendar = Calendar.getInstance()
    if (filterDate.isNotEmpty()) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(filterDate)
            if (date != null) calendar.time = date
        } catch (e: Exception) {
            // Use current
        }
    }

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(Calendar.YEAR, year)
            cal.set(Calendar.MONTH, month)
            cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            viewModel.reportDate.value = sdf.format(cal.time)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF2)) // High Density Bg
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // App top bar
        TopAppBar(
            title = { Text("Attendance Reports", fontWeight = FontWeight.Bold, color = darkTextColor) },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkTextColor)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FBF2)),
            actions = {
                // Export Button
                IconButton(onClick = { viewModel.exportCurrentReportToSheets() }) {
                    Icon(
                        imageVector = Icons.Default.CloudUpload,
                        contentDescription = "Export to Google Sheets",
                        tint = primaryColor
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Filters Section Card (Date + Class selection)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, borderCol),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Date selector card
                        OutlinedCard(
                            onClick = { datePickerDialog.show() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, borderCol)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Date picker", tint = primaryColor)
                                Column {
                                    Text("Date Filter", fontSize = 10.sp, color = subTextColor)
                                    Text(filterDate, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                                }
                            }
                        }

                        // Class dropdown/picker simulation card
                        OutlinedCard(
                            onClick = {
                                val nextCls = if (filterClass == "CSE") "ECE" else "CSE"
                                viewModel.reportClass.value = nextCls
                                viewModel.showToast("Filtered class: $nextCls")
                            },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, borderCol)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.School, contentDescription = "Class Selection", tint = primaryColor)
                                Column {
                                    Text("Course / Section", fontSize = 10.sp, color = subTextColor)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("$filterClass (Batch 23)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                                        Icon(Icons.Default.SwapHoriz, contentDescription = "Toggle", modifier = Modifier.size(14.dp), tint = primaryColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Visual Analytics Ring Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, borderCol),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        // Compose Canvas Circular Progress Chart
                        val animatedSweepAngle by animateFloatAsState(
                            targetValue = attendanceRate * 360f,
                            animationSpec = tween(durationMillis = 1000)
                        )

                        Box(
                            modifier = Modifier.size(110.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                // Background circular track
                                drawCircle(
                                    color = Color.LightGray.copy(alpha = 0.3f),
                                    style = Stroke(width = 10.dp.toPx())
                                )
                                // Active percentage progress arc
                                drawArc(
                                    color = if (attendanceRate >= 0.75f) primaryColor else secondaryColor,
                                    startAngle = -90f,
                                    sweepAngle = animatedSweepAngle,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${(attendanceRate * 100).toInt()}%",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (attendanceRate >= 0.75f) primaryColor else secondaryColor
                                )
                                Text("Present", fontSize = 10.sp, color = subTextColor)
                            }
                        }

                        // Text Info Details
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Daily Statistics",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = darkTextColor
                            )

                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Total Registered:", fontSize = 12.sp, color = subTextColor)
                                Text("$totalCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Present Count:", fontSize = 12.sp, color = subTextColor)
                                Text("$presentCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Absent Count:", fontSize = 12.sp, color = subTextColor)
                                Text("$absentCount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = errorColor)
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Google Sheets action shortcut
                            Button(
                                onClick = { viewModel.exportCurrentReportToSheets() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.GridOn, contentDescription = "Sheets Logo", modifier = Modifier.size(16.dp), tint = Color.White)
                                    Text("Export to Sheets", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // Expandable student list header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStudentList = !showStudentList }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Attendance Log (${reportRecords.size})",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkTextColor
                    )
                    Icon(
                        imageVector = if (showStudentList) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Expand toggle",
                        tint = primaryColor
                    )
                }
            }

            // Student records rows
            if (showStudentList) {
                if (reportRecords.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, borderCol),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No records logged for date $filterDate.",
                                fontSize = 13.sp,
                                color = subTextColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(reportRecords) { (student, status) ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (status == "Present") containerBgColor else borderCol
                            ),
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
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Status icon badge
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                color = if (status == "Present") containerBgColor else Color(0xFFFFEBEE),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (status == "Present") Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = status,
                                            tint = if (status == "Present") primaryColor else errorColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = student.name,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = darkTextColor
                                        )
                                        Text(
                                            text = "Roll: ${student.rollNo} | ${student.course}",
                                            fontSize = 11.sp,
                                            color = subTextColor
                                        )
                                    }
                                }

                                // Status text badge
                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = if (status == "Present") containerBgColor else Color(0xFFFFEBEE),
                                    contentColor = if (status == "Present") primaryColor else errorColor
                                ) {
                                    Text(
                                        text = status,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom spacer
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
