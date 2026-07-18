package com.dailyflow.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyflow.app.data.JournalEntry
import com.dailyflow.app.ui.components.MoodSelector
import com.dailyflow.app.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(viewModel: MainViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val currentEntry by viewModel.selectedJournalEntry.collectAsState()
    val allEntries by viewModel.allJournalEntries.collectAsState()

    var moodState by remember { mutableStateOf<String?>(null) }
    var noteState by remember { mutableStateOf("") }

    // Sync input states when the database entry or selected date changes
    LaunchedEffect(currentEntry, selectedDate) {
        if (currentEntry != null) {
            moodState = currentEntry?.mood
            noteState = currentEntry?.note ?: ""
        } else {
            moodState = null
            noteState = ""
        }
    }

    val displayFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault())
    val parsedSelectedDate = LocalDate.parse(selectedDate)

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = {
                    Text(
                        text = "Journal de gratitude",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header / selected date
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Journal",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Note pour le :",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = parsedSelectedDate.format(displayFormatter),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }

            // Mood selection row
            item {
                Text(
                    text = "Comment vous sentez-vous aujourd'hui ?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                MoodSelector(
                    selectedMood = moodState,
                    onMoodSelected = { moodState = it }
                )
            }

            // Reflection entry card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Rédiger votre réflexion",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    OutlinedTextField(
                        value = noteState,
                        onValueChange = { noteState = it },
                        placeholder = { Text("Écrivez 3 choses positives, vos gratitudes ou vos pensées...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        shape = RoundedCornerShape(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Button(
                        onClick = {
                            viewModel.saveJournal(
                                mood = moodState ?: "Okay",
                                note = noteState
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Enregistrer")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enregistrer la note")
                    }
                }
            }

            // Journal logs history title
            if (allEntries.isNotEmpty()) {
                item {
                    Text(
                        text = "Notes précédentes",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }

                items(allEntries) { entry ->
                    val entryDate = LocalDate.parse(entry.dateString)
                    val formattedDate = entryDate.format(displayFormatter)
                    val emoji = when (entry.mood) {
                        "Awful" -> "😢"
                        "Bad" -> "🙁"
                        "Okay" -> "😐"
                        "Good" -> "🙂"
                        "Excellent" -> "😊"
                        else -> "😐"
                    }

                    val moodColor = when (entry.mood) {
                        "Awful" -> Color(0xFFEF4444)
                        "Bad" -> Color(0xFFF97316)
                        "Okay" -> Color(0xFFEAB308)
                        "Good" -> Color(0xFF22C55E)
                        "Excellent" -> Color(0xFF06B6D4)
                        else -> Color(0xFF94A3B8)
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectDate(entry.dateString) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                            // Left accent color bar representing mood
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(6.dp)
                                    .background(moodColor)
                            )
                            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = emoji, fontSize = 24.sp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                text = formattedDate,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = entry.mood,
                                                fontSize = 11.sp,
                                                color = moodColor,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteJournal(entry) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Supprimer la note",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                        )
                                    }
                                }
                                if (entry.note.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = entry.note,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
