package com.example.financeku

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
//import androidx.preference.isNotEmpty
import com.example.financeku.Model.Category
import com.example.financeku.Navigation.AppNavigation
import com.example.financeku.Supabase.supabase
import com.example.financeku.ui.theme.FinancekuTheme
import com.example.financeku.ui.theme.Screen.AddTransactionScreen
import com.example.financeku.ui.theme.Screen.AuthScreen
import com.example.financeku.ui.theme.Screen.DashboardScreen
import com.example.financeku.ui.theme.Screen.HomeScreen
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("SupabaseTest", "Aplikasi baru saja dijalankan!")
        enableEdgeToEdge()
        setContent {
            FinancekuTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}




@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FinancekuTheme {
        Greeting("Android")
    }
}