package com.my.kizzy.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.my.kizzy.resources.R

/** Qual parte do tutorial mostrar. */
enum class HelpTopic {
    /** Tela de permissões e login. */
    Setup,

    /** Criar o app no Developer Portal e configurar o Custom RPC. */
    CustomRpc,

    /** Tudo junto. */
    Full
}

private const val DEV_PORTAL_URL = "https://discord.com/developers/applications"

private data class HelpStep(
    val title: Int,
    val body: Int,
    val images: List<Int> = emptyList(),
    val openUrl: String? = null,
)

private val setupSteps = listOf(
    HelpStep(
        R.string.help_setup_perm_title,
        R.string.help_setup_perm_body,
        listOf(R.drawable.help_permissions)
    ),
    HelpStep(
        R.string.help_setup_login_title,
        R.string.help_setup_login_body,
        listOf(R.drawable.help_account)
    ),
    HelpStep(R.string.help_setup_start_title, R.string.help_setup_start_body),
)

private val customRpcSteps = listOf(
    HelpStep(
        R.string.help_dev_open_title,
        R.string.help_dev_open_body,
        listOf(R.drawable.help_dev_new_app),
        DEV_PORTAL_URL
    ),
    HelpStep(
        R.string.help_dev_name_title,
        R.string.help_dev_name_body,
        listOf(R.drawable.help_dev_create_app)
    ),
    HelpStep(
        R.string.help_dev_id_title,
        R.string.help_dev_id_body,
        listOf(R.drawable.help_dev_app_id)
    ),
    HelpStep(R.string.help_fields_title, R.string.help_fields_body),
    HelpStep(R.string.help_images_title, R.string.help_images_body),
    HelpStep(
        R.string.help_toggle_title,
        R.string.help_toggle_body,
        listOf(R.drawable.help_toggle_rpc)
    ),
    HelpStep(R.string.help_multi_title, R.string.help_multi_body),
    HelpStep(R.string.help_background_title, R.string.help_background_body),
    HelpStep(R.string.help_problems_title, R.string.help_problems_body),
    HelpStep(R.string.help_warning_title, R.string.help_warning_body),
)

/** Botão "?" que abre o tutorial sozinho (cuida do próprio estado). */
@Composable
fun HelpIconButton(topic: HelpTopic, modifier: Modifier = Modifier) {
    var show by remember { mutableStateOf(false) }
    IconButton(onClick = { show = true }, modifier = modifier) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
            contentDescription = stringResource(id = R.string.help_title)
        )
    }
    if (show) {
        HelpDialog(topic = topic, onDismiss = { show = false })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpDialog(topic: HelpTopic, onDismiss: () -> Unit) {
    val steps = when (topic) {
        HelpTopic.Setup -> setupSteps
        HelpTopic.CustomRpc -> customRpcSteps
        HelpTopic.Full -> setupSteps + customRpcSteps
    }
    val uriHandler = LocalUriHandler.current
    val screensNote = stringResource(id = R.string.help_screens_note)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                TopAppBar(
                    title = { Text(text = stringResource(id = R.string.help_title)) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(id = R.string.help_close)
                            )
                        }
                    }
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (screensNote.isNotBlank()) {
                        item {
                            Text(
                                text = screensNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    itemsIndexed(steps) { index, step ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "${index + 1}. " + stringResource(id = step.title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = stringResource(id = step.body),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            step.openUrl?.let { url ->
                                Button(onClick = { uriHandler.openUri(url) }) {
                                    Text(text = stringResource(id = R.string.help_open_portal))
                                }
                            }
                            step.images.forEach { imageRes ->
                                Image(
                                    painter = painterResource(id = imageRes),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.FillWidth
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
