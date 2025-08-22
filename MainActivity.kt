// MainActivity.kt
package com.example.myasss

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.core.net.toUri

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ElectricityBillApp()
        }
    }
}

@Composable
fun ElectricityBillApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "input") {
        composable("input") { InputScreen(navController) }
        composable("result/{name}/{account}/{usage}/{bill}") { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name") ?: ""
            val account = backStackEntry.arguments?.getString("account") ?: ""
            val usage = backStackEntry.arguments?.getString("usage") ?: "0"
            val bill = backStackEntry.arguments?.getString("bill") ?: "0.00"
            ResultScreen(navController, name, account, usage, bill)
        }
    }
}

@Composable
fun CompanyLogo(){

    Image(

        painter = painterResource(id = R.drawable.logo),
        contentDescription = "App Logo",
        modifier = Modifier.height(150.dp).width(120.dp)

    )

}



@Composable
fun InputScreen(navController: NavHostController) {
    var name by remember { mutableStateOf("") }
    var account by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var selectedUsage by remember { mutableStateOf("Select Usage (kWh)") }
    val usageOptions = listOf("100", "250", "450", "700")

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        CompanyLogo()

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Customer Name") })
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = account, onValueChange = { account = it }, label = { Text("Account Number") })
        Spacer(modifier = Modifier.height(8.dp))

        Box {
            Button(onClick = { expanded = true }) {
                Text(selectedUsage)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                usageOptions.forEach { usage ->
                    DropdownMenuItem(
                        text = { Text(usage) },
                        onClick = {
                            selectedUsage = usage
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (name.isNotEmpty() && account.isNotEmpty() && selectedUsage != "Select Usage (kWh)") {
                    val usageInt = selectedUsage.toInt()
                    val bill = calculateBill(usageInt)
                    navController.navigate("result/$name/$account/$selectedUsage/$bill")
                }
            }
        ) {
            Text("Calculate Bill")
        }
    }
}

private fun NavHostController.navigate(string: String) {}

fun calculateBill(usage: Int): String {
    var bill = 0.0
    var remaining = usage

    if (remaining > 0) {
        val block = minOf(remaining, 200)
        bill += block * 0.218
        remaining -= block
    }
    if (remaining > 0) {
        val block = minOf(remaining, 100)
        bill += block * 0.334
        remaining -= block
    }
    if (remaining > 0) {
        val block = minOf(remaining, 300)
        bill += block * 0.516
        remaining -= block
    }
    if (remaining > 0) {
        bill += remaining * 0.546
    }

    return String.format("%.2f", bill)
}

@Composable
fun ResultScreen(navController: NavHostController, name: String, account: String, usage: String, bill: String) {
    val context = androidx.compose.ui.platform.LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Electricity Bill", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Customer Name: $name")
        Text("Account Number: $account")
        Text("Usage: $usage kWh")
        Text("Total Bill: RM $bill")

        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Electricity Bill\nName: $name\nAccount: $account\nUsage: $usage kWh\nTotal: RM $bill")
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share via"))
        }) {
            Text("Share Bill")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(onClick = {
            val phoneIntent = Intent(Intent.ACTION_DIAL, "tel:0123456789".toUri())
            context.startActivity(phoneIntent)
        }) {
            Text("Contact Us")
        }

        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
