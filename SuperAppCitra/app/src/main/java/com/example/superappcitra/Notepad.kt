package com.example.superappcitra

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.superappcitra.ui.theme.SuperAppCitraTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Notepad(
    navController: NavController,
    notepadViewModel: NotepadViewModel = viewModel()
) {
    var textFieldValue by remember { mutableStateOf(TextFieldValue("")) }
    var inputStyle by remember { mutableStateOf(SpanStyle()) }
    val context = LocalContext.current

    LaunchedEffect(key1 = true) {
        notepadViewModel.loadNote(context) { loadedText ->
            textFieldValue = TextFieldValue(loadedText)
        }
    }

    fun applyStyleToSelection(style: SpanStyle, toggle: Boolean = false) {
        val selection = textFieldValue.selection
        if (selection.collapsed) return

        val newAnnotatedString = buildAnnotatedString {
            append(textFieldValue.annotatedString)
            val existingStyles = textFieldValue.annotatedString.spanStyles.filter {
                it.start < selection.end && it.end > selection.start
            }
            val shouldRemove = toggle && existingStyles.any { spanRange: AnnotatedString.Range<SpanStyle> ->
                (style.fontWeight != null && spanRange.item.fontWeight == style.fontWeight) ||
                        (style.fontStyle != null && spanRange.item.fontStyle == style.fontStyle) ||
                        (style.fontSize.isSpecified && spanRange.item.fontSize == style.fontSize)
            }
            if (shouldRemove) {
                val removerStyle = SpanStyle(
                    fontWeight = if (style.fontWeight != null) FontWeight.Normal else null,
                    fontStyle = if (style.fontStyle != null) FontStyle.Normal else null,
                    fontSize = if (style.fontSize.isSpecified) TextUnit.Unspecified else TextUnit.Unspecified
                )
                addStyle(removerStyle, selection.start, selection.end)
            } else {
                addStyle(style, selection.start, selection.end)
            }
        }
        textFieldValue = textFieldValue.copy(annotatedString = newAnnotatedString)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notes") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Main Menu")
                    }
                },
                actions = {
                    //bold
                    IconButton(onClick = {
                        val selection = textFieldValue.selection
                        if (selection.collapsed) {
                            inputStyle = inputStyle.copy(
                                fontWeight = if (inputStyle.fontWeight == FontWeight.Bold) null else FontWeight.Bold
                            )
                        } else {
                            applyStyleToSelection(SpanStyle(fontWeight = FontWeight.Bold), toggle = true)
                        }
                    },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (inputStyle.fontWeight == FontWeight.Bold) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                Color.Transparent
                            }
                        )
                    ){
                        Icon(Icons.Default.FormatBold, "Bold")
                    }

                    //italic
                    IconButton(onClick = {
                        val selection = textFieldValue.selection
                        if (selection.collapsed) {
                            inputStyle = inputStyle.copy(
                                fontStyle = if (inputStyle.fontStyle == FontStyle.Italic) null else FontStyle.Italic
                            )
                        } else {
                            applyStyleToSelection(SpanStyle(fontStyle = FontStyle.Italic), toggle = true)
                        }
                    },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (inputStyle.fontStyle == FontStyle.Italic) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                Color.Transparent
                            }
                        )
                    ) {
                        Icon(Icons.Default.FormatItalic, "Italic")
                    }

                    //size
                    IconButton(onClick = {
                        val selection = textFieldValue.selection
                        if (selection.collapsed) {
                            inputStyle = inputStyle.copy(
                                fontSize = if (inputStyle.fontSize == 24.sp) TextUnit.Unspecified else 24.sp
                            )
                        } else {
                            applyStyleToSelection(SpanStyle(fontSize = 24.sp), toggle = true)
                        }
                    },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (inputStyle.fontSize == 24.sp) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                Color.Transparent
                            }
                        )
                    ) {
                        Icon(Icons.Default.FormatSize, "Increase Font Size")
                    }

                    //save
                    IconButton(onClick = {
                        notepadViewModel.saveNote(context, textFieldValue.text)
                    }) {
                        Icon(Icons.Filled.Save, "Save Note")
                    }
                }
            )
        }
    ) { innerPadding ->
        OutlinedTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                val oldText = textFieldValue.text
                val newText = newValue.text
                val diff = newText.length - oldText.length
                val newAnnotatedString = buildAnnotatedString {
                    append(newText)
                    textFieldValue.annotatedString.spanStyles.forEach { style ->
                        val start = style.start
                        val end = style.end.coerceAtMost(newText.length)
                        if (start < end) {
                            addStyle(style.item, start, end)
                        }
                    }
                }

                val resultString: AnnotatedString
                if (diff > 0) {
                    val addedTextStart = newValue.selection.start - diff
                    val addedTextEnd = newValue.selection.start

                    resultString = buildAnnotatedString {
                        append(newAnnotatedString)
                        if (inputStyle != SpanStyle()) {
                            addStyle(inputStyle, addedTextStart, addedTextEnd)
                        }
                    }
                } else {
                    resultString = newAnnotatedString
                }
                textFieldValue = newValue.copy(annotatedString = resultString)
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            placeholder = { Text("Note something down") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                unfocusedContainerColor = Color.White,
        )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NotepadPreview() {
    SuperAppCitraTheme {
        Notepad(navController = rememberNavController())
    }
}
