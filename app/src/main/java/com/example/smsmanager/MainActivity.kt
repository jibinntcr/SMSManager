package com.example.smsmanager // Corrected to match your project path

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.telephony.SmsManager
import android.telephony.TelephonyManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
// Ensure this import matches your project name exactly
import com.example.smsmanager.ui.theme.SMSManagerTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState

// BITS Pilani Inspired Colors
val BitsBlue = Color(0xFF003366)
val BitsGold = Color(0xFFFFCC00)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Updated to use the correct theme for this project
            SMSManagerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = { Header() },
                    bottomBar = { Footer() }
                ) { innerPadding ->
                    TelephonyApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Header() {
    CenterAlignedTopAppBar(
        title = { Text("SDPD CS 14", color = Color.White, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BitsBlue)
    )
}

@Composable
fun Footer() {
    BottomAppBar(containerColor = BitsBlue, contentColor = Color.White) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Powered By SDPD Faculty Team", fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TelephonyApp(modifier: Modifier = Modifier) {
    val permissionState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.SEND_SMS
        )
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (permissionState.allPermissionsGranted) {
            TelephonyDetailsCard()
            Spacer(modifier = Modifier.height(16.dp))
            SmsSendCard()
            Spacer(modifier = Modifier.height(16.dp))
            EducationalCard()
        } else {
            Button(
                onClick = { permissionState.launchMultiplePermissionRequest() },
                colors = ButtonDefaults.buttonColors(containerColor = BitsBlue)
            ) {
                Text("Grant Permissions", color = BitsGold)
            }
        }
    }
}

@Composable
fun TelephonyDetailsCard() {
    val context = LocalContext.current
    val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    val networkCountry = tm.networkCountryIso.uppercase()
    val simCountry = tm.simCountryIso.uppercase()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Network Status", color = BitsBlue, fontWeight = FontWeight.Bold)
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = BitsGold)
            Text("Network Country: $networkCountry", color = BitsBlue)
            Text("SIM Country: $simCountry", color = BitsBlue)
        }
    }
}

@Composable
fun SmsSendCard() {
    val context = LocalContext.current
    var phoneNumber by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Hello from BITS Pilani!") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Send SMS", color = BitsBlue, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = phoneNumber, onValueChange = { phoneNumber = it }, label = { Text("Phone") })
            OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") })

            Button(
                onClick = {
                    val smsManager: SmsManager = context.getSystemService(SmsManager::class.java)
                    smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                    Toast.makeText(context, "SMS Transmitted!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BitsBlue)
            ) {
                Text("SEND SMS", color = BitsGold)
            }
        }
    }
}

@Composable
fun EducationalCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BitsBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Educational Insight", color = BitsGold, fontWeight = FontWeight.Bold)
            Text(
                "Telephony in Android follows a layered system: Applications -> Framework -> RIL -> Hardware. " +
                        "The Framework Services layer validates permissions before allowing hardware access.",
                color = Color.White, fontSize = 12.sp
            )
        }
    }
}