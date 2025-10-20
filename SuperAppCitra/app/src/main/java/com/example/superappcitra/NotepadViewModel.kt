package com.example.superappcitra

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class NotepadViewModel : ViewModel() {

    private val FILENAME = "note.txt"

    fun saveNote(context: Context, text: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                context.openFileOutput(FILENAME, Context.MODE_PRIVATE).use {
                    it.write(text.toByteArray())
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Note saved!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun loadNote(context: Context, onNoteLoaded: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = File(context.filesDir, FILENAME)
                val text = if (file.exists()) {
                    file.readText()
                } else {
                    ""
                }
                withContext(Dispatchers.Main) {
                    onNoteLoaded(text)
                }
            } catch (e: IOException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    onNoteLoaded("")
                }
            }
        }
    }
}