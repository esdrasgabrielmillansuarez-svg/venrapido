package com.venrapido.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.venrapido.app.ui.components.Accent
import com.venrapido.app.ui.components.BorderSoft
import com.venrapido.app.ui.components.Brand
import com.venrapido.app.ui.components.BrandLight
import com.venrapido.app.ui.components.Ink
import com.venrapido.app.ui.components.Muted
import com.venrapido.app.ui.components.Panel
import com.venrapido.app.ui.components.PanelHigh
import com.venrapido.app.ui.components.PrimaryButton
import com.venrapido.app.ui.components.ScreenHeader
import com.venrapido.app.ui.components.ScreenScaffold
import com.venrapido.app.ui.components.SpacerH

private data class ChatMessage(val author: String, val body: String, val mine: Boolean)

@Composable
fun ChatScreen(onBack: () -> Unit) {
    val messages = remember {
        mutableStateListOf(
            ChatMessage("José", "Estoy en la esquina de Miranda, llego en 2 min.", false),
            ChatMessage("Tú", "Perfecto, estoy frente al portal negro.", true),
            ChatMessage("José", "Listo, me identifico por la placa ABC-123.", false),
        )
    }
    var draft by remember { mutableStateOf("") }

    fun send() {
        val text = draft.trim()
        if (text.isEmpty()) return
        messages.add(ChatMessage("Tú", text, true))
        draft = ""
    }

    ScreenScaffold {
        ScreenHeader("Chat de la carrera", "Mensajes de la carrera · José") {
            TextButton(onClick = onBack) { Text("←", color = BrandLight) }
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            messages.forEach { message ->
                MessageBubble(message.author, message.body, message.mine)
            }
            SpacerH(12)
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                label = { Text("Escribe un mensaje") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(16.dp),
            )
            SpacerH(10)
            PrimaryButton("Enviar (demo)", ::send, enabled = draft.isNotBlank())
            Text(
                "Los mensajes reales se cifran y viven en Supabase. Este chat es local para la demo.",
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun MessageBubble(author: String, body: String, mine: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalAlignment = if (mine) Alignment.End else Alignment.Start,
    ) {
        Row(
            modifier = Modifier
                .background(
                    if (mine) Brand.copy(alpha = 0.24f) else PanelHigh,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (mine) 16.dp else 4.dp,
                        bottomEnd = if (mine) 4.dp else 16.dp,
                    ),
                )
                .border(
                    1.dp,
                    if (mine) Brand.copy(alpha = 0.55f) else BorderSoft,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (mine) 16.dp else 4.dp,
                        bottomEnd = if (mine) 4.dp else 16.dp,
                    ),
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(author, fontWeight = FontWeight.Bold, color = if (mine) BrandLight else Accent)
            Text(body, style = MaterialTheme.typography.bodySmall, color = Ink)
        }
    }
}
