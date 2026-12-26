package com.siam.siamo.presentation.status

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.siam.siamo.R
import com.siam.siamo.presentation.components.SiamoEmptyState
import com.siam.siamo.presentation.components.SiamoIcons

/**
 * Independent Status screen host using a [LazyColumn] root for future status feeds.
 */
@Composable
fun StatusScreen(
    uiState: StatusUiState,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        item(key = "status_empty_state") {
            if (uiState.searchQuery.isNotBlank()) {
                SiamoEmptyState(
                    icon = SiamoIcons.Search,
                    title = stringResource(R.string.empty_search_title),
                    body = stringResource(
                        R.string.empty_search_body,
                        uiState.searchQuery.trim()
                    ),
                    actionLabel = stringResource(R.string.search_clear_cd),
                    onActionClick = onClearSearch
                )
            } else {
                SiamoEmptyState(
                    icon = SiamoIcons.Status,
                    title = stringResource(R.string.empty_status_title),
                    body = stringResource(R.string.empty_status_body)
                )
            }
        }
    }
}
