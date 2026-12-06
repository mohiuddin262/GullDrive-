
package com.gulldrive

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private val GullPurple = Color(0xFF684BA0)
private val GullBackground = Color(0xFFFFFBFF)

private enum class AppScreen {
    LOGIN, MODE, CUSTOMER, RIDER, SERVICE, BOOKING
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GullDriveApp()
        }
    }
}

@Composable
fun GullDriveApp() {
    var screen by remember { mutableStateOf(AppScreen.LOGIN) }
    var service by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf("Bike") }
    var fare by remember { mutableStateOf("Fixed Fare") }
    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }

    BackHandler(enabled = screen != AppScreen.LOGIN) {
        screen = when (screen) {
            AppScreen.MODE -> AppScreen.LOGIN
            AppScreen.CUSTOMER, AppScreen.RIDER -> AppScreen.MODE
            AppScreen.SERVICE -> AppScreen.CUSTOMER
            AppScreen.BOOKING -> AppScreen.SERVICE
            AppScreen.LOGIN -> AppScreen.LOGIN
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = GullPurple,
            background = GullBackground,
            surface = Color.White
        )
    ) {
        Surface(
            Modifier.fillMaxSize(),
            color = GullBackground
        ) {
            when (screen) {
                AppScreen.LOGIN ->
                    LoginScreen { screen = AppScreen.MODE }

                AppScreen.MODE ->
                    MainModeScreen(
                        onCustomer = { screen = AppScreen.CUSTOMER },
                        onRider = { screen = AppScreen.RIDER }
                    )

                AppScreen.CUSTOMER ->
                    CustomerScreen(
                        onServiceSelected = {
                            service = it
                            screen = AppScreen.SERVICE
                        },
                        onBack = { screen = AppScreen.MODE }
                    )

                AppScreen.RIDER ->
                    RiderScreen { screen = AppScreen.MODE }

                AppScreen.SERVICE ->
                    ServiceScreen(
                        service, vehicle, { vehicle = it },
                        fare, { fare = it },
                        pickup, { pickup = it },
                        destination, { destination = it },
                        { screen = AppScreen.BOOKING },
                        { screen = AppScreen.CUSTOMER }
                    )

                AppScreen.BOOKING ->
                    BookingScreen(
                        service, pickup, destination,
                        vehicle, fare,
                        { screen = AppScreen.SERVICE }
                    )
            }
        }
    }
}

