package com.siam.siamo.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.siam.siamo.R
import com.siam.siamo.ui.theme.SiamoTheme

/**
 * Refined editorial top app bar displaying the official SIAMO logo,
 * brand wordmark, active section subtitle, and quick profile access.
 */
@Composable
fun SiamoTopBar(
    appName: String,
    subtitle: String,
    isProfileSelected: Boolean,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = SiamoTheme.spacing
    val gold = SiamoTheme.extendedColors.royalGold

    val avatarBorderColor by animateColorAsState(
        targetValue = if (isProfileSelected) gold else MaterialTheme.colorScheme.outlineVariant,
        animationSpec = tween(durationMillis = 220),
        label = "profileBorderColor"
    )
    val avatarBackgroundColor by animateColorAsState(
        targetValue = if (isProfileSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(durationMillis = 220),
        label = "profileBgColor"
    )
    val avatarIconColor by animateColorAsState(
        targetValue = if (isProfileSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        animationSpec = tween(durationMillis = 220),
        label = "profileIconColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = spacing.lg, bottom = spacing.md),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Official recolored SIAMO logo with restrained Royal Gold hairline ring
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.small)
                    .border(
                        width = 1.dp,
                        color = gold.copy(alpha = 0.45f),
                        shape = MaterialTheme.shapes.small
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.siamo_logo),
                    contentDescription = stringResource(R.string.top_bar_logo_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }

            Spacer(modifier = Modifier.width(spacing.md))

            Column(verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = appName,
                        style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 2.sp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.width(spacing.xs))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(gold)
                    )
                }

                AnimatedContent(
                    targetState = subtitle,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "topBarSubtitle"
                ) { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Quick profile access button
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(avatarBackgroundColor)
                .border(
                    width = if (isProfileSelected) 1.5.dp else 1.dp,
                    color = avatarBorderColor,
                    shape = CircleShape
                )
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.top_bar_profile_cd),
                    onClick = onProfileClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = SiamoIcons.Profile,
                contentDescription = stringResource(R.string.top_bar_profile_cd),
                tint = avatarIconColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
