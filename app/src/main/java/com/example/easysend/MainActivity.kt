package com.example.easysend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.easysend.ui.theme.EasySendTheme
import com.google.firebase.Firebase
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EasySendTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Initialize Firestore
                    val db = Firebase.firestore
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding),
                        db = db
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier, db: com.google.firebase.firestore.FirebaseFirestore) {
    // State to hold data fetched from Firestore
    val message = remember { mutableStateOf("Hello $name!") }

    // Perform Firestore operations when the composable is first launched
    LaunchedEffect(Unit) {
        // Example: Save data to Firestore
        val data = hashMapOf(
            "name" to name,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("greetings")
            .add(data)
            .addOnSuccessListener { documentReference ->
                // Successfully added document
                message.value = "Data saved with ID: ${documentReference.id}"
            }
            .addOnFailureListener { e ->
                // Handle error
                message.value = "Error saving data: ${e.message}"
            }

        // Example: Read data from Firestore
        db.collection("greetings")
            .get()
            .addOnSuccessListener { result ->
                val names = result.documents.mapNotNull { it.getString("name") }
                if (names.isNotEmpty()) {
                    message.value = "Fetched names: ${names.joinToString()}"
                }
            }
            .addOnFailureListener { e ->
                message.value = "Error fetching data: ${e.message}"
            }
    }

    Text(
        text = message.value,
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    EasySendTheme {
        // Preview won't have a real Firestore instance, so pass a dummy one
        Greeting("Android", db = Firebase.firestore)
    }
}