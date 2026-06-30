package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AttendanceViewModel
import java.io.InputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: AttendanceViewModel,
    onCancelClick: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    val rollNo by viewModel.regRollNo.collectAsStateWithLifecycle()
    val name by viewModel.regName.collectAsStateWithLifecycle()
    val course by viewModel.regCourse.collectAsStateWithLifecycle()
    val batch by viewModel.regBatch.collectAsStateWithLifecycle()
    val photo by viewModel.regPhoto.collectAsStateWithLifecycle()

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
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
        TopAppBar(
            title = { Text("Register Student Face", fontWeight = FontWeight.Bold, color = darkTextColor) },
            navigationIcon = {
                IconButton(onClick = onCancelClick) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = darkTextColor)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FBF2))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Camera / Image Box (High Density rounded frame)
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, primaryColor, RoundedCornerShape(24.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (photo == null) {
                    if (hasCameraPermission) {
                        // Tiny CameraX view for registration portrait
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                }
                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    val cameraProvider = cameraProviderFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    imageCapture = ImageCapture.Builder().build()
                                    val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA // Front-facing for portrait

                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            imageCapture
                                        )
                                    } catch (e: Exception) {
                                        Log.e("CameraXReg", "Binding failed", e)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Oval Face Guide outline overlay
                        Box(
                            modifier = Modifier
                                .size(140.dp, 160.dp)
                                .border(1.5.dp, Color.White, shape = CircleShape)
                        )

                        // Action overlay click
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Transparent)
                                .clickable {
                                    val capture = imageCapture
                                    if (capture != null) {
                                        capture.takePicture(
                                            cameraExecutor,
                                            object : ImageCapture.OnImageCapturedCallback() {
                                                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                                    val buffer = imageProxy.planes[0].buffer
                                                    val bytes = ByteArray(buffer.remaining())
                                                    buffer.get(bytes)
                                                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                    imageProxy.close()
                                                    viewModel.regPhoto.value = bitmap
                                                }

                                                override fun onError(exception: ImageCaptureException) {
                                                    Log.e("CameraX", "Registration capture failed", exception)
                                                    viewModel.showToast("Capture failed: ${exception.message}")
                                                }
                                            }
                                        )
                                    } else {
                                        // Fallback simulate portrait
                                        viewModel.regPhoto.value = createSimulatedPortraitBitmap(name.ifEmpty { "Student" })
                                    }
                                }
                        ) {
                            Text(
                                text = "TAP OVAL TO SNAP",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .padding(bottom = 12.dp)
                            )
                        }
                    } else {
                        // Permission request prompt
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = Color.LightGray, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                                Text("Grant Camera", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                } else {
                    // Show captured portrait photo
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            bitmap = photo!!.asImageBitmap(),
                            contentDescription = "Portrait Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // Trash retake action
                        IconButton(
                            onClick = { viewModel.regPhoto.value = null },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Retake", tint = Color.Red)
                        }
                    }
                }
            }

            // Simple Simulator button
            if (photo == null) {
                OutlinedButton(
                    onClick = {
                        viewModel.regPhoto.value = createSimulatedPortraitBitmap(name.ifEmpty { "Student" })
                    },
                    border = BorderStroke(1.dp, borderCol),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryColor),
                    modifier = Modifier.height(36.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Face, contentDescription = "Face", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simulate Portrait Face", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Student Metadata Form (High Density Box)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Student Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = darkTextColor)

                    // Roll Number Input
                    OutlinedTextField(
                        value = rollNo,
                        onValueChange = { viewModel.regRollNo.value = it },
                        label = { Text("Roll Number (e.g., 23CSE106)") },
                        leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = "Roll", tint = primaryColor) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderCol,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = subTextColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("roll_no_input"),
                        singleLine = true
                    )

                    // Full Name Input
                    OutlinedTextField(
                        value = name,
                        onValueChange = { viewModel.regName.value = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Name", tint = primaryColor) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderCol,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = subTextColor
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("full_name_input"),
                        singleLine = true
                    )

                    // Course / Major Toggle Option Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedCard(
                            onClick = { viewModel.regCourse.value = "CSE" },
                            colors = CardDefaults.cardColors(
                                containerColor = if (course == "CSE") containerBgColor else Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (course == "CSE") 2.dp else 1.dp,
                                color = if (course == "CSE") primaryColor else borderCol
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                Text("CSE (CompSci)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (course == "CSE") primaryColor else subTextColor)
                            }
                        }

                        OutlinedCard(
                            onClick = { viewModel.regCourse.value = "ECE" },
                            colors = CardDefaults.cardColors(
                                containerColor = if (course == "ECE") containerBgColor else Color.Transparent
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                width = if (course == "ECE") 2.dp else 1.dp,
                                color = if (course == "ECE") primaryColor else borderCol
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                                Text("ECE (Telecom)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (course == "ECE") primaryColor else subTextColor)
                            }
                        }
                    }

                    // Batch Selector Input
                    OutlinedTextField(
                        value = batch,
                        onValueChange = { viewModel.regBatch.value = it },
                        label = { Text("Batch / Academic Session") },
                        leadingIcon = { Icon(Icons.Default.School, contentDescription = "Batch", tint = primaryColor) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryColor,
                            unfocusedBorderColor = borderCol,
                            focusedLabelColor = primaryColor,
                            unfocusedLabelColor = subTextColor
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }

            // Save & Cancel Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onCancelClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderCol),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = subTextColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Cancel", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.registerStudent(onRegisterSuccess)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("save_student_button")
                ) {
                    Text("Capture & Save", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// Generate a mock face portrait for student registration in emulator compatibility
private fun createSimulatedPortraitBitmap(name: String): Bitmap {
    val width = 400
    val height = 400
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Warm background gradient
    val paintBg = Paint().apply {
        color = 0xFFFFF176.toInt() // Cheerful light yellow circle backdrop
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paintBg)

    // Drawing perfect face
    drawSimulatedFace(canvas, 200f, 180f, 120f, name)

    return bitmap
}
