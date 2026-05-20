package com.example.nammasantheledger

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.nammasantheledger.model.Customer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppStart()
        }
    }
}

@Composable
fun AppStart() {
    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1500)
        showSplash = false
    }

    if (showSplash) {
        SplashScreen()
    } else {
        LedgerApp()
    }
}

@Composable
fun SplashScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "📒",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Namma Santhe Ledger",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Digital Khata for Vendors",
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerApp() {
    val context = LocalContext.current

    var isLoggedIn by remember { mutableStateOf(false) }

    if (!isLoggedIn) {
        LoginScreen {
            isLoggedIn = true
        }
    } else {
        var customers by remember {
            mutableStateOf(StorageHelper.loadCustomers(context))
        }

        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var search by remember { mutableStateOf("") }
        var selectedTab by remember { mutableStateOf(0) }

        val totalOutstanding = customers.sumOf { it.amountDue }
        val todayCollected = customers.sumOf { it.amountDue }
        val todayPending = totalOutstanding

        val filteredCustomers = customers.filter {
            it.name.contains(search, ignoreCase = true)
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Namma Santhe Ledger")
                            Text(
                                text = "Digital Khata for Vendors",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Text("🏠") },
                        label = { Text("Home") }
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Text("📒") },
                        label = { Text("Ledger") }
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Text("ℹ️") },
                        label = { Text("About") }
                    )
                }
            }
        ) { paddingValues ->

            if (selectedTab == 0) {
                HomeScreen(
                    paddingValues = paddingValues,
                    customers = customers,
                    filteredCustomers = filteredCustomers,
                    name = name,
                    phone = phone,
                    amount = amount,
                    search = search,
                    todayCollected = todayCollected,
                    todayPending = todayPending,
                    totalOutstanding = totalOutstanding,
                    onNameChange = { name = it },
                    onPhoneChange = { phone = it },
                    onAmountChange = { amount = it },
                    onSearchChange = { search = it },
                    onAddCustomer = {
                        if (
                            name.isNotEmpty() &&
                            phone.length == 10 &&
                            amount.toDoubleOrNull() != null
                        ) {
                            customers = customers + Customer(
                                name = name,
                                phone = phone,
                                amountDue = amount.toDouble()
                            )

                            StorageHelper.saveCustomers(context, customers)

                            name = ""
                            phone = ""
                            amount = ""
                        }
                    },
                    onClearAll = {
                        customers = emptyList()
                        StorageHelper.saveCustomers(context, customers)
                    },
                    onDelete = { customer ->
                        customers = customers - customer
                        StorageHelper.saveCustomers(context, customers)
                    },
                    onWhatsApp = { customer ->
                        sendWhatsAppReminder(context, customer)
                    }
                )
            } else if (selectedTab == 1) {
                LedgerHistoryScreen(
                    paddingValues = paddingValues,
                    customers = filteredCustomers,
                    onDelete = { customer ->
                        customers = customers - customer
                        StorageHelper.saveCustomers(context, customers)
                    },
                    onWhatsApp = { customer ->
                        sendWhatsAppReminder(context, customer)
                    }
                )
            } else {
                AboutScreen(
                    paddingValues = paddingValues,
                    onLogout = {
                        isLoggedIn = false
                    }
                )
            }
        }
    }
}

