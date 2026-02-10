package com.notificationlistener.ui.screens.notificationlist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.notificationlistener.R
import com.notificationlistener.data.local.NotificationDao

@Composable
fun FilterChips(
    apps: List<NotificationDao.AppInfo>,
    selectedPackage: String?,
    onPackageSelected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (apps.isEmpty()) return

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedPackage == null,
                onClick = { onPackageSelected(null) },
                label = { Text(stringResource(R.string.all_apps)) }
            )
        }
        items(apps, key = { it.package_name }) { app ->
            FilterChip(
                selected = selectedPackage == app.package_name,
                onClick = {
                    onPackageSelected(
                        if (selectedPackage == app.package_name) null else app.package_name
                    )
                },
                label = { Text(app.app_label) }
            )
        }
    }
}
