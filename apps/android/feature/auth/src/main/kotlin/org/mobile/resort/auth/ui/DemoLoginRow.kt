package org.mobile.resort.auth.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

class DemoAccount(val label: String, val email: String, val password: String)

@Composable
fun DemoLoginRow(accounts: List<DemoAccount>, enabled: Boolean, onSelect: (DemoAccount) -> Unit) {
    Row(Modifier.fillMaxWidth()) {
        accounts.forEach { account ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                FilledTonalButton(
                    onClick = { onSelect(account) },
                    enabled = enabled,
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp),
                    modifier =
                        Modifier.size(56.dp).semantics { contentDescription = "Đăng nhập nhanh ${account.label}" },
                ) {
                    Text(account.label.take(1), style = MaterialTheme.typography.titleLarge)
                }
                Text(account.label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
            }
        }
    }
}
