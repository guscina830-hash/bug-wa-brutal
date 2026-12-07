package com.hello

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.room.*
import kotlinx.coroutines.launch

// --- 1. DATABASE ROOM ---
@Entity(tableName = "laporan")
data class Laporan(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val judul: String,
    val deskripsi: String,
    val waktu: Long = System.currentTimeMillis()
)

@Dao
interface LaporanDao {
    @Query("SELECT * FROM laporan ORDER BY waktu DESC")
    fun getAll(): kotlinx.coroutines.flow.Flow<List<Laporan>>

    @Insert
    suspend fun insert(laporan: Laporan)
}

@Database(entities = [Laporan::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun laporanDao(): LaporanDao
}

// --- 2. MAIN ACTIVITY ---
class MainActivity : ComponentActivity() {
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        db = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "bug-db").build()
        
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    BugReporterApp(db.laporanDao())
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BugReporterApp(dao: LaporanDao) {
    val listLaporan by dao.getAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    
    var showDialog by remember { mutableStateOf(false) }
    var judul by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("WA Bug Reporter") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        if (listLaporan.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Belum ada laporan bug.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(listLaporan) { laporan ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(laporan.judul, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(laporan.deskripsi, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        // Dialog Form
        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Lapor Bug Baru") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = judul, onValueChange = { judul = it },
                            label = { Text("Judul Bug") }, singleLine = true
                        )
                        OutlinedTextField(
                            value = deskripsi, onValueChange = { deskripsi = it },
                            label = { Text("Deskripsi") }, minLines = 3
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (judul.isNotBlank() && deskripsi.isNotBlank()) {
                            scope.launch {
                                dao.insert(Laporan(judul = judul, deskripsi = deskripsi))
                                judul = ""; deskripsi = ""; showDialog = false
                            }
                        }
                    }) { Text("Kirim") }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) { Text("Batal") }
                }
            )
        }
    }
}
