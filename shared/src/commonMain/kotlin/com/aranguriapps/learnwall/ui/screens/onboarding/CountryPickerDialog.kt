package com.aranguriapps.learnwall.ui.screens.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.aranguriapps.learnwall.domain.model.Country
import com.aranguriapps.learnwall.domain.model.CountryCatalog
import com.aranguriapps.learnwall.ui.components.CountryFlag
import com.aranguriapps.learnwall.ui.theme.LearnWallTheme
import com.aranguriapps.learnwall.ui.theme.Spacing
import learnwall.shared.generated.resources.Res
import learnwall.shared.generated.resources.action_close
import learnwall.shared.generated.resources.ic_search
import learnwall.shared.generated.resources.profile_country_choose
import learnwall.shared.generated.resources.profile_country_search
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun CountryPickerDialog(
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        CountryPickerContent(query = query, onQueryChange = onQueryChange, onSelect = onSelect, onDismiss = onDismiss)
    }
}

@Composable
private fun CountryPickerContent(
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countries = remember(query) { CountryCatalog.search(query) }
    Surface(shape = MaterialTheme.shapes.extraLarge, modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Text(stringResource(Res.string.profile_country_choose), style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(Res.string.profile_country_search)) },
                leadingIcon = { Icon(painterResource(Res.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            LazyColumn(modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(countries, key = { it.code }) { country ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(country) }
                                .padding(vertical = Spacing.md, horizontal = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        CountryFlag(countryCode = country.code)
                        Text(country.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(Res.string.action_close))
            }
        }
    }
}

@Preview
@Composable
private fun CountryPickerContentPreview() {
    LearnWallTheme {
        CountryPickerContent(query = "ar", onQueryChange = {}, onSelect = {}, onDismiss = {})
    }
}
