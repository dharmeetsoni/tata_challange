package com.tata.rsgenerator

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tata.rsgenerator.data.RandomStringModel
import com.tata.rsgenerator.data.RandomStringRepository
import com.tata.rsgenerator.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<MainViewModel> {
        val repo = RandomStringRepository(this)
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(repo) as T
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RandomStringApp(viewModel)
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RandomStringApp(viewModel: MainViewModel) {
    val strings by viewModel.strings.observeAsState(emptyList())
    val error by viewModel.error.observeAsState()

    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {

        var input by remember { mutableStateOf("10") }

        Row(Modifier.fillMaxWidth()) {
            TextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Max length") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                input.toIntOrNull()?.let { viewModel.generateString(it) }
            }) {
                Text("Generate")
            }
        }

        error?.let {
            Text("Error: $it", color = Color.Red)
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(strings) { item ->
                RandomStringItem(item = item, onDelete = { viewModel.deleteItem(it) })
            }
        }

        Button(
            onClick = { viewModel.deleteAll() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete All")
        }
    }
}

@Composable
fun RandomStringItem(item: RandomStringModel, onDelete: (RandomStringModel) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(8.dp)) {
            Text("Value: ${item.value}")
            Text("Length: ${item.length}")
            Text("Created: ${item.created}")
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onDelete(item) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Delete")
            }
        }
    }
}
