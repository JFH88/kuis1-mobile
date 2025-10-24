package com.example.kuis1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.serialization.Serializable
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = HALVIEW) {
                composable<HALVIEW> {
                    halview(navController = navController)
                }
                composable<HALADD> {
                    haladd(navController = navController)
                }
            }
        }
    }
}

@Serializable
object HALVIEW

@Serializable
object HALADD

data class Todo (
    var id: String = "",
    var name: String = "",
    var date: String = "",
    var done: Boolean = false
)

@Composable
fun DeleteTodoButton(todoId: String, todos: MutableList<Todo>) {
    val db = FirebaseFirestore.getInstance()

    Button(onClick = {
        db.collection("todos")
            .document(todoId)
            .delete()
            .addOnSuccessListener {
                Log.d("Firestore", "Document successfully deleted!")
            }
            .addOnFailureListener { e ->
                Log.w("Firestore", "Error deleting document", e)
            }
        getData(db, todos = todos)
    }) {
        Text("Delete")
    }
}

@Composable
fun TodoItem(todo: Todo, db: FirebaseFirestore, todos: MutableList<Todo>, onCheckedChange: (Boolean) -> Unit) {
    val documentRef = db.collection("kuis1").document(todo.id)
    var statusText = if (todo.done) "Done" else "Not Done"
    ElevatedCard(
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = Color(0xFFFDCFFA),
            contentColor = Color.Black
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(text = "Todo Name: " + todo.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "Deadline: " + todo.date, style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = todo.done,
                    onCheckedChange = onCheckedChange
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (todo.done) "Done" else "Not done")
            }
            Button(
                onClick = {
                    documentRef.delete()
                        .addOnSuccessListener {
                            Log.d("Firestore", "Document successfully deleted!")
                        }
                        .addOnFailureListener { e ->
                            Log.w("Firestore", "Error deleting document", e)
                        }
                    getData(db, todos)
                }
            ) {
                Text("Delete")
            }
        }
    }
}

fun getData(
    db: FirebaseFirestore,
    todos: MutableList<Todo>
) {
    db.collection("kuis1")
        .get()
        .addOnSuccessListener { result ->
            todos.clear()
            for (document in result) {
                val dataMap = document.toObject<Todo>(Todo::class.java)
                dataMap.id = document.id
                todos.add(dataMap)
            }
            Log.d("Firestore", todos.toString())
        }
        .addOnFailureListener { e ->
            Log.w("Firestore", "Error fetching users", e)
        }
}

@Composable
fun halview(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize().padding(10.dp)
        ) {
            Button(
                onClick = {
                    navController.navigate(HALADD)
                }
            ) {
                Text("Add new todo")
            }

            val db = FirebaseFirestore.getInstance()
            val todos = remember { mutableStateListOf<Todo>() }

            LaunchedEffect(Unit) {
                getData(db, todos)
            }

            LazyColumn{
                itemsIndexed(todos) { index, todo ->
                    TodoItem(
                        todo,
                        db,
                        todos,
                        onCheckedChange = { isChecked ->
                            todos[index] = todo.copy(done = isChecked)
                        }
                    )
                }
            }
        }
    }
}

fun tambahData(db: FirebaseFirestore, data: Todo) {
    db.collection("kuis1")
        .add(data)
        .addOnSuccessListener { reference ->
            Log.d("firestore", "data berhasil ditambah")
        }
        .addOnFailureListener { reference ->
            Log.d("firestore", "data gagal ditambah")
        }
}

@Composable
fun haladd(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val db = Firebase.firestore

    var nama: String by remember {
        mutableStateOf("")
    }

    var date: String by remember {
        mutableStateOf("")
    }

    var done by remember { mutableStateOf(false) }

    val newTodo = Todo(
        name = nama,
        date = date,
        done = done
    )

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = "Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { new -> nama = new },
                label = {
                    Text("Input Nama")
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = date,
                onValueChange = { new -> date = new },
                label = {
                    Text("Input Tanggal")
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .padding(16.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = done,
                    onCheckedChange = { done = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (done) "Done" else "Not done")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    tambahData(db, newTodo)
                }
            ) {
                Text("Tambah Data")
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    navController.navigate(HALVIEW)
                }
            ) {
                Text("Ke View Halaman")
            }
        }
    }
}