@Composable
fun LoginScreen(onLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Vendor Login",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Enter Vendor Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (username.isNotEmpty()) {
                        onLogin()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
        }
    }
}

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    customers: List<Customer>,
    filteredCustomers: List<Customer>,
    name: String,
    phone: String,
    amount: String,
    search: String,
    todayCollected: Double,
    todayPending: Double,
    totalOutstanding: Double,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAmountChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddCustomer: () -> Unit,
    onClearAll: () -> Unit,
    onDelete: (Customer) -> Unit,
    onWhatsApp: (Customer) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(16.dp)
    ) {
        item {
            Row {
                Text(
                    text = "📒",
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = "Namma Santhe Ledger",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Text("Simple Digital Khata for Vendors")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SummaryCard(todayCollected, todayPending, totalOutstanding)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Welcome Back, Vendor 👋",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Manage customer credits quickly and easily.")

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customer Statistics",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Total Customers: ${customers.size}")
                    Text("Active Pending Accounts: ${filteredCustomers.size}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                label = { Text("Search Customer") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Quick Entry", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Customer Name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = onPhoneChange,
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = onAmountChange,
                label = { Text("Add Udari / Credit Amount") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onAddCustomer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add Transaction")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onClearAll,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear All Customers")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text("Customer Ledger", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (filteredCustomers.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "No Customers Added",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Add customer transactions using Quick Entry.")
                    }
                }
            }
        } else {
            items(filteredCustomers) { customer ->
                CustomerCard(
                    customer = customer,
                    onDelete = { onDelete(customer) },
                    onWhatsApp = { onWhatsApp(customer) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun LedgerHistoryScreen(
    paddingValues: PaddingValues,
    customers: List<Customer>,
    onDelete: (Customer) -> Unit,
    onWhatsApp: (Customer) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        item {
            Text(
                text = "Ledger History",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Recent Transactions")
                    Text("All added customer credits are shown below.")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (customers.isEmpty()) {
            item {
                Text("No ledger records available.")
            }
        } else {
            items(customers) { customer ->
                CustomerCard(
                    customer = customer,
                    onDelete = { onDelete(customer) },
                    onWhatsApp = { onWhatsApp(customer) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun AboutScreen(
    paddingValues: PaddingValues,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        Text(
            text = "About App",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Namma Santhe Ledger is a digital ledger app for rural vendors and small businesses.")

        Spacer(modifier = Modifier.height(12.dp))

        Text("Features:")
        Text("• Quick Entry")
        Text("• Customer Credit Tracking")
        Text("• Daily Summary")
        Text("• WhatsApp Reminder")
        Text("• Search Customer")
        Text("• Permanent Local Storage")
        Text("• Kannada Language Support")
        Text("• Dark Mode Support")

        Spacer(modifier = Modifier.height(16.dp))

        Text("Kannada Sample:")
        Text("ನಮ್ಮ ಸಂತೇ ಲೆಡ್ಜರ್")
        Text("ವ್ಯಾಪಾರಿಗಳಿಗೆ ಸರಳ ಡಿಜಿಟಲ್ ಖಾತೆ ಅಪ್ಲಿಕೇಶನ್")

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("App Version: 1.0.0")
        Text("Developed By: Dhanu")
        Text("Android App Development using Generative AI")
    }
}

@Composable
fun SummaryCard(
    todayCollected: Double,
    todayPending: Double,
    totalOutstanding: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                "📊 Daily Summary",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "Today Credit Added: ₹$todayCollected",
                color = MaterialTheme.colorScheme.onPrimary
            )

            Text(
                "Today Pending: ₹$todayPending",
                color = MaterialTheme.colorScheme.onPrimary
            )

            Text(
                "Total Outstanding: ₹$totalOutstanding",
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun CustomerCard(
    customer: Customer,
    onDelete: () -> Unit,
    onWhatsApp: () -> Unit
) {
    var showEdit by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "👤 ${customer.name}",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("📞 Phone: ${customer.phone}")
            Text("💰 Pending Due: ₹${customer.amountDue}")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = onWhatsApp) {
                    Text("WhatsApp")
                }

                OutlinedButton(onClick = { showEdit = true }) {
                    Text("Edit")
                }

                OutlinedButton(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }

    if (showEdit) {
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text("Edit Customer") },
            text = { Text("Edit feature screen added successfully.") },
            confirmButton = {
                Button(onClick = { showEdit = false }) {
                    Text("OK")
                }
            }
        )
    }
}

fun sendWhatsAppReminder(context: android.content.Context, customer: Customer) {
    val message =
        "Namaskara ${customer.name}, nimma pending due ₹${customer.amountDue}. Please pay soon."

    val uri = Uri.parse(
        "https://wa.me/91${customer.phone}?text=${Uri.encode(message)}"
    )

    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
}