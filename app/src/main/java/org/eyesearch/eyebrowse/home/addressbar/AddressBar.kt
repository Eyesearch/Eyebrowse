package org.eyesearch.eyebrowse.home.addressbar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.eyesearch.eyebrowse.branding.Colours
import java.net.URI

/** Smart pill-shaped browser omnibox showing domain when resting and full URL when focused, with Incognito indicator. */
@Composable
fun AddressBar(
    state: AddressBarState,
    onTextChange: (String) -> Unit,
    onGo: (String) -> Unit,
    focusNow: Boolean = false,
    isLoading: Boolean = false,
    isIncognito: Boolean = false,
    onRefresh: () -> Unit = {},
    onStop: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    // the field keeps what the person typed; it is only re-seeded when the address really changes
    var fieldValue by remember {
        mutableStateOf(TextFieldValue(state.text, TextRange(state.text.length)))
    }
    LaunchedEffect(state.text) {
        if (state.text != fieldValue.text) {
            fieldValue = TextFieldValue(state.text, TextRange(state.text.length))
        }
    }

    LaunchedEffect(focusNow) {
        if (focusNow) {
            runCatching { focus.requestFocus() }
        }
    }

    val isHttps = state.text.startsWith("https://", ignoreCase = true)
    val displayHost = remember(state.text) {
        val raw = state.text.trim()
        if (raw.isBlank()) {
            ""
        } else {
            runCatching {
                val uri = URI(if (raw.contains("://")) raw else "https://$raw")
                uri.host?.removePrefix("www.") ?: raw
            }.getOrDefault(raw)
        }
    }

    Surface(
        shape = CircleShape,
        color = if (isIncognito) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Colours.Paper
        },
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp)
            .height(42.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp),
        ) {
            if (isIncognito) {
                Text(
                    text = "\uD83D\uDD75",
                    fontSize = 13.sp,
                    modifier = Modifier.padding(end = 6.dp),
                )
            } else if (state.text.isNotBlank() && !focused) {
                Text(
                    text = if (isHttps) "\uD83D\uDD12" else "\u24D8",
                    fontSize = 13.sp,
                    color = if (isHttps) Colours.GreenInk else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 6.dp),
                )
            }

            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        runCatching { focus.requestFocus() }
                    },
            ) {
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { updated ->
                        fieldValue = updated
                        onTextChange(updated.text)
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = if (focused) MaterialTheme.colorScheme.onSurface else androidx.compose.ui.graphics.Color.Transparent,
                        fontSize = 15.sp,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go,
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            focused = false
                            focusManager.clearFocus()
                            onGo(fieldValue.text)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus)
                        .onFocusChanged { focusState ->
                            focused = focusState.isFocused
                            if (focusState.isFocused) {
                                fieldValue = fieldValue.copy(
                                    selection = TextRange(0, fieldValue.text.length),
                                )
                            }
                        },
                )

                if (!focused) {
                    if (state.text.isBlank()) {
                        Text(
                            text = if (isIncognito) "Search privately..." else "Search or enter address",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
                        Text(
                            text = displayHost,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            if (focused && fieldValue.text.isNotEmpty()) {
                IconButton(
                    onClick = {
                        fieldValue = TextFieldValue("")
                        onTextChange("")
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Text("\u00D7", fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (state.text.isNotBlank()) {
                IconButton(
                    onClick = { if (isLoading) onStop() else onRefresh() },
                    modifier = Modifier.size(36.dp),
                ) {
                    Text(
                        text = if (isLoading) "\u00D7" else "\u21BB",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
