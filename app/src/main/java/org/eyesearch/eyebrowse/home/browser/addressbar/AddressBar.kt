package org.eyesearch.eyebrowse.home.browser.addressbar

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp

/** The bar itself. It shows an address and hands back what a person typed. */
@Composable
fun AddressBar(
    state: AddressBarState,
    onTextChange: (String) -> Unit,
    onGo: (String) -> Unit,
    focusNow: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val focus = androidx.compose.runtime.remember { androidx.compose.ui.focus.FocusRequester() }
    androidx.compose.runtime.LaunchedEffect(focusNow) {
        if (focusNow) {
            runCatching { focus.requestFocus() }
        }
    }
    Row(modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
        OutlinedTextField(
            value = state.text,
            onValueChange = onTextChange,
            singleLine = true,
            placeholder = { Text("Search or enter address", color = org.eyesearch.eyebrowse.branding.Colours.Ink) },
            textStyle = androidx.compose.ui.text.TextStyle(
                color = org.eyesearch.eyebrowse.branding.Colours.Ink,
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
            ),
            // pressing Go on the keyboard did nothing at all before this
            keyboardActions = KeyboardActions(onGo = { onGo(state.text) }),
            modifier = Modifier.fillMaxWidth().focusRequester(focus),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
