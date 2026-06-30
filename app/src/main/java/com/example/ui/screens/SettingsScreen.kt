package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AttendanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AttendanceViewModel,
    onLogoutClick: () -> Unit
) {
    val currentUserState = viewModel.currentUser.collectAsState()
    val user = currentUserState.value

    var showFirebaseDocs by remember { mutableStateOf(false) }
    var showSheetsDocs by remember { mutableStateOf(false) }

    val primaryColor = Color(0xFF1B5E20)
    val borderCol = Color(0xFFDDE4D7)
    val darkTextColor = Color(0xFF191C17)
    val subTextColor = Color(0xFF43493E)
    val containerBgColor = Color(0xFFD7E8CD)
    val errorColor = Color(0xFFBA1A1A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF2)) // High Density Bg
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        TopAppBar(
            title = { Text("Profile & Settings", fontWeight = FontWeight.Bold, color = darkTextColor) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FBF2))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Profile Card (High Density style)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, borderCol),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(containerBgColor, CircleShape)
                            .border(1.dp, primaryColor.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Photo",
                            tint = primaryColor,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Column {
                        Text(
                            text = user?.name ?: "Dr. Sharma",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkTextColor
                        )
                        Text(
                            text = user?.email ?: "sharma@college.edu",
                            fontSize = 12.sp,
                            color = subTextColor
                        )
                        Text(
                            text = "Role: ${user?.role?.uppercase() ?: "FACULTY"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryColor,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Sync Status
            Text(
                text = "SYSTEM SYNC STATUS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = subTextColor,
                letterSpacing = 1.2.sp
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CloudSync, contentDescription = "Firestore Sync", tint = primaryColor)
                            Text("Firestore Database Sync", fontSize = 13.sp, color = darkTextColor)
                        }
                        Text("Active", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.UploadFile, contentDescription = "Storage Sync", tint = primaryColor)
                            Text("Firebase Storage Upload", fontSize = 13.sp, color = darkTextColor)
                        }
                        Text("Active", color = primaryColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SettingsCell, contentDescription = "ML Kit version", tint = primaryColor)
                            Text("ML Kit Face Detection SDK", fontSize = 13.sp, color = darkTextColor)
                        }
                        Text("v16.1.6", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = darkTextColor)
                    }
                }
            }

            // Developer Credentials Expandable sections
            Text(
                text = "DEVELOPER REFERENCE CONFIGS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = subTextColor,
                letterSpacing = 1.2.sp
            )

            // Section 1: Firebase Security Rules
            OutlinedCard(
                onClick = { showFirebaseDocs = !showFirebaseDocs },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = "Rules", tint = primaryColor)
                            Text("Firestore Security Rules", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                        }
                        Icon(if (showFirebaseDocs) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "toggle", tint = subTextColor)
                    }

                    AnimatedVisibility(visible = showFirebaseDocs) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "rules_version = '2';\n" +
                                        "service cloud.firestore {\n" +
                                        "  match /databases/{database}/documents {\n" +
                                        "    match /students/{rollNo} {\n" +
                                        "      allow read: if request.auth != null;\n" +
                                        "      allow write: if request.auth != null && request.auth.token.role == 'admin';\n" +
                                        "    }\n" +
                                        "    match /attendance/{id} {\n" +
                                        "      allow read, write: if request.auth != null;\n" +
                                        "    }\n" +
                                        "  }\n" +
                                        "}",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.05f))
                                    .padding(8.dp)
                                    .border(0.5.dp, borderCol)
                                    .padding(6.dp),
                                color = subTextColor
                            )
                        }
                    }
                }
            }

            // Section 2: Google Sheets API Trigger Setup
            OutlinedCard(
                onClick = { showSheetsDocs = !showSheetsDocs },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.outlinedCardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Code, contentDescription = "Functions", tint = primaryColor)
                            Text("Cloud Functions Integration", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = darkTextColor)
                        }
                        Icon(if (showSheetsDocs) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = "toggle", tint = subTextColor)
                    }

                    AnimatedVisibility(visible = showSheetsDocs) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = "exports.exportToSheets = functions.https.onCall(async (data, context) => {\n" +
                                        "  const { date, records } = data;\n" +
                                        "  const auth = new google.auth.GoogleAuth({\n" +
                                        "    scopes: ['https://www.googleapis.com/auth/spreadsheets']\n" +
                                        "  });\n" +
                                        "  const sheets = google.sheets({ version: 'v4', auth });\n" +
                                        "  await sheets.spreadsheets.values.append({\n" +
                                        "    spreadsheetId: 'YOUR_SPREADSHEET_ID',\n" +
                                        "    range: 'CSE-A!A1',\n" +
                                        "    valueInputOption: 'RAW',\n" +
                                        "    resource: { values: records }\n" +
                                        "  });\n" +
                                        "  return { success: true };\n" +
                                        "});",
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.05f))
                                    .padding(8.dp)
                                    .border(0.5.dp, borderCol)
                                    .padding(6.dp),
                                color = subTextColor
                            )
                        }
                    }
                }
            }

            // Logout Button
            Button(
                onClick = onLogoutClick,
                colors = ButtonDefaults.buttonColors(containerColor = errorColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                    Text("LOGOUT ACCOUNT", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
