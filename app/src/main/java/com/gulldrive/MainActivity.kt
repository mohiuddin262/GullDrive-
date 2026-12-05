
package com.gulldrive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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

private val GullPurple = Color(0xFF6B4DA3)
private val GullBackground = Color(0xFFFFFBFE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                GullDriveApp()
            }
        }
    }
}

private enum class AppScreen {
    WELCOME,
    CUSTOMER,
    RIDER
}

@Composable
fun GullDriveApp() {

    var currentScreen by remember {
        mutableStateOf(AppScreen.WELCOME)
    }

    BackHandler(
        enabled = currentScreen != AppScreen.WELCOME
    ) {
        currentScreen = AppScreen.WELCOME
    }

    when (currentScreen) {

        AppScreen.WELCOME -> {
            WelcomeScreen(
                onCustomerClick = {
                    currentScreen = AppScreen.CUSTOMER
                },
                onRiderClick = {
                    currentScreen = AppScreen.RIDER
                }
            )
        }

        AppScreen.CUSTOMER -> {
            CustomerScreen(
                onBack = {
                    currentScreen = AppScreen.WELCOME
                }
            )
        }

        AppScreen.RIDER -> {
            RiderScreen(
                onBack = {
                    currentScreen = AppScreen.WELCOME
                }
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onCustomerClick: () -> Unit,
    onRiderClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GullBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Surface(
                modifier = Modifier.size(90.dp),
                shape = CircleShape,
                color = GullPurple
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        color = Color.White,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "GullDrive",
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                color = GullPurple
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Your Journey, Our Responsibility",
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(65.dp))

            Button(
                onClick = onCustomerClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GullPurple
                )
            ) {
                Text(
                    text = "Customer Mode",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = onRiderClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GullPurple
                )
            ) {
                Text(
                    text = "Rider Mode",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CustomerScreen(onBack: () -> Unit) {

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GullBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(35.dp))

            Text(
                text = "GullDrive",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = GullPurple
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Welcome, Customer!",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Choose your service",
                fontSize = 17.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(35.dp))

            ServiceItem("Passenger Ride")
            ServiceItem("Parcel Delivery")
            ServiceItem("Food Delivery")
            ServiceItem("Grocery Delivery")

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GullPurple
                )
            ) {
                Text("Back to Main Screen")
            }
        }
    }
}

@Composable
fun RiderScreen(onBack: () -> Unit) {

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = GullBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "GullDrive",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = GullPurple
            )

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Welcome, Rider!",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Your Rider Mode is selected.",
                fontSize = 17.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Rider registration, document verification and trip management will be available here.",
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.height(45.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GullPurple
                )
            ) {
                Text("Back to Main Screen")
            }
        }
    }
}

@Composable
fun ServiceItem(serviceName: String) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Text(
            text = serviceName,
            modifier = Modifier.padding(20.dp),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = GullPurple
        )
    }
}
