
package com.example.grandtheftcontacts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

data class Contact(val name: String, val number: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val orange = Color(0xFFFF8A00)
            val dark = Color(0xFF101214)
            val panel = Color(0xFF1B1F22)

            var contacts by remember { mutableStateOf(emptyList<Contact>()) }
            var search by remember { mutableStateOf("") }
            var favorites by remember { mutableStateOf(setOf<String>()) }
            var showFavorites by remember { mutableStateOf(false) }

            var permission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(
                        this, Manifest.permission.READ_CONTACTS
                    ) == PackageManager.PERMISSION_GRANTED
                )
            }

            fun loadContacts() {
                val list = mutableListOf<Contact>()
                contentResolver.query(
                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                    arrayOf(
                        ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                        ContactsContract.CommonDataKinds.Phone.NUMBER
                    ),
                    null, null,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
                )?.use { cursor ->
                    while (cursor.moveToNext()) {
                        list.add(
                            Contact(
                                cursor.getString(0) ?: "Unknown",
                                cursor.getString(1) ?: ""
                            )
                        )
                    }
                }
                contacts = list.distinctBy { it.name + it.number }
            }

            val requestPermission =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) {
                    permission = it
                    if (it) loadContacts()
                }

            LaunchedEffect(Unit) {
                if (permission) loadContacts()
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = orange,
                    background = dark,
                    surface = panel
                )
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(dark)
                        .statusBarsPadding()
                        .padding(18.dp)
                ) {
                    Text(
                        "GRAND THEFT",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "CONTACTS",
                        color = orange,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !showFavorites,
                            onClick = { showFavorites = false },
                            label = { Text("ALL CONTACTS") }
                        )
                        FilterChip(
                            selected = showFavorites,
                            onClick = { showFavorites = true },
                            label = { Text("FAVORITES") }
                        )
                    }

                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(panel, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Search, null, tint = orange)
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                color = Color.White,
                                fontSize = 16.sp
                            ),
                            decorationBox = { inner ->
                                if (search.isEmpty()) {
                                    Text("Search contacts...", color = Color.Gray)
                                }
                                inner()
                            }
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    if (!permission) {
                        Text(
                            "CONTACT ACCESS REQUIRED",
                            color = orange,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                requestPermission.launch(
                                    Manifest.permission.READ_CONTACTS
                                )
                            }
                        ) {
                            Text("ALLOW CONTACT ACCESS")
                        }
                    } else {
                        val visible = contacts.filter {
                            it.name.contains(search, true) &&
                            (!showFavorites ||
                                favorites.contains(it.name + it.number))
                        }

                        Text(
                            "${visible.size} CONTACTS",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            letterSpacing = 2.sp
                        )

                        Spacer(Modifier.height(10.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visible) { contact ->
                                val key = contact.name + contact.number

                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(
                                            panel,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            contact.name,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            contact.number,
                                            color = Color.Gray,
                                            fontSize = 12.sp
                                        )
                                    }

                                    IconButton(onClick = {
                                        favorites =
                                            if (key in favorites)
                                                favorites - key
                                            else favorites + key
                                    }) {
                                        Icon(
                                            if (key in favorites)
                                                Icons.Default.Favorite
                                            else Icons.Default.FavoriteBorder,
                                            null,
                                            tint = orange
                                        )
                                    }

                                    IconButton(onClick = {
                                        startActivity(
                                            Intent(
                                                Intent.ACTION_DIAL,
                                                Uri.parse("tel:" + Uri.encode(contact.number))
                                            )
                                        )
                                    }) {
                                        Icon(
                                            Icons.Default.Call,
                                            null,
                                            tint = orange
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Text(
                        "IN-GAME INSPIRED • CONTACTS",
                        color = Color.DarkGray,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
