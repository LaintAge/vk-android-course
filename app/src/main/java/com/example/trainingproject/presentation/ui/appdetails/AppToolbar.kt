package com.example.trainingproject.presentation.ui.appdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.example.trainingproject.R
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.trainingproject.presentation.theme.VkEducationTheme

@Composable
internal fun AppToolbar(
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    isInWishlist: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Default.ArrowBack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }

        Row {
            IconButton(
                onClick = onToggleWishlist,
            ) {
                Icon(
                    imageVector = if (isInWishlist) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = if (isInWishlist) {
                        stringResource(R.string.app_remove_favorite)
                    } else {
                        stringResource(R.string.app_add_in_favorite)
                    },
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Preview
@Composable
private fun Preview() {
    VkEducationTheme {
        AppToolbar(
            onBackClick = {},
            onShareClick = {},
            onToggleWishlist = {},
            isInWishlist = false,
        )
    }
}