@Composable
private fun GullLogo() {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = GullPurple,
        modifier = Modifier.size(112.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                "G",
                fontSize = 70.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PageColumn(
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    PageColumn {
        Spacer(Modifier.height(35.dp))
        GullLogo()
        Spacer(Modifier.height(20.dp))

        Text(
            "GullDrive",
            fontSize = 40.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your Journey, Our Responsibility",
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(35.dp))

        Text(
            "Login / Register",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it.filter(Char::isDigit).take(11)
                error = ""
            },
            label = { Text("Mobile Number") },
            placeholder = { Text("03XXXXXXXXX") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(18.dp))

        PurpleButton("Continue") {
            if (phone.length == 11 && phone.startsWith("03")) {
                onContinue()
            } else {
                error = "Please enter a valid 11 digit mobile number."
            }
        }

        if (error.isNotBlank()) {
            Text(error, color = Color.Red)
        }

        Spacer(Modifier.height(15.dp))

        Text(
            "OTP verification will be connected with the backend.",
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MainModeScreen(
    onCustomer: () -> Unit,
    onRider: () -> Unit
) {
    PageColumn {
        Spacer(Modifier.height(35.dp))
        GullLogo()
        Spacer(Modifier.height(20.dp))

        Text(
            "GullDrive",
            fontSize = 40.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Your Journey, Our Responsibility",
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(45.dp))

        PurpleButton("Customer Mode", onCustomer)
        Spacer(Modifier.height(16.dp))
        PurpleButton("Rider Mode", onRider)
    }
}

@Composable
private fun CustomerScreen(
    onServiceSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    PageColumn {
        Text(
            "GullDrive",
            fontSize = 36.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "Welcome, Customer!",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Text("Choose Your Service")

        Spacer(Modifier.height(25.dp))

        listOf(
            "Passenger Ride",
            "Parcel Delivery",
            "Food Delivery",
            "Grocery Delivery"
        ).forEach {
            ServiceCard(it) { onServiceSelected(it) }
        }

        Spacer(Modifier.height(15.dp))
        PurpleButton("Back to Main Screen", onBack)
    }
}

// --------------------------------------------------
// RIDER REGISTRATION
// --------------------------------------------------

@Composable
private fun RiderScreen(onBack: () -> Unit) {
    var section by remember { mutableStateOf("MENU") }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    var vehicle by remember { mutableStateOf("Bike") }
    var vehicleNumber by remember { mutableStateOf("") }

    var cnic by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }

    var cnicFront by remember { mutableStateOf(false) }
    var cnicBack by remember { mutableStateOf(false) }
    var licenseFront by remember { mutableStateOf(false) }
    var licenseBack by remember { mutableStateOf(false) }

    var imageTarget by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    var faceVerified by remember { mutableStateOf(false) }

    val context = LocalContext.current

    var cameraGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            cameraGranted = granted
            message = if (granted) {
                "Camera permission granted. Start verification."
            } else {
                "Camera permission is required for face verification."
            }
        }

    val picker =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->
            if (uri != null) {
                when (imageTarget) {
                    "CNIC_FRONT" -> cnicFront = true
                    "CNIC_BACK" -> cnicBack = true
                    "LICENSE_FRONT" -> licenseFront = true
                    "LICENSE_BACK" -> licenseBack = true
                }

                message =
                    "Image selected on this device. Server upload is not connected yet."
            }
        }

    BackHandler(enabled = section != "MENU") {
        section = "MENU"
        message = ""
    }

    PageColumn {
        Text(
            "GullDrive",
            fontSize = 34.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        when (section) {

            "MENU" -> {
                GullLogo()

                Text(
                    "Rider Registration",
                    fontSize = 26.sp,
                    color = GullPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                RiderMenuButton("CNIC Registration") {
                    section = "CNIC"
                    message = ""
                }

                RiderMenuButton("Rider Registration") {
                    section = "REGISTER"
                    message = ""
                }

                RiderMenuButton("License Registration") {
                    section = "LICENSE"
                    message = ""
                }

                RiderMenuButton("Face Verification") {
                    section = "FACE"
                    message = ""
                }

                PurpleButton("Back to Main Screen", onBack)
            }

            "CNIC" -> {
                Text(
                    "CNIC Registration",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    cnic,
                    { cnic = it.filter(Char::isDigit).take(13) },
                    label = { Text("CNIC Number (13 digits)") },
                    modifier = Modifier.fillMaxWidth()
                )

                DocumentPickerButton(
                    "Select CNIC Front Image",
                    cnicFront
                ) {
                    imageTarget = "CNIC_FRONT"
                    picker.launch("image/*")
                }

                DocumentPickerButton(
                    "Select CNIC Back Image",
                    cnicBack
                ) {
                    imageTarget = "CNIC_BACK"
                    picker.launch("image/*")
                }

                PurpleButton("Submit CNIC") {
                    message = when {
                        cnic.length != 13 ->
                            "Please enter a valid 13 digit CNIC."

                        !cnicFront || !cnicBack ->
                            "Please select both CNIC images."

                        else ->
                            "CNIC details entered. Backend upload is pending."
                    }
                }
            }

            "REGISTER" -> {
                Text(
                    "Rider Information",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    name,
                    { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    phone,
                    { phone = it.filter(Char::isDigit).take(11) },
                    label = { Text("Mobile Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    address,
                    { address = it },
                    label = { Text("Complete Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    "Select Vehicle",
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                )

                listOf("Bike", "Car", "Rickshaw", "Van").forEach {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { vehicle = it },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            vehicle == it,
                            { vehicle = it }
                        )
                        Text(it)
                    }
                }

                OutlinedTextField(
                    vehicleNumber,
                    { vehicleNumber = it },
                    label = { Text("Vehicle Registration Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                PurpleButton("Submit Rider Registration") {
                    message = when {
                        name.isBlank() ->
                            "Please enter your name."

                        phone.length != 11 || !phone.startsWith("03") ->
                            "Enter a valid mobile number."

                        address.isBlank() ->
                            "Please enter your address."

                        vehicleNumber.isBlank() ->
                            "Please enter vehicle number."

                        else ->
                            "Rider details entered. Backend registration is pending."
                    }
                }
            }

            "LICENSE" -> {
                Text(
                    "Driving License Registration",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    license,
                    { license = it },
                    label = { Text("Driving License Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                DocumentPickerButton(
                    "Select License Front Image",
                    licenseFront
                ) {
                    imageTarget = "LICENSE_FRONT"
                    picker.launch("image/*")
                }

                DocumentPickerButton(
                    "Select License Back Image",
                    licenseBack
                ) {
                    imageTarget = "LICENSE_BACK"
                    picker.launch("image/*")
                }

                PurpleButton("Submit Driving License") {
                    message = when {
                        license.isBlank() ->
                            "Please enter license number."

                        !licenseFront || !licenseBack ->
                            "Please select both license images."

                        else ->
                            "License details entered. Backend upload is pending."
                    }
                }
            }

            // ------------------------------------------
            // LIVE FACE VERIFICATION
            // ------------------------------------------

            "FACE" -> {
                Text(
                    "Live Face Verification",
                    fontSize = 25.sp,
                    color = GullPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))

                if (faceVerified) {

                    GullLogo()

                    Text(
                        "Face Verification Successful!",
                        fontSize = 22.sp,
                        color = Color(0xFF188548),
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        "Live face detection and the requested movements were completed on this device.",
                        textAlign = TextAlign.Center
                    )

                    Text(
                        "Admin approval and secure server verification are still pending.",
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )

                } else {

                    Text(
                        "Please keep your face clearly visible in the camera.",
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    if (!cameraGranted) {

                        GullLogo()

                        PurpleButton("Allow Camera and Start") {
                            cameraPermissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }

                    } else {

                        CameraFaceVerification(
                            onStatus = { message = it },
                            onVerified = {
                                faceVerified = true
                                message = "Face verification completed."
                            }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "Verification steps: Blink, turn left, then turn right.",
                        color = GullPurple,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                if (faceVerified) {
                    PurpleButton("Back to Rider Menu") {
                        section = "MENU"
                        message = ""
                    }
                }
            }
        }

        if (message.isNotBlank() && section != "FACE") {
            Spacer(Modifier.height(12.dp))
            Text(
                message,
                color = GullPurple,
                textAlign = TextAlign.Center
            )
        }

        if (message.isNotBlank() && section == "FACE" && !faceVerified) {
            Spacer(Modifier.height(8.dp))
            Text(
                message,
                color = GullPurple,
                textAlign = TextAlign.Center
            )
        }

        if (section != "MENU" && !(section == "FACE" && faceVerified)) {
            Spacer(Modifier.height(18.dp))
            PurpleButton("Back to Rider Menu") {
                section = "MENU"
                message = ""
            }
        }
    }
}

// --------------------------------------------------
// FACE LIVENESS TRACKER
// --------------------------------------------------

private class FaceLivenessTracker {

    private var step = 0
    private var eyesClosed = false

    @Synchronized
    fun process(face: Face): String {

        val leftEye = face.leftEyeOpenProbability
        val rightEye = face.rightEyeOpenProbability

        val yaw = face.headEulerAngleY

        when (step) {

            0 -> {
                if (leftEye != null && rightEye != null) {

                    if (leftEye < 0.35f && rightEye < 0.35f) {
                        eyesClosed = true
                    }

                    if (
                        eyesClosed &&
                        leftEye > 0.65f &&
                        rightEye > 0.65f
                    ) {
                        step = 1
                        return "Blink successful. Now turn your head LEFT."
                    }
                }

                return "Please blink both eyes."
            }

            1 -> {
                if (yaw > 18f) {
                    step = 2
                    return "Left movement detected. Now turn your head RIGHT."
                }

                return "Please turn your head LEFT."
            }

            2 -> {
                if (yaw < -18f) {
                    step = 3
                    return "All movements completed."
                }

                return "Please turn your head RIGHT."
            }

            else -> {
                return "Verification completed."
            }
        }
    }

    @Synchronized
    fun isComplete(): Boolean = step >= 3
}

// --------------------------------------------------
// CAMERAX + ML KIT FACE DETECTION
// --------------------------------------------------

@Composable
private fun CameraFaceVerification(
    onStatus: (String) -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode =
                PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    val executor = remember {
        Executors.newSingleThreadExecutor()
    }

    val tracker = remember {
        FaceLivenessTracker()
    }

    val detector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(
                    FaceDetectorOptions.PERFORMANCE_MODE_FAST
                )
                .setClassificationMode(
                    FaceDetectorOptions.CLASSIFICATION_MODE_ALL
                )
                .setMinFaceSize(0.15f)
                .build()
        )
    }

    val completed = remember {
        AtomicBoolean(false)
    }

    DisposableEffect(lifecycleOwner, previewView) {

        var provider: ProcessCameraProvider? = null
        var disposed = false

        val future =
            ProcessCameraProvider.getInstance(context)

        future.addListener({

            if (disposed) return@addListener

            try {
                val cameraProvider = future.get()
                provider = cameraProvider

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(
                            previewView.surfaceProvider
                        )
                    }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(
                        ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                    )
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->

                    val mediaImage = imageProxy.image

                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }

                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )

                    detector.process(inputImage)
                        .addOnSuccessListener { faces ->

                            if (completed.get()) {
                                return@addOnSuccessListener
                            }

                            when {

                                faces.isEmpty() -> {
                                    onStatus(
                                        "Face not detected. Look at the camera."
                                    )
                                }

                                faces.size > 1 -> {
                                    onStatus(
                                        "Only one person should be visible."
                                    )
                                }

                                else -> {
                                    val status =
                                        tracker.process(faces[0])

                                    onStatus(status)

                                    if (
                                        tracker.isComplete() &&
                                        completed.compareAndSet(false, true)
                                    ) {
                                        onVerified()
                                    }
                                }
                            }
                        }
                        .addOnFailureListener {
                            onStatus(
                                "Face detection failed. Please try again."
                            )
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_FRONT_CAMERA,
                    preview,
                    analysis
                )

                onStatus(
                    "Camera connected. Please look at the camera and blink."
                )

            } catch (e: Exception) {

                onStatus(
                    "Camera could not start: ${e.localizedMessage ?: "Unknown error"}"
                )
            }

        }, ContextCompat.getMainExecutor(context))

        onDispose {
            disposed = true
            provider?.unbindAll()
            executor.shutdown()
            detector.close()
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        AndroidView(
            factory = { previewView },
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Keep your face inside the camera view.",
            color = GullPurple,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

// --------------------------------------------------
// RIDER MENU COMPONENTS
// --------------------------------------------------

@Composable
private fun RiderMenuButton(
    title: String,
    onClick: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                color = GullPurple,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                "›",
                color = GullPurple,
                fontSize = 28.sp
            )
        }
    }
}

@Composable
private fun DocumentPickerButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    PurpleButton(
        if (selected) "$title ✓" else title,
        onClick
    )
}

// --------------------------------------------------
// CUSTOMER SERVICE SCREENS
// --------------------------------------------------

@Composable
private fun ServiceScreen(
    service: String,
    vehicle: String,
    onVehicleChange: (String) -> Unit,
    fare: String,
    onFareChange: (String) -> Unit,
    pickup: String,
    onPickupChange: (String) -> Unit,
    destination: String,
    onDestinationChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    var error by remember { mutableStateOf("") }

    PageColumn {

        Text(
            "GullDrive",
            fontSize = 34.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Text(
            service,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            pickup,
            onPickupChange,
            label = { Text("Pickup Location") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            destination,
            onDestinationChange,
            label = { Text("Destination / Delivery Address") },
            modifier = Modifier.fillMaxWidth()
        )

        if (service == "Passenger Ride") {

            Text(
                "Select Vehicle",
                fontWeight = FontWeight.Bold
            )

            listOf("Bike", "Car", "Rickshaw", "Van").forEach {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onVehicleChange(it) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        vehicle == it,
                        { onVehicleChange(it) }
                    )
                    Text(it)
                }
            }

            Text(
                "Select Fare Option",
                fontWeight = FontWeight.Bold
            )

            listOf("Fixed Fare", "Negotiate Fare").forEach {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onFareChange(it) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        fare == it,
                        { onFareChange(it) }
                    )
                    Text(it)
                }
            }
        }

        PurpleButton("Continue") {
            if (pickup.isBlank() || destination.isBlank()) {
                error = "Please enter both locations."
            } else {
                error = ""
                onContinue()
            }
        }

        if (error.isNotBlank()) {
            Text(error, color = Color.Red)
        }

        PurpleButton("Back to Services", onBack)
    }
}

@Composable
private fun BookingScreen(
    service: String,
    pickup: String,
    destination: String,
    vehicle: String,
    fare: String,
    onBack: () -> Unit
) {
    PageColumn {

        GullLogo()

        Text(
            "Booking Details",
            fontSize = 27.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        BookingDetail("Service", service)
        BookingDetail("Pickup", pickup)
        BookingDetail("Destination", destination)

        if (service == "Passenger Ride") {
            BookingDetail("Vehicle", vehicle)
            BookingDetail("Fare Option", fare)
        }

        Text(
            "Actual booking and rider matching will be connected with the backend.",
            textAlign = TextAlign.Center
        )

        PurpleButton("Back to Edit Details", onBack)
    }
}

@Composable
private fun BookingDetail(
    label: String,
    value: String
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(Modifier.padding(16.dp)) {

            Text(
                label,
                color = Color.Gray,
                fontSize = 13.sp
            )

            Text(
                value,
                color = GullPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
private fun ServiceCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(82.dp)
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                title,
                color = GullPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            )
        }
    }
}

@Composable
private fun PurpleButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .height(58.dp),
        shape = RoundedCornerShape(40.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GullPurple,
            contentColor = Color.White
        )
    ) {
        Text(
            text,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
