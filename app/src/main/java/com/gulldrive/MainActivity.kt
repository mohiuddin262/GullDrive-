
package com.gulldrive.customer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GullPurple = Color(0xFF684BA0)
private val GullBackground = Color(0xFFFFFBFF)

enum class AppScreen {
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

    var currentScreen by remember {
        mutableStateOf(AppScreen.LOGIN)
    }

    var selectedService by remember { mutableStateOf("") }
    var selectedVehicle by remember { mutableStateOf("Bike") }
    var selectedFare by remember { mutableStateOf("Fixed Fare") }

    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }

    BackHandler(enabled = currentScreen != AppScreen.LOGIN) {
        currentScreen = when (currentScreen) {
            AppScreen.MODE -> AppScreen.LOGIN
            AppScreen.CUSTOMER,
            AppScreen.RIDER -> AppScreen.MODE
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
            modifier = Modifier.fillMaxSize(),
            color = GullBackground
        ) {
            when (currentScreen) {

                AppScreen.LOGIN -> {
                    LoginScreen {
                        currentScreen = AppScreen.MODE
                    }
                }

                AppScreen.MODE -> {
                    MainModeScreen(
                        onCustomer = {
                            currentScreen = AppScreen.CUSTOMER
                        },
                        onRider = {
                            currentScreen = AppScreen.RIDER
                        }
                    )
                }

                AppScreen.CUSTOMER -> {
                    CustomerScreen(
                        onServiceSelected = {
                            selectedService = it
                            currentScreen = AppScreen.SERVICE
                        },
                        onBack = {
                            currentScreen = AppScreen.MODE
                        }
                    )
                }

                AppScreen.RIDER -> {
                    RiderScreen {
                        currentScreen = AppScreen.MODE
                    }
                }

                AppScreen.SERVICE -> {
                    ServiceScreen(
                        service = selectedService,
                        vehicle = selectedVehicle,
                        onVehicleChange = {
                            selectedVehicle = it
                        },
                        fare = selectedFare,
                        onFareChange = {
                            selectedFare = it
                        },
                        pickup = pickup,
                        onPickupChange = {
                            pickup = it
                        },
                        destination = destination,
                        onDestinationChange = {
                            destination = it
                        },
                        onContinue = {
                            currentScreen = AppScreen.BOOKING
                        },
                        onBack = {
                            currentScreen = AppScreen.CUSTOMER
                        }
                    )
                }

                AppScreen.BOOKING -> {
                    BookingScreen(
                        service = selectedService,
                        pickup = pickup,
                        destination = destination,
                        vehicle = selectedVehicle,
                        fare = selectedFare,
                        onBack = {
                            currentScreen = AppScreen.SERVICE
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun GullLogo() {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = GullPurple,
        modifier = Modifier.size(115.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "G",
                fontSize = 70.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LoginScreen(
    onContinue: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GullLogo()

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "GullDrive",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple
        )

        Text(
            text = "Your Journey, Our Responsibility",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(45.dp))

        Text(
            text = "Login / Register",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = {
                phone = it.filter { c -> c.isDigit() }.take(11)
                message = ""
            },
            label = { Text("Mobile Number") },
            placeholder = { Text("03XXXXXXXXX") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(25.dp))

        PurpleButton(
            text = "Continue",
            onClick = {
                if (phone.length == 11 && phone.startsWith("03")) {
                    onContinue()
                } else {
                    message = "Please enter a valid mobile number."
                }
            }
        )

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(15.dp))
            Text(message, color = Color.Red)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "OTP verification will be connected with the backend.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MainModeScreen(
    onCustomer: () -> Unit,
    onRider: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GullLogo()

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "GullDrive",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Your Journey, Our Responsibility",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(65.dp))

        PurpleButton("Customer Mode", onCustomer)

        Spacer(modifier = Modifier.height(20.dp))

        PurpleButton("Rider Mode", onRider)
    }
}

@Composable
fun CustomerScreen(
    onServiceSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "GullDrive",
            fontSize = 38.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "Welcome, Customer!",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text("Choose Your Service", fontSize = 21.sp)

        Spacer(modifier = Modifier.height(35.dp))

        ServiceCard("Passenger Ride") {
            onServiceSelected("Passenger Ride")
        }

        ServiceCard("Parcel Delivery") {
            onServiceSelected("Parcel Delivery")
        }

        ServiceCard("Food Delivery") {
            onServiceSelected("Food Delivery")
        }

        ServiceCard("Grocery Delivery") {
            onServiceSelected("Grocery Delivery")
        }

        Spacer(modifier = Modifier.height(25.dp))

        PurpleButton("Back to Main Screen", onBack)
    }
}

@Composable
fun RiderScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GullLogo()

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "Rider Mode",
            fontSize = 32.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            "Welcome, Rider!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Rider registration, CNIC verification, driving licence verification and face verification will be connected here.",
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            lineHeight = 27.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        PurpleButton("Back to Main Screen", onBack)
    }
}

@Composable
fun ServiceScreen(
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
    var message by remember { mutableStateOf("") }

    val isRide = service == "Passenger Ride"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "GullDrive",
            fontSize = 36.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            service,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = pickup,
            onValueChange = onPickupChange,
            label = { Text("Pickup Location") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = destination,
            onValueChange = onDestinationChange,
            label = { Text("Destination / Delivery Address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        if (isRide) {
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "Select Vehicle",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            listOf("Bike", "Car", "Rickshaw", "Van").forEach {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVehicleChange(it) }
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = vehicle == it,
                        onClick = { onVehicleChange(it) }
                    )
                    Text(it, fontSize = 17.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Select Fare Option",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            listOf("Fixed Fare", "Negotiate Fare").forEach {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onFareChange(it) }
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = fare == it,
                        onClick = { onFareChange(it) }
                    )
                    Text(it, fontSize = 17.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        PurpleButton(
            "Continue",
            onClick = {
                if (pickup.isBlank() || destination.isBlank()) {
                    message = "Please enter both locations."
                } else {
                    message = ""
                    onContinue()
                }
            }
        )

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(15.dp))
            Text(
                message,
                color = Color.Red,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(25.dp))

        PurpleButton("Back to Services", onBack)
    }
}

@Composable
fun BookingScreen(
    service: String,
    pickup: String,
    destination: String,
    vehicle: String,
    fare: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GullLogo()

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            "Booking Details",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple
        )

        Spacer(modifier = Modifier.height(30.dp))

        BookingDetail("Service", service)
        BookingDetail("Pickup", pickup)
        BookingDetail("Destination", destination)

        if (service == "Passenger Ride") {
            BookingDetail("Vehicle", vehicle)
            BookingDetail("Fare Option", fare)
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            "Your details are ready. Actual booking and rider matching will be connected with the backend.",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            lineHeight = 25.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        PurpleButton("Back to Edit Details", onBack)
    }
}

@Composable
fun BookingDetail(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(15.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                label,
                fontSize = 14.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                value,
                fontSize = 18.sp,
                color = GullPurple,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ServiceCard(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
                .padding(horizontal = 25.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                title,
                fontSize = 21.sp,
                color = GullPurple,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun PurpleButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GullPurple,
            contentColor = Color.White
        )
    ) {
        Text(
            text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
