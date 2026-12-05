
@Composable
fun RiderScreen(onBack: () -> Unit) {

    var section by remember { mutableStateOf("MENU") }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var vehicle by remember { mutableStateOf("Bike") }
    var vehicleNumber by remember { mutableStateOf("") }
    var cnicNumber by remember { mutableStateOf("") }
    var licenseNumber by remember { mutableStateOf("") }

    var cnicFront by remember { mutableStateOf("") }
    var cnicBack by remember { mutableStateOf("") }
    var licenseFront by remember { mutableStateOf("") }
    var licenseBack by remember { mutableStateOf("") }

    var imageTarget by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            when (imageTarget) {
                "CNIC_FRONT" -> cnicFront = uri.toString()
                "CNIC_BACK" -> cnicBack = uri.toString()
                "LICENSE_FRONT" -> licenseFront = uri.toString()
                "LICENSE_BACK" -> licenseBack = uri.toString()
            }
            message = "Image selected successfully."
        }
    }

    BackHandler(enabled = section != "MENU") {
        section = "MENU"
        message = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            "GullDrive",
            fontSize = 35.sp,
            color = GullPurple,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))

        when (section) {

            "MENU" -> {

                GullLogo()

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Rider Registration",
                    fontSize = 27.sp,
                    color = GullPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(25.dp))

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

                Spacer(modifier = Modifier.height(25.dp))

                PurpleButton("Back to Main Screen", onBack)
            }

            "CNIC" -> {

                Text(
                    "CNIC Registration",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = GullPurple
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = cnicNumber,
                    onValueChange = {
                        cnicNumber = it.filter { c -> c.isDigit() }.take(13)
                    },
                    label = { Text("CNIC Number (13 digits)") },
                    placeholder = { Text("3520212345671") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                DocumentPickerButton(
                    "Select CNIC Front Image",
                    cnicFront.isNotEmpty()
                ) {
                    imageTarget = "CNIC_FRONT"
                    imagePicker.launch("image/*")
                }

                DocumentPickerButton(
                    "Select CNIC Back Image",
                    cnicBack.isNotEmpty()
                ) {
                    imageTarget = "CNIC_BACK"
                    imagePicker.launch("image/*")
                }

                Spacer(modifier = Modifier.height(20.dp))

                PurpleButton("Submit CNIC", {
                    message = when {
                        cnicNumber.length != 13 ->
                            "Please enter a valid 13 digit CNIC."
                        cnicFront.isEmpty() || cnicBack.isEmpty() ->
                            "Please select both CNIC images."
                        else ->
                            "CNIC information completed. Backend upload is pending."
                    }
                })
            }

            "REGISTER" -> {

                Text(
                    "Rider Information",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = GullPurple
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it.filter { c -> c.isDigit() }.take(11)
                    },
                    label = { Text("Mobile Number") },
                    placeholder = { Text("03XXXXXXXXX") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Complete Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Select Vehicle",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                listOf("Bike", "Car", "Rickshaw", "Van").forEach {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { vehicle = it },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = vehicle == it,
                            onClick = { vehicle = it }
                        )
                        Text(it, fontSize = 17.sp)
                    }
                }

                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it },
                    label = { Text("Vehicle Registration Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                PurpleButton("Submit Rider Registration", {
                    message = when {
                        name.isBlank() ->
                            "Please enter your name."
                        phone.length != 11 || !phone.startsWith("03") ->
                            "Please enter a valid mobile number."
                        address.isBlank() ->
                            "Please enter your address."
                        vehicleNumber.isBlank() ->
                            "Please enter vehicle number."
                        else ->
                            "Rider details completed. Backend registration is pending."
                    }
                })
            }

            "LICENSE" -> {

                Text(
                    "Driving License Registration",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = GullPurple,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it },
                    label = { Text("Driving License Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                DocumentPickerButton(
                    "Select License Front Image",
                    licenseFront.isNotEmpty()
                ) {
                    imageTarget = "LICENSE_FRONT"
                    imagePicker.launch("image/*")
                }

                DocumentPickerButton(
                    "Select License Back Image",
                    licenseBack.isNotEmpty()
                ) {
                    imageTarget = "LICENSE_BACK"
                    imagePicker.launch("image/*")
                }

                Spacer(modifier = Modifier.height(20.dp))

                PurpleButton("Submit Driving License", {
                    message = when {
                        licenseNumber.isBlank() ->
                            "Please enter license number."
                        licenseFront.isEmpty() || licenseBack.isEmpty() ->
                            "Please select both license images."
                        else ->
                            "License information completed. Backend upload is pending."
                    }
                })
            }

            "FACE" -> {

                Text(
                    "Face Verification",
                    fontSize = 27.sp,
                    color = GullPurple,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(25.dp))

                GullLogo()

                Spacer(modifier = Modifier.height(25.dp))

                Text(
                    "Live face verification will check the rider's identity using the camera and liveness detection.",
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )

                Spacer(modifier = Modifier.height(25.dp))

                PurpleButton("Face Verification Setup", {
                    message = "Camera and liveness verification integration is pending."
                })
            }
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                message,
                color = if (
                    message.contains("pending") ||
                    message.contains("completed")
                ) GullPurple else Color.Red,
                textAlign = TextAlign.Center,
                fontSize = 15.sp
            )
        }

        if (section != "MENU") {
            Spacer(modifier = Modifier.height(25.dp))

            PurpleButton("Back to Rider Menu") {
                section = "MENU"
                message = ""
            }
        }
    }
}

@Composable
fun RiderMenuButton(
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 15.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                fontSize = 18.sp,
                color = GullPurple,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Text(
                "›",
                fontSize = 30.sp,
                color = GullPurple
            )
        }
    }
}

@Composable
fun DocumentPickerButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    PurpleButton(
        if (selected) "$title ✓" else title,
        onClick
    )

    Spacer(modifier = Modifier.height(12.dp))
}
