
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
    MODE,
    CUSTOMER,
    RIDER,
    SERVICE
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
        mutableStateOf(AppScreen.MODE)
    }

    var selectedService by remember {
        mutableStateOf("")
    }

    BackHandler(
        enabled = currentScreen != AppScreen.MODE
    ) {
        currentScreen = when (currentScreen) {
            AppScreen.SERVICE -> AppScreen.CUSTOMER
            AppScreen.CUSTOMER,
            AppScreen.RIDER -> AppScreen.MODE
            AppScreen.MODE -> AppScreen.MODE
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
                        onServiceSelected = { service ->
                            selectedService = service
                            currentScreen = AppScreen.SERVICE
                        },
                        onBack = {
                            currentScreen = AppScreen.MODE
                        }
                    )
                }

                AppScreen.RIDER -> {
                    RiderScreen(
                        onBack = {
                            currentScreen = AppScreen.MODE
                        }
                    )
                }

                AppScreen.SERVICE -> {
                    ServiceScreen(
                        service = selectedService,
                        onBack = {
                            currentScreen = AppScreen.CUSTOMER
                        }
                    )
                }
            }
        }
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
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = GullPurple,
            modifier = Modifier.size(130.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "G",
                    fontSize = 76.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "GullDrive",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Your Journey, Our Responsibility",
            fontSize = 17.sp,
            textAlign = TextAlign.Center,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(75.dp))

        PurpleButton(
            text = "Customer Mode",
            onClick = onCustomer
        )

        Spacer(modifier = Modifier.height(20.dp))

        PurpleButton(
            text = "Rider Mode",
            onClick = onRider
        )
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
            .padding(horizontal = 24.dp)
            .padding(top = 45.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "GullDrive",
            fontSize = 38.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Welcome, Customer!",
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Choose your service",
            fontSize = 21.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(65.dp))

        ServiceCard(
            title = "Passenger Ride",
            onClick = { onServiceSelected("Passenger Ride") }
        )

        ServiceCard(
            title = "Parcel Delivery",
            onClick = { onServiceSelected("Parcel Delivery") }
        )

        ServiceCard(
            title = "Food Delivery",
            onClick = { onServiceSelected("Food Delivery") }
        )

        ServiceCard(
            title = "Grocery Delivery",
            onClick = { onServiceSelected("Grocery Delivery") }
        )

        Spacer(modifier = Modifier.height(35.dp))

        PurpleButton(
            text = "Back to Main Screen",
            onClick = onBack
        )
    }
}

@Composable
fun RiderScreen(
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 40.dp, bottom = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "GullDrive",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple
        )

        Spacer(modifier = Modifier.height(55.dp))

        Text(
            text = "Welcome, Rider!",
            fontSize = 29.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Your Rider Mode is selected.",
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Rider registration, document verification and trip management will be available here.",
            fontSize = 17.sp,
            color = Color.DarkGray,
            textAlign = TextAlign.Center,
            lineHeight = 27.sp
        )

        Spacer(modifier = Modifier.height(65.dp))

        PurpleButton(
            text = "Back to Main Screen",
            onClick = onBack
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun ServiceScreen(
    service: String,
    onBack: () -> Unit
) {
    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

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
            text = "GullDrive",
            fontSize = 36.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(35.dp))

        Text(
            text = service,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold,
            color = GullPurple,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(35.dp))

        OutlinedTextField(
            value = pickup,
            onValueChange = { pickup = it },
            label = { Text("Pickup Location") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text("Destination / Delivery Address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(30.dp))

        PurpleButton(
            text = "Continue",
            onClick = {
                message = if (
                    pickup.isBlank() || destination.isBlank()
                ) {
                    "Please enter both locations."
                } else {
                    "Details entered successfully. Booking system will be connected next."
                }
            }
        )

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = message,
                color = GullPurple,
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(35.dp))

        PurpleButton(
            text = "Back to Services",
            onClick = onBack
        )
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
            .padding(bottom = 20.dp)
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
                .height(105.dp)
                .padding(horizontal = 25.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = title,
                fontSize = 22.sp,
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
            .height(70.dp),
        shape = RoundedCornerShape(50.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = GullPurple,
            contentColor = Color.White
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
