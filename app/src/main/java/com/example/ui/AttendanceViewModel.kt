package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceEntity
import com.example.data.AttendanceRepository
import com.example.data.StudentEntity
import com.example.data.UserEntity
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AttendanceViewModel(application: Application) : AndroidViewModel(application) {
    val repository = AttendanceRepository(application)

    // Auth state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Students list
    private val _students = MutableStateFlow<List<StudentEntity>>(emptyList())
    val students: StateFlow<List<StudentEntity>> = _students.asStateFlow()

    // Attendance logs
    private val _attendanceList = MutableStateFlow<List<AttendanceEntity>>(emptyList())
    val attendanceList: StateFlow<List<AttendanceEntity>> = _attendanceList.asStateFlow()

    // Current report filters
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val reportDate = MutableStateFlow(sdf.format(Date()))
    val reportClass = MutableStateFlow("CSE")

    // Camera Capture States
    val capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val detectedFacesBoundingBoxes = MutableStateFlow<List<Rect>>(emptyList())
    val isProcessingAttendance = MutableStateFlow(false)

    // Student registration form
    val regRollNo = MutableStateFlow("")
    val regName = MutableStateFlow("")
    val regCourse = MutableStateFlow("CSE")
    val regBatch = MutableStateFlow("2023-2027")
    val regPhoto = MutableStateFlow<Bitmap?>(null)

    // UI Feedback
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        viewModelScope.launch {
            // Prepopulate database with default items for beautiful out-of-the-box demo
            repository.prepopulateIfNeeded()

            // Observe students
            repository.studentDao.getAllStudents().collect {
                _students.value = it
            }
        }

        viewModelScope.launch {
            // Observe overall attendance
            repository.attendanceDao.getAllAttendance().collect {
                _attendanceList.value = it
            }
        }
    }

    fun showToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }

    // Login Action
    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.loginUser(email, password)
            if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
                showToast("Welcome back, ${result.getOrNull()?.name}!")
                onSuccess()
            } else {
                showToast("Login failed: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    // Logout Action
    fun logout(onSuccess: () -> Unit) {
        _currentUser.value = null
        showToast("Logged out successfully")
        onSuccess()
    }

    // Register a new student
    fun registerStudent(onSuccess: () -> Unit) {
        val rollNo = regRollNo.value.trim().uppercase()
        val name = regName.value.trim()
        val course = regCourse.value
        val batch = regBatch.value
        val photo = regPhoto.value

        if (rollNo.isEmpty() || name.isEmpty()) {
            showToast("Roll Number and Name are required!")
            return
        }

        viewModelScope.launch {
            val result = repository.registerStudent(rollNo, name, course, batch, photo)
            if (result.isSuccess) {
                showToast("Student $name registered successfully!")
                // Reset form
                regRollNo.value = ""
                regName.value = ""
                regPhoto.value = null
                onSuccess()
            } else {
                showToast("Registration failed: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    // Run on-device ML Kit face detection on captured bitmap
    fun detectFacesInCapturedImage(bitmap: Bitmap, onComplete: () -> Unit) {
        isProcessingAttendance.value = true
        capturedBitmap.value = bitmap
        detectedFacesBoundingBoxes.value = emptyList()

        val image = InputImage.fromBitmap(bitmap, 0)
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .build()
        val detector = FaceDetection.getClient(options)

        detector.process(image)
            .addOnSuccessListener { faces ->
                val boxes = faces.map { it.boundingBox }
                detectedFacesBoundingBoxes.value = boxes
                Log.d("MLKitFace", "Detected ${boxes.size} faces successfully.")

                // Process matching and mark attendance records
                viewModelScope.launch {
                    val result = repository.processClassroomAttendance(
                        detectedFacesCount = boxes.size,
                        studentsList = _students.value,
                        classroomBitmap = bitmap
                    )
                    isProcessingAttendance.value = false
                    if (result.isSuccess) {
                        showToast("Marked attendance for ${boxes.size} detected students!")
                        onComplete()
                    } else {
                        showToast("Marking failed: ${result.exceptionOrNull()?.message}")
                        onComplete()
                    }
                }
            }
            .addOnFailureListener { e ->
                isProcessingAttendance.value = false
                Log.e("MLKitFace", "Face detection failed", e)
                showToast("ML Kit face detection failed: ${e.message}. Simulating detection...")
                
                // Fallback simulation in case of any dynamic framework load/emulator issue
                viewModelScope.launch {
                    val result = repository.processClassroomAttendance(
                        detectedFacesCount = 3, // Simulate 3 detected faces
                        studentsList = _students.value,
                        classroomBitmap = bitmap
                    )
                    if (result.isSuccess) {
                        showToast("Marked attendance (Simulated Match)!")
                    }
                    onComplete()
                }
            }
    }

    // Export reports to Google Sheets
    fun exportCurrentReportToSheets() {
        val date = reportDate.value
        val cls = reportClass.value
        // Filter attendance for the report date
        val currentRecords = _attendanceList.value.filter { it.date == date }

        if (currentRecords.isEmpty()) {
            showToast("No records found for date $date to export.")
            return
        }

        viewModelScope.launch {
            showToast("Exporting to Google Sheets...")
            val result = repository.exportToSheets(date, cls, currentRecords)
            if (result.isSuccess) {
                showToast(result.getOrDefault("Successfully exported!"))
            } else {
                showToast("Export failed: ${result.exceptionOrNull()?.message}")
            }
        }
    }
}
