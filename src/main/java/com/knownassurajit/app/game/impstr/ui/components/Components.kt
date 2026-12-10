package com.knownassurajit.app.game.impstr.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.knownassurajit.app.game.impstr.ui.theme.Alpha
import com.knownassurajit.app.game.impstr.ui.theme.Corners
import com.knownassurajit.app.game.impstr.ui.theme.Dimens

/**
 * Material 3 Expressive Split Button row.
 * Uses connected pill outer corners and morphing inner corners on press.
 */
@Composable
fun SplitButton(
    modifier: Modifier = Modifier,
    mainContent: @Composable RowScope.() -> Unit,
    onMainClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    secondaryIcon: ImageVector,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val mainInteraction = remember { MutableInteractionSource() }
    val secondaryInteraction = remember { MutableInteractionSource() }
    val mainPressed by mainInteraction.collectIsPressedAsState()
    val secondaryPressed by secondaryInteraction.collectIsPressedAsState()

    val outerCorner = Dimens.ButtonHeight / 2
    val mainInnerCorner by animateDpAsState(
        targetValue = if (mainPressed) 14.dp else 6.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "splitMainCorner",
    )
    val secondaryInnerCorner by animateDpAsState(
        targetValue = if (secondaryPressed) 14.dp else 6.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "splitSecondaryCorner",
    )

    Row(
        modifier = modifier.height(Dimens.ButtonHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Surface(
            onClick = onMainClick,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape =
                RoundedCornerShape(
                    topStart = outerCorner,
                    bottomStart = outerCorner,
                    topEnd = mainInnerCorner,
                    bottomEnd = mainInnerCorner,
                ),
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = Dimens.ElevationBase,
            interactionSource = mainInteraction,
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(start = Dimens.CardPadding, end = Dimens.SpacingSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                mainContent()
            }
        }

        Surface(
            onClick = onSecondaryClick,
            modifier = Modifier.width(Dimens.ButtonHeight).fillMaxHeight(),
            shape =
                RoundedCornerShape(
                    topStart = secondaryInnerCorner,
                    bottomStart = secondaryInnerCorner,
                    topEnd = outerCorner,
                    bottomEnd = outerCorner,
                ),
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = Dimens.ElevationBase,
            interactionSource = secondaryInteraction,
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = secondaryIcon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.85f),
                )
            }
        }
    }
}

/**
 * Modal Side Sheet
 * A full-height sheet that slides in from the right.
 */
@Composable
fun ModalSideSheet(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
        label = "SideSheetAnimation",
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = Alpha.Scrim + 0.18f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Surface(
                modifier =
                    Modifier
                        .fillMaxHeight()
                        .width(Dimens.SideSheetWidth)
                        .clickable(enabled = false) {},
                shape = Corners.SideSheet,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = Dimens.ElevationHigh,
            ) {
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(Dimens.SheetPadding),
                ) {
                    content()
                }
            }
        }
    }
}

/**
 * Imposter Card
 * Wrapper for Cards that supports "Outlined" vs "Filled" styles with expressive press physics.
 */
@Composable
fun ImposterCard(
    modifier: Modifier = Modifier,
    isOutlined: Boolean = true,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.large
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.97f else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "imposterCardScale",
    )
    val scaledModifier = modifier.scale(scale)

    if (isOutlined) {
        val colors = CardDefaults.outlinedCardColors(containerColor = containerColor)
        val border = BorderStroke(Dimens.BorderWidth, borderColor)

        if (onClick != null) {
            OutlinedCard(
                onClick = onClick,
                modifier = scaledModifier,
                shape = shape,
                colors = colors,
                border = border,
                interactionSource = interactionSource,
                content = content,
            )
        } else {
            OutlinedCard(
                modifier = modifier,
                shape = shape,
                colors = colors,
                border = border,
                content = content,
            )
        }
    } else {
        val colors = CardDefaults.cardColors(containerColor = containerColor)

        if (onClick != null) {
            Card(
                onClick = onClick,
                modifier = scaledModifier,
                shape = shape,
                colors = colors,
                interactionSource = interactionSource,
                content = content,
            )
        } else {
            Card(
                modifier = modifier,
                shape = shape,
                colors = colors,
                content = content,
            )
        }
    }
}

@Composable
fun ImpstrPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        shapes = ButtonDefaults.shapesFor(Dimens.ButtonHeight),
        enabled = enabled,
        modifier =
            modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight)
                .defaultMinSize(minHeight = Dimens.TouchTargetMin),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        if (icon != null) {
            Spacer(modifier = Modifier.width(Dimens.SpacingSm))
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconSizeSm),
            )
        }
    }
}
