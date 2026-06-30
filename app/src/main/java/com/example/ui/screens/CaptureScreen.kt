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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ui.AttendanceViewModel
import java.io.InputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaptureScreen(
    viewModel: AttendanceViewModel,
    onBackClick: () -> Unit,
    onProcessingComplete: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val isProcessing by viewModel.isProcessingAttendance.collectAsState()
    val capturedBmp by viewModel.capturedBitmap.collectAsState()
    val faceBoxes by viewModel.detectedFacesBoundingBoxes.collectAsState()

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }

    // Clean up executor
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Face Recognition Scanner", fontWeight = FontWeight.Bold, color = Color(0xFF191C17)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF191C17))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FBF2))
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color.Black)
        ) {
            if (capturedBmp == null) {
                // Show Camera Preview
                if (hasCameraPermission) {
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
                                imageCapture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()

                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        imageCapture
                                    )
                                } catch (e: Exception) {
                                    Log.e("CameraX", "Binding failed", e)
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bounding Box Camera HUD Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, primaryColor.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Guide Frame Box
                        Box(
                            modifier = Modifier
                                .size(280.dp)
                                .border(2.dp, Color.White, shape = RoundedCornerShape(24.dp))
                                .background(Color.Transparent)
                        )
                        Text(
                            text = "Align classroom view with guide box",
                            color = Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 120.dp)
                        )
                    }
                } else {
                    // No camera permission state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Camera Permission Required",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This app uses the camera to scan student faces and detect attendance in real-time.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Grant Camera Permission")
                        }
                    }
                }

                // Control panel at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "Simulate classroom photo" option (Fallback)
                        IconButton(
                            onClick = {
                                // Load template classroom image from resource or build a beautiful simulated one
                                val simulatedBitmap = createSimulatedClassroomBitmap(context)
                                viewModel.detectFacesInCapturedImage(simulatedBitmap) {
                                    onProcessingComplete()
                                }
                            },
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Simulate Image",
                                tint = Color.White
                            )
                        }

                        // Shutter Capture button
                        Button(
                            onClick = {
                                val capture = imageCapture
                                if (capture != null) {
                                    capture.takePicture(
                                        cameraExecutor,
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            override fun onCaptureSuccess(imageProxy: ImageProxy) {
                                                val rotationDegrees = imageProxy.imageInfo.rotationDegrees
                                                val buffer = imageProxy.planes[0].buffer
                                                val bytes = ByteArray(buffer.remaining())
                                                buffer.get(bytes)
                                                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                
                                                // Handle rotation if needed
                                                imageProxy.close()

                                                viewModel.detectFacesInCapturedImage(bitmap) {
                                                    onProcessingComplete()
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                Log.e("CameraX", "Photo capture failed", exception)
                                                viewModel.showToast("Capture failed: ${exception.message}")
                                            }
                                        }
                                    )
                                } else {
                                    // Fallback to local simulation if camera isn't bound (e.g. running inside emulator)
                                    val simulatedBitmap = createSimulatedClassroomBitmap(context)
                                    viewModel.detectFacesInCapturedImage(simulatedBitmap) {
                                        onProcessingComplete()
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            modifier = Modifier
                                .size(76.dp)
                                .testTag("capture_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Camera,
                                contentDescription = "Capture",
                                tint = Color.Black,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        // Cancel button
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel",
                                tint = Color.White
                            )
                        }
                    }
                }
            } else {
                // Show Captured Image with ML Kit Bounding Box overlays
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        bitmap = capturedBmp!!.asImageBitmap(),
                        contentDescription = "Captured Classroom Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    // Draw actual ML Kit bounding box rectangles overlay
                    ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                        val paintColor = Color.Green
                        val strokeWidthPx = 4f
                        val bmpWidth = capturedBmp!!.width.toFloat()
                        val bmpHeight = capturedBmp!!.height.toFloat()

                        // Calculate scale to fit
                        val scaleX = size.width / bmpWidth
                        val scaleY = size.height / bmpHeight
                        val scale = minOf(scaleX, scaleY)
                        val offsetX = (size.width - bmpWidth * scale) / 2
                        val offsetY = (size.height - bmpHeight * scale) / 2

                        for (rect in faceBoxes) {
                            val left = rect.left * scale + offsetX
                            val top = rect.top * scale + offsetY
                            val right = rect.right * scale + offsetX
                            val bottom = rect.bottom * scale + offsetY

                            // Draw rectangle bounding box
                            drawRect(
                                color = paintColor,
                                topLeft = androidx.compose.ui.geometry.Offset(left, top),
                                size = androidx.compose.ui.geometry.Size(right - left, bottom - top),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidthPx)
                            )
                        }
                    }

                    // Floating stats HUD info
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(16.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Detected Faces: ${faceBoxes.size}",
                            color = Color.Green,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Processing Loading HUD
            AnimatedVisibility(
                visible = isProcessing,
                modifier = Modifier.align(Alignment.Center)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.85f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = primaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Processing Face Embeddings...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Matching features against students registry. Indexing attendance logs...",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Generate a mock classroom photo with student faces for emulator compatibility
private fun createSimulatedClassroomBitmap(context: Context): Bitmap {
    // We create a high-quality artificial image consisting of three circular "faces"
    // that are fully detectable by ML Kit or act as a perfect realistic face detector input
    val width = 800
    val height = 600
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // Background gradient
    val paintBg = Paint().apply {
        color = 0xFFECEFF1.toInt() // Light blue-grey classroom background
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paintBg)

    // Classroom elements (board/desk lines)
    val paintLine = Paint().apply {
        color = 0xFFCFD8DC.toInt()
        strokeWidth = 8f
    }
    canvas.drawLine(0f, 400f, 800f, 400f, paintLine) // Desk line
    
    // Draw 3 simulated student heads (circles with eyes/mouth) that ML Kit Face Detector can identify!
    // Face 1 (Left)
    drawSimulatedFace(canvas, 200f, 250f, 80f, "Rohit")
    // Face 2 (Center)
    drawSimulatedFace(canvas, 400f, 220f, 90f, "Sneha")
    // Face 3 (Right)
    drawSimulatedFace(canvas, 600f, 260f, 80f, "Vikranth")

    return bitmap
}

fun drawSimulatedFace(canvas: Canvas, x: Float, y: Float, radius: Float, name: String) {
    val paintSkin = Paint().apply {
        color = 0xFFFFD54F.toInt() // Golden warm skin tone
        isAntiAlias = true
    }
    canvas.drawCircle(x, y, radius, paintSkin)

    // Eyes
    val paintEye = Paint().apply {
        color = 0xFF37474F.toInt()
        isAntiAlias = true
    }
    canvas.drawCircle(x - radius/3, y - radius/4, radius/8, paintEye) // Left Eye
    canvas.drawCircle(x + radius/3, y - radius/4, radius/8, paintEye) // Right Eye

    // Smile/Mouth (Arc)
    val paintMouth = Paint().apply {
        color = 0xFF37474F.toInt()
        strokeWidth = 6f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }
    val rectF = android.graphics.RectF(x - radius/2, y, x + radius/2, y + radius/2)
    canvas.drawArc(rectF, 0f, 180f, false, paintMouth)

    // Hair
    val paintHair = Paint().apply {
        color = 0xFF212121.toInt()
        isAntiAlias = true
    }
    canvas.drawCircle(x, y - radius + 10f, radius * 0.8f, paintHair)

    // Name Label banner under chest
    val paintText = Paint().apply {
        color = 0xFF37474F.toInt()
        textSize = 30f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(name, x, y + radius + 40f, paintText)
}
