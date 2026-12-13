package com.gulldrive

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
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
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

private val GullPurple = Color(0xFF684BA0)
private val GullYellow = Color(0xFFFFC928)
private val GullBackground = Color(0xFFFFFBFF)

private enum class AppScreen { LOGIN, MODE, CUSTOMER, RIDER, SERVICE, BOOKING }

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GullDriveApp() }
    }
}

@Composable
fun GullDriveApp() {
    var screen by remember { mutableStateOf(AppScreen.LOGIN) }
    var service by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("Rawalpindi") }
    var vehicle by remember { mutableStateOf("Bike") }
    var fare by remember { mutableStateOf("Fixed Fare") }
    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var payment by remember { mutableStateOf("Cash") }
    var offeredFare by remember { mutableStateOf("") }
    var itemDetails by remember { mutableStateOf("") }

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
            secondary = GullYellow,
            background = GullBackground,
            surface = Color.White
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = GullBackground) {
            when (screen) {
                AppScreen.LOGIN -> LoginScreen { screen = AppScreen.MODE }
                AppScreen.MODE -> MainModeScreen(
                    onCustomer = { screen = AppScreen.CUSTOMER },
                    onRider = { screen = AppScreen.RIDER }
                )
                AppScreen.CUSTOMER -> CustomerScreen(
                    onServiceSelected = {
                        service = it
                        screen = AppScreen.SERVICE
                    },
                    onBack = { screen = AppScreen.MODE }
                )
                AppScreen.RIDER -> RiderScreen { screen = AppScreen.MODE }
                AppScreen.SERVICE -> ServiceScreen(
                    service = service,
                    city = city,
                    onCityChange = { city = it },
                    vehicle = vehicle,
                    onVehicleChange = { vehicle = it },
                    fare = fare,
                    onFareChange = { fare = it },
                    pickup = pickup,
                    onPickupChange = { pickup = it },
                    destination = destination,
                    onDestinationChange = { destination = it },
                    payment = payment,
                    onPaymentChange = { payment = it },
                    offeredFare = offeredFare,
                    onOfferedFareChange = { offeredFare = it },
                    itemDetails = itemDetails,
                    onItemDetailsChange = { itemDetails = it },
                    onContinue = { screen = AppScreen.BOOKING },
                    onBack = { screen = AppScreen.CUSTOMER }
                )
                AppScreen.BOOKING -> BookingScreen(
                    city = city,
                    service = service,
                    pickup = pickup,
                    destination = destination,
                    vehicle = vehicle,
                    fare = fare,
                    payment = payment,
                    offeredFare = offeredFare,
                    itemDetails = itemDetails,
                    onBack = { screen = AppScreen.SERVICE }
                )
            }
        }
    }
}

