package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun DashboardScreen(
    viewModel: AttendanceViewModel,
    onTakeAttendanceClick: () -> Unit,
    onViewReportsClick: () -> Unit,
    onRegisterStudentClick: () -> Unit
) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendanceLogs by viewModel.attendanceList.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayStr = sdf.format(Date())

    // Calculate live stats for today
    val todayAttendance = attendanceLogs.filter { it.date == todayStr }
    val totalStudents = students.size
    val presentCount = todayAttendance.count { it.status == "Present" }
    val absentCount = totalStudents - presentCount

    val primaryColor = Color(0xFF1B5E20)
    val secondaryColor = Color(0xFF388E3C)
    val containerBgColor = Color(0xFFD7E8CD)
    val borderCol = Color(0xFFDDE4D7)
    val darkTextColor = Color(0xFF191C17)
    val subTextColor = Color(0xFF43493E)
    val errorColor = Color(0xFFBA1A1A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF2)) // High Density Bg
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // High Density Styled Custom Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clipboard Checklist Green Icon Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(primaryColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Assignment,
                        contentDescription = "Clipboard Logo",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    Text(
                        text = "Smart Attendance",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkTextColor,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = "${currentUser?.name ?: "Dr. Sharma"} • ${currentUser?.department ?: "CSE"} Dept.",
                        fontSize = 12.sp,
                        color = subTextColor
                    )
                }
            }

            // Initials Avatar
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(containerBgColor)
                    .border(1.dp, primaryColor.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val initials = currentUser?.name?.split(" ")
                    ?.filter { it.isNotEmpty() }
                    ?.mapNotNull { it.firstOrNull()?.toString() }
                    ?.joinToString("")
                    ?.take(2) ?: "DS"
                Text(
                    text = initials.uppercase(),
                    color = primaryColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Scrollable content body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Stats Dashboard Grid Area
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Active Class Banner
                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = containerBgColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "CLASS ACTIVE NOW",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = primaryColor,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "CS-402 Networks",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = darkTextColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = totalStudents.toString(),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = primaryColor
                            )
                            Text(
                                text = "Enrolled",
                                fontSize = 10.sp,
                                color = subTextColor
                            )
                        }
                    }
                }

                // Split metrics: Present Today & Absent Today
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Present Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Present Today",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = subTextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = presentCount.toString(),
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    lineHeight = 34.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingUp,
                                        contentDescription = "Trend up",
                                        tint = secondaryColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "+5%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = secondaryColor
                                    )
                                }
                            }
                        }
                    }

                    // Absent Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, borderCol, RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Absent Today",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = subTextColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = absentCount.toString(),
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = errorColor,
                                    lineHeight = 34.sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TrendingDown,
                                        contentDescription = "Trend down",
                                        tint = errorColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "-2%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = errorColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Center Section
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Take Attendance Premium Button
                Card(
                    onClick = onTakeAttendanceClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = primaryColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Camera",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TAKE ATTENDANCE",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Launch Multi-Face Recognition Camera",
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Go",
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // View Reports Card Button
                Card(
                    onClick = onViewReportsClick,
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, borderCol, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(containerBgColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BarChart,
                                contentDescription = "Reports",
                                tint = primaryColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VIEW REPORTS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = primaryColor,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Historical Data & Export to Sheets",
                                fontSize = 10.sp,
                                color = subTextColor
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Go",
                            tint = subTextColor.copy(alpha = 0.6f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Recent Logs Section (Bottom high density panel)
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT SYNCS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = subTextColor,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "View All",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryColor,
                        modifier = Modifier.clickable { onViewReportsClick() }
                    )
                }

                Card(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = borderCol,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Log Row 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF0F3ED)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "09:45",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkTextColor
                                    )
                                }
                                Column {
                                    Text(
                                        text = "CS-201 Section A",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkTextColor
                                    )
                                    Text(
                                        text = "Cloud Firestore Sync Success",
                                        fontSize = 10.sp,
                                        color = Color(0xFF74796E)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFE8F5E9))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "42 Present",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor
                                )
                            }
                        }

                        Divider(color = Color(0xFFF0F3ED), thickness = 1.dp)

                        // Log Row 2 (Override or manual)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(0.6f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF0F3ED)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "08:30",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkTextColor
                                    )
                                }
                                Column {
                                    Text(
                                        text = "ME-102 Lecture",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = darkTextColor
                                    )
                                    Text(
                                        text = "Manual Override Entry",
                                        fontSize = 10.sp,
                                        color = Color(0xFF74796E)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFF5F5F5))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "38 Present",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF757575)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