// Firebase Phone OTP login
@Composable
private fun LoginScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val auth = remember { FirebaseAuth.getInstance() }
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var otpSent by remember { mutableStateOf(false) }
    var authenticated by remember { mutableStateOf(auth.currentUser != null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var info by remember { mutableStateOf("") }

    fun signIn(credential: PhoneAuthCredential) {
        loading = true
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            loading = false
            if (task.isSuccessful) {
                authenticated = true
                otpSent = false
                verificationId = null
                error = ""
                info = "Mobile number verify ho gaya. Continue karein."
            } else {
                error = task.exception?.localizedMessage ?: "OTP verification fail ho gayi."
            }
        }
    }

    fun sendOtp() {
        val formatted = when {
            phone.length == 11 && phone.startsWith("03") -> "+92${phone.drop(1)}"
            phone.length == 12 && phone.startsWith("923") -> "+$phone"
            else -> ""
        }
        if (formatted.isBlank()) {
            error = "Valid Pakistani number likhein, misal: 03XXXXXXXXX."
            return
        }
        if (activity == null) {
            error = "OTP ke liye Activity available nahi."
            return
        }
        loading = true
        error = ""
        info = "OTP bheja ja raha hai..."
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signIn(credential)
            }
            override fun onVerificationFailed(exception: FirebaseException) {
                loading = false
                error = exception.localizedMessage ?: "OTP send nahi hua."
                info = ""
            }
            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                super.onCodeSent(id, token)
                loading = false
                verificationId = id
                otpSent = true
                info = "OTP SMS kar diya gaya hai."
            }
        }
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(formatted)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    PageColumn {
        Spacer(Modifier.height(28.dp))
        GullLogo()
        Spacer(Modifier.height(14.dp))
        Text("GullDrive", fontSize = 39.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        Text("Your Journey, Our Responsibility", textAlign = TextAlign.Center)
        Spacer(Modifier.height(28.dp))
        Text("Login / Register", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        if (authenticated) {
            Text("OTP login successful", color = Color(0xFF188548), fontWeight = FontWeight.Bold)
            PurpleButton("Continue to GullDrive", onContinue)
        } else {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter(Char::isDigit).take(12); error = "" },
                label = { Text("Mobile Number") },
                placeholder = { Text("03XXXXXXXXX") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            if (otpSent) {
                OutlinedTextField(
                    value = otp,
                    onValueChange = { otp = it.filter(Char::isDigit).take(6); error = "" },
                    label = { Text("6 digit OTP") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                PurpleButton("Verify OTP") {
                    val id = verificationId
                    if (otp.length != 6) error = "6 digit OTP enter karein."
                    else if (id.isNullOrBlank()) error = "OTP expire ho gaya. Dobara mangwayein."
                    else signIn(PhoneAuthProvider.getCredential(id, otp))
                }
                TextButton(onClick = { otpSent = false; otp = ""; verificationId = null; sendOtp() }) {
                    Text("Resend OTP")
                }
            } else {
                PurpleButton("Send OTP", ::sendOtp)
            }
        }
        if (loading) CircularProgressIndicator(color = GullPurple)
        if (info.isNotBlank()) Text(info, color = Color(0xFF188548), textAlign = TextAlign.Center)
        if (error.isNotBlank()) Text(error, color = Color.Red, textAlign = TextAlign.Center)
        Text(
            "Login ke liye Firebase Phone Authentication enabled hona zaroori hai.",
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GullLogo() {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = GullPurple,
        modifier = Modifier.size(108.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text("G", fontSize = 68.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PageColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .verticalScroll(rememberScrollState()).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun MainModeScreen(onCustomer: () -> Unit, onRider: () -> Unit) {
    PageColumn {
        Spacer(Modifier.height(32.dp))
        GullLogo()
        Text("GullDrive", fontSize = 39.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        Text("Your Journey, Our Responsibility", textAlign = TextAlign.Center)
        Spacer(Modifier.height(38.dp))
        ModeCard("🛍️  Customer Mode", "Ride, parcel, food aur grocery order karein", onCustomer)
        ModeCard("🛵  Rider Mode", "Rider registration aur verification", onRider)
    }
}

@Composable
private fun ModeCard(title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 9.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(title, color = GullPurple, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.DarkGray)
        }
    }
}

@Composable
private fun CustomerScreen(onServiceSelected: (String) -> Unit, onBack: () -> Unit) {
    PageColumn {
        Text("GullDrive", fontSize = 34.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text("Welcome, Customer!", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Choose Your Service")
        Spacer(Modifier.height(18.dp))
        listOf(
            "🚕  Passenger Ride",
            "📦  Parcel Delivery",
            "🍔  Food Delivery",
            "🛒  Grocery Delivery"
        ).forEach { label ->
            val serviceName = label.substringAfter("  ")
            ServiceCard(label) { onServiceSelected(serviceName) }
        }
        PurpleButton("Back to Main Screen", onBack)
    }
}

// Rider registration and document selection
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
    var loading by remember { mutableStateOf(false) }
    var faceVerified by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var cameraGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        cameraGranted = it
        message = if (it) "Camera permission mil gayi." else "Face verification ke liye camera permission zaroori hai."
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            when (imageTarget) {
                "CNIC_FRONT" -> cnicFront = true
                "CNIC_BACK" -> cnicBack = true
                "LICENSE_FRONT" -> licenseFront = true
                "LICENSE_BACK" -> licenseBack = true
            }
            message = "Image device par select hui hai; Firebase Storage upload abhi connected nahi."
        }
    }
    BackHandler(enabled = section != "MENU") { section = "MENU"; message = "" }

    PageColumn {
        Text("GullDrive", fontSize = 34.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        when (section) {
            "MENU" -> {
                GullLogo()
                Text("Rider Registration", fontSize = 26.sp, color = GullPurple, fontWeight = FontWeight.Bold)
                RiderMenuButton("CNIC Registration") { section = "CNIC"; message = "" }
                RiderMenuButton("Rider Registration") { section = "REGISTER"; message = "" }
                RiderMenuButton("License Registration") { section = "LICENSE"; message = "" }
                RiderMenuButton("Face Verification") { section = "FACE"; message = "" }
                PurpleButton("Back to Main Screen", onBack)
            }
            "CNIC" -> {
                Text("CNIC Registration", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(cnic, { cnic = it.filter(Char::isDigit).take(13) }, label = { Text("CNIC Number (13 digits)") }, modifier = Modifier.fillMaxWidth())
                DocumentPickerButton("Select CNIC Front Image", cnicFront) { imageTarget = "CNIC_FRONT"; picker.launch("image/*") }
                DocumentPickerButton("Select CNIC Back Image", cnicBack) { imageTarget = "CNIC_BACK"; picker.launch("image/*") }
                PurpleButton("Submit CNIC") {
                    message = when {
                        cnic.length != 13 -> "Valid 13 digit CNIC enter karein."
                        !cnicFront || !cnicBack -> "CNIC front aur back dono select karein."
                        else -> "CNIC abhi server par save nahi hua. Secure Storage upload connect karna baqi hai."
                    }
                }
            }
            "REGISTER" -> {
                Text("Rider Information", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(name, { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(phone, { phone = it.filter(Char::isDigit).take(11) }, label = { Text("Mobile Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(address, { address = it }, label = { Text("Complete Address") }, modifier = Modifier.fillMaxWidth())
                Text("Select Vehicle", fontWeight = FontWeight.Bold)
                listOf("Bike", "Car", "Rickshaw", "Van").forEach {
                    Row(Modifier.fillMaxWidth().clickable { vehicle = it }, verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(vehicle == it, { vehicle = it }); Text(it)
                    }
                }
                OutlinedTextField(vehicleNumber, { vehicleNumber = it }, label = { Text("Vehicle Registration Number") }, modifier = Modifier.fillMaxWidth())
                PurpleButton("Submit Rider Registration") {
                    val uid = auth.currentUser?.uid
                    when {
                        uid.isNullOrBlank() -> message = "Pehle mobile OTP se login karein."
                        name.isBlank() -> message = "Apna naam enter karein."
                        phone.length != 11 || !phone.startsWith("03") -> message = "Valid Pakistan mobile number enter karein."
                        address.isBlank() -> message = "Complete address enter karein."
                        vehicleNumber.isBlank() -> message = "Vehicle registration number enter karein."
                        else -> {
                            loading = true
                            val ref = db.collection("riders").document(uid)
                            ref.get().addOnSuccessListener { snapshot ->
                                val data = hashMapOf<String, Any>(
                                    "uid" to uid, "name" to name.trim(), "phone" to phone,
                                    "address" to address.trim(), "vehicleType" to vehicle,
                                    "vehicleNumber" to vehicleNumber.trim(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                                if (!snapshot.exists()) {
                                    data["approvalStatus"] = "pending"
                                    data["createdAt"] = FieldValue.serverTimestamp()
                                }
                                ref.set(data, SetOptions.merge())
                                    .addOnSuccessListener {
                                        loading = false
                                        message = if (snapshot.exists()) "Rider details update ho gayi. Existing approval status change nahi hua."
                                        else "Registration submit ho gayi. Status PENDING hai; admin approval ke baad hi rides accept kar sakenge."
                                    }
                                    .addOnFailureListener { e -> loading = false; message = "Save failed: ${e.localizedMessage ?: "Unknown error"}" }
                            }.addOnFailureListener { e -> loading = false; message = "Firebase error: ${e.localizedMessage ?: "Unknown error"}" }
                        }
                    }
                }
                if (loading) CircularProgressIndicator(color = GullPurple)
            }
            "LICENSE" -> {
                Text("Driving License Registration", fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                OutlinedTextField(license, { license = it }, label = { Text("Driving License Number") }, modifier = Modifier.fillMaxWidth())
                DocumentPickerButton("Select License Front Image", licenseFront) { imageTarget = "LICENSE_FRONT"; picker.launch("image/*") }
                DocumentPickerButton("Select License Back Image", licenseBack) { imageTarget = "LICENSE_BACK"; picker.launch("image/*") }
                PurpleButton("Submit Driving License") {
                    message = when {
                        license.isBlank() -> "License number enter karein."
                        !licenseFront || !licenseBack -> "License front aur back dono select karein."
                        else -> "License abhi server par save nahi hua. Secure Storage upload connect karna baqi hai."
                    }
                }
            }
            "FACE" -> {
                Text("Live Face Verification", fontSize = 24.sp, color = GullPurple, fontWeight = FontWeight.Bold)
                if (faceVerified) {
                    Text("On-device face movement check completed.", color = Color(0xFF188548), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    Text("Yeh server identity verification nahi. Admin approval abhi bhi zaroori hai.", color = Color.Gray, textAlign = TextAlign.Center)
                    PurpleButton("Back to Rider Menu") { section = "MENU"; message = "" }
                } else {
                    Text("Camera ke samne apna chehra rakhein.", textAlign = TextAlign.Center)
                    if (!cameraGranted) {
                        PurpleButton("Allow Camera and Start") { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
                    } else {
                        CameraFaceVerification(
                            onStatus = { message = it },
                            onVerified = { faceVerified = true; message = "On-device movement check complete." }
                        )
                    }
                    Text("Steps: Blink, turn left, then turn right.", color = GullPurple, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            }
        }
        if (message.isNotBlank() && !(section == "FACE" && faceVerified)) {
            Spacer(Modifier.height(10.dp))
            Text(message, color = GullPurple, textAlign = TextAlign.Center)
        }
        if (section != "MENU" && !(section == "FACE" && faceVerified)) {
            PurpleButton("Back to Rider Menu") { section = "MENU"; message = "" }
        }
    }
}

private class FaceLivenessTracker {
    private var step = 0
    private var eyesClosed = false
    @Synchronized fun process(face: Face): String {
        val left = face.leftEyeOpenProbability
        val right = face.rightEyeOpenProbability
        val yaw = face.headEulerAngleY
        return when (step) {
            0 -> {
                if (left != null && right != null) {
                    if (left < 0.35f && right < 0.35f) eyesClosed = true
                    if (eyesClosed && left > 0.65f && right > 0.65f) {
                        step = 1
                        "Blink successful. Ab LEFT dekhein."
                    } else "Dono aankhein blink karein."
                } else "Face ko camera ke samne rakhein."
            }
            1 -> if (yaw > 18f) { step = 2; "Left movement detected. Ab RIGHT dekhein." } else "Sar LEFT ghumayein."
            2 -> if (yaw < -18f) { step = 3; "Movement complete." } else "Sar RIGHT ghumayein."
            else -> "Verification completed."
        }
    }
    @Synchronized fun isComplete() = step >= 3
}

@Composable
private fun CameraFaceVerification(onStatus: (String) -> Unit, onVerified: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val tracker = remember { FaceLivenessTracker() }
    val detector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setMinFaceSize(0.15f).build()
        )
    }
    val completed = remember { AtomicBoolean(false) }
    DisposableEffect(lifecycleOwner, previewView) {
        var provider: ProcessCameraProvider? = null
        var disposed = false
        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            if (disposed) return@addListener
            try {
                val cameraProvider = future.get()
                provider = cameraProvider
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                analysis.setAnalyzer(executor) { proxy ->
                    val mediaImage = proxy.image
                    if (mediaImage == null) {
                        proxy.close()
                    } else {
                        val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                        detector.process(image)
                            .addOnSuccessListener { faces ->
                                if (!completed.get()) {
                                    when {
                                        faces.isEmpty() -> onStatus("Face detect nahi hua. Camera ki taraf dekhein.")
                                        faces.size > 1 -> onStatus("Frame mein sirf aik shakhs ho.")
                                        else -> {
                                            onStatus(tracker.process(faces[0]))
                                            if (tracker.isComplete() && completed.compareAndSet(false, true)) onVerified()
                                        }
                                    }
                                }
                            }
                            .addOnFailureListener { onStatus("Face detection fail. Dobara try karein.") }
                            .addOnCompleteListener { proxy.close() }
                    }
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
                onStatus("Camera connected. Blink karein.")
            } catch (e: Exception) {
                onStatus("Camera start nahi hua: ${e.localizedMessage ?: "Unknown error"}")
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            disposed = true
            provider?.unbindAll()
            executor.shutdown()
            detector.close()
        }
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxWidth().height(330.dp))
        Text("Apna chehra camera frame ke andar rakhein.", color = GullPurple, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
private fun RiderMenuButton(title: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 7.dp).clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(19.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = GullPurple, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("›", color = GullPurple, fontSize = 28.sp)
        }
    }
}

@Composable
private fun DocumentPickerButton(title: String, selected: Boolean, onClick: () -> Unit) {
    PurpleButton(if (selected) "$title ✓" else title, onClick)
}

// Booking details and Firestore order creation
@Composable
private fun ServiceScreen(
    service: String,
    city: String,
    onCityChange: (String) -> Unit,
    vehicle: String,
    onVehicleChange: (String) -> Unit,
    fare: String,
    onFareChange: (String) -> Unit,
    pickup: String,
    onPickupChange: (String) -> Unit,
    destination: String,
    onDestinationChange: (String) -> Unit,
    payment: String,
    onPaymentChange: (String) -> Unit,
    offeredFare: String,
    onOfferedFareChange: (String) -> Unit,
    itemDetails: String,
    onItemDetailsChange: (String) -> Unit,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    var error by remember { mutableStateOf("") }
    PageColumn {
        Text("GullDrive", fontSize = 34.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        Text(service, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Select City", fontWeight = FontWeight.Bold)
        listOf("Rawalpindi", "Islamabad").forEach {
            Row(Modifier.fillMaxWidth().clickable { onCityChange(it) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(city == it, { onCityChange(it) })
                Text(it)
            }
        }
        OutlinedTextField(pickup, onPickupChange, label = { Text("Pickup Location") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(destination, onDestinationChange, label = { Text("Destination / Delivery Address") }, modifier = Modifier.fillMaxWidth())
        if (service == "Passenger Ride") {
            Text("Select Vehicle", fontWeight = FontWeight.Bold)
            listOf("🏍️ Bike", "🚗 Car", "🛺 Rickshaw", "🚐 Van").forEach { item ->
                val type = item.substringAfter(" ")
                Row(Modifier.fillMaxWidth().clickable { onVehicleChange(type) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(vehicle == type, { onVehicleChange(type) })
                    Text(item)
                }
            }
            Text("Fare Option", fontWeight = FontWeight.Bold)
            listOf("Fixed Fare", "Negotiate Fare").forEach {
                Row(Modifier.fillMaxWidth().clickable { onFareChange(it) }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(fare == it, { onFareChange(it) })
                    Text(it)
                }
            }
            if (fare == "Negotiate Fare") {
                OutlinedTextField(
                    offeredFare, onOfferedFareChange,
                    label = { Text("Your offer (PKR)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            OutlinedTextField(
                itemDetails, onItemDetailsChange,
                label = { Text("Merchant / items / order details") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
        }
        Text("Payment Method", fontWeight = FontWeight.Bold)
        listOf("Cash", "Online").forEach {
            Row(Modifier.fillMaxWidth().clickable { onPaymentChange(it) }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(payment == it, { onPaymentChange(it) })
                Text(it)
            }
        }
        PurpleButton("Continue to Booking Details") {
            when {
                pickup.isBlank() -> error = "Pickup location enter karein."
                destination.isBlank() -> error = "Destination/address enter karein."
                service == "Passenger Ride" && fare == "Negotiate Fare" && (offeredFare.toDoubleOrNull() == null || offeredFare.toDoubleOrNull()!! <= 0.0) ->
                    error = "Apni valid fare offer PKR mein enter karein."
                service != "Passenger Ride" && itemDetails.isBlank() ->
                    error = "Merchant ya order items ki details enter karein."
                else -> { error = ""; onContinue() }
            }
        }
        if (error.isNotBlank()) Text(error, color = Color.Red, textAlign = TextAlign.Center)
        PurpleButton("Back to Services", onBack)
    }
}

@Composable
private fun BookingScreen(
    city: String,
    service: String,
    pickup: String,
    destination: String,
    vehicle: String,
    fare: String,
    payment: String,
    offeredFare: String,
    itemDetails: String,
    onBack: () -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    PageColumn {
        GullLogo()
        Text("Booking Details", fontSize = 27.sp, color = GullPurple, fontWeight = FontWeight.Bold)
        BookingDetail("City", city)
        BookingDetail("Service", service)
        BookingDetail("Pickup", pickup)
        BookingDetail("Destination", destination)
        if (service == "Passenger Ride") {
            BookingDetail("Vehicle", vehicle)
            BookingDetail("Fare Option", fare)
            if (fare == "Negotiate Fare") BookingDetail("Your Offer", "PKR $offeredFare")
        } else {
            BookingDetail("Order Details", itemDetails)
        }
        BookingDetail("Payment", payment)
        Text(
            "Tax aur company commission abhi calculate nahi kiye ja rahe. Admin dashboard ki approved tax settings/backend connect karna baqi hai.",
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        if (submitted) {
            Text("Order Firebase mein submit ho gaya.", color = Color(0xFF188548), fontWeight = FontWeight.Bold)
        } else {
            PurpleButton(if (loading) "Submitting..." else "Submit Booking") {
                val uid = auth.currentUser?.uid
                if (uid.isNullOrBlank()) {
                    message = "Pehle mobile OTP se login karein."
                } else if (!loading) {
                    loading = true
                    message = "Booking submit ho rahi hai..."
                    val order = hashMapOf<String, Any>(
                        "customerId" to uid,
                        "city" to city,
                        "serviceType" to service,
                        "pickupAddress" to pickup.trim(),
                        "destinationAddress" to destination.trim(),
                        "paymentMethod" to payment,
                        "status" to "Pending",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    if (service == "Passenger Ride") {
                        order["vehicleType"] = vehicle
                        order["fareOption"] = fare
                        if (fare == "Negotiate Fare") order["customerOffer"] = offeredFare.toDouble()
                    } else {
                        order["orderDetails"] = itemDetails.trim()
                    }
                    db.collection("orders").add(order)
                        .addOnSuccessListener {
                            loading = false
                            submitted = true
                            message = "Order submit ho gaya. Abhi rider matching/payment processing backend connected nahi."
                        }
                        .addOnFailureListener { e ->
                            loading = false
                            message = "Booking save nahi hui: ${e.localizedMessage ?: "Firestore error"}"
                        }
                }
            }
        }
        if (loading) CircularProgressIndicator(color = GullPurple)
        if (message.isNotBlank()) Text(message, color = if (submitted) Color(0xFF188548) else GullPurple, textAlign = TextAlign.Center)
        PurpleButton(if (submitted) "Back to Services" else "Back to Edit Details", onBack)
    }
}

@Composable
private fun BookingDetail(label: String, value: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Text(label, color = Color.Gray, fontSize = 13.sp)
            Text(value, color = GullPurple, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}

@Composable
private fun ServiceCard(title: String, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 7.dp).clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(78.dp).padding(horizontal = 20.dp), contentAlignment = Alignment.CenterStart) {
            Text(title, color = GullPurple, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
    }
}

@Composable
private fun PurpleButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp).height(56.dp),
        shape = RoundedCornerShape(40.dp),
        colors = ButtonDefaults.buttonColors(containerColor = GullPurple, contentColor = Color.White)
    ) {
        Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
