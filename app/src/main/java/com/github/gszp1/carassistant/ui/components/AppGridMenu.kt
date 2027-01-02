package com.github.gszp1.carassistant.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.gszp1.carassistant.launcher.DefaultAppRole
import com.github.gszp1.carassistant.launcher.DefaultApps
import com.github.gszp1.carassistant.launcher.GridApp
import com.github.gszp1.carassistant.launcher.GridApps
import com.github.gszp1.carassistant.launcher.rememberAppIcon
import com.github.gszp1.carassistant.ui.theme.CarAssistantTheme
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import com.github.gszp1.carassistant.ui.theme.Styles

private const val GridPanelAlpha = 0.78f
private val GridPanelOrigin = TransformOrigin(0.5f, 0f)
private val ScreenInsetVertical = 40.dp
private val ScreenInsetHorizontal = 72.dp
private val BandSpacing = 16.dp
private val TileSpacing = 16.dp
private val TileCorner = 16.dp
private val TileBorder = 2.dp
private val MinTileSize = 32.dp
private const val AddIconFraction = 0.4f
private const val VisibleRows = 2
private const val PortraitColumns = 2

internal const val AddAppDescription = "Add application"

internal const val AppGridTitle = "Applications"

internal const val RemoveAppHint = "Hold an application to remove it"

@Composable
fun AppGridMenu(
    visible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    grid: GridApps = GridApps.Empty,
    onLaunchApp: (GridApp) -> Unit = {},
    defaultApps: DefaultApps = DefaultApps.Initial,
) {
    var pickerVisible by rememberSaveable { mutableStateOf(false) }
    var defaultAppPickerVisible by rememberSaveable { mutableStateOf(false) }
    var chosenRole by rememberSaveable { mutableStateOf(DefaultAppRole.NAVIGATION) }

    DrivePopup(
        visible = visible,
        onDismiss = onDismiss,
        label = "AppGridMenu",
        modifier = Modifier.fillMaxSize(),
        alignment = Alignment.Center,
        transformOrigin = GridPanelOrigin,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .dismissOnTap(onDismiss)
                .padding(
                    horizontal = ScreenInsetHorizontal,
                    vertical = ScreenInsetVertical,
                ),
        ) {
            AppGridPanel(
                modifier = modifier.fillMaxSize(),
                palette = palette,
                apps = grid.pinned,
                onAddApp = {
                    grid.refreshAvailable()
                    pickerVisible = true
                },
                onLaunchApp = onLaunchApp,
                onRemoveApp = grid::remove,
                footer = {
                    DefaultAppButtons(
                        defaultApps = defaultApps,
                        onChooseApp = { role ->
                            defaultApps.refreshAvailable()
                            chosenRole = role
                            defaultAppPickerVisible = true
                        },
                        palette = palette,
                    )
                },
            )
        }
    }

    AppPickerMenu(
        visible = visible && pickerVisible,
        onDismiss = { pickerVisible = false },
        palette = palette,
        apps = grid.available,
        onPickApp = { app ->
            grid.add(app)
            pickerVisible = false
        },
    )

    AppPickerMenu(
        visible = visible && defaultAppPickerVisible,
        onDismiss = { defaultAppPickerVisible = false },
        palette = palette,
        title = "Default ${chosenRole.label.lowercase()} application",
        apps = defaultApps.available(chosenRole),
        selectedApp = defaultApps.selected(chosenRole),
        onPickApp = { app ->
            defaultApps.select(chosenRole, app)
            defaultAppPickerVisible = false
        },
    )
}

@Composable
private fun AppGridPanel(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    apps: List<GridApp> = emptyList(),
    onAddApp: () -> Unit = {},
    onLaunchApp: (GridApp) -> Unit = {},
    onRemoveApp: (GridApp) -> Unit = {},
    footer: @Composable () -> Unit = {},
) {
    DrivePanel(
        modifier = modifier.dismissOnTap {},
        palette = palette,
        alpha = GridPanelAlpha,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PanelPadding),
            verticalArrangement = Arrangement.spacedBy(BandSpacing),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = AppGridTitle,
                    color = palette.barLabel,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleLarge,
                )
                if (apps.isNotEmpty()) {
                    Text(
                        text = RemoveAppHint,
                        color = palette.barLabel,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
            AppTileGrid(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                apps = apps,
                onAddApp = onAddApp,
                onLaunchApp = onLaunchApp,
                onRemoveApp = onRemoveApp,
                palette = palette,
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                footer()
            }
        }
    }
}

@Composable
private fun AppTileGrid(
    modifier: Modifier = Modifier,
    apps: List<GridApp> = emptyList(),
    onAddApp: () -> Unit = {},
    onLaunchApp: (GridApp) -> Unit = {},
    onRemoveApp: (GridApp) -> Unit = {},
    palette: DrivePalette = LocalDrivePalette.current,
) {
    BoxWithConstraints(modifier) {
        val columns = if (isPortrait()) PortraitColumns else columnsFor(maxWidth, tileSizeFor(maxHeight))
        val tileSize = if (isPortrait()) tileSizeAcross(maxWidth, columns) else tileSizeFor(maxHeight)
        val rows = ((apps.size + 1) + columns - 1) / columns
        VerticalPager(
            state = rememberPagerState { rows },
            modifier = Modifier
                .width(tileSize * columns + TileSpacing * (columns - 1))
                .fillMaxHeight()
                .align(Alignment.Center),
            pageSize = PageSize.Fixed(tileSize),
            pageSpacing = TileSpacing,
        ) { row ->
            TileRow(
                first = row * columns,
                last = minOf((row + 1) * columns, apps.size + 1) - 1,
                apps = apps,
                tileSize = tileSize,
                onAddApp = onAddApp,
                onLaunchApp = onLaunchApp,
                onRemoveApp = onRemoveApp,
                palette = palette,
            )
        }
    }
}

private fun tileSizeFor(available: Dp): Dp =
    ((available - TileSpacing * (VisibleRows - 1)) / VisibleRows).coerceAtLeast(MinTileSize)

private fun columnsFor(available: Dp, tileSize: Dp): Int =
    ((available + TileSpacing) / (tileSize + TileSpacing)).toInt().coerceAtLeast(1)

private fun tileSizeAcross(available: Dp, columns: Int): Dp =
    ((available - TileSpacing * (columns - 1)) / columns).coerceAtLeast(MinTileSize)

@Composable
private fun TileRow(
    first: Int,
    last: Int,
    apps: List<GridApp>,
    tileSize: Dp,
    onAddApp: () -> Unit,
    onLaunchApp: (GridApp) -> Unit,
    onRemoveApp: (GridApp) -> Unit,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(TileSpacing),
    ) {
        (first..last).forEach { index ->
            val app = apps.getOrNull(index)
            if (app == null) {
                AddTile(onClick = onAddApp, tileSize = tileSize, palette = palette)
            } else {
                AppTile(
                    app = app,
                    tileSize = tileSize,
                    onClick = { onLaunchApp(app) },
                    onLongClick = { onRemoveApp(app) },
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun AppTile(
    app: GridApp,
    tileSize: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Surface(
        modifier = Modifier
            .size(tileSize)
            .combinedClickable(onLongClick = onLongClick, onClick = onClick),
        shape = RoundedCornerShape(TileCorner),
        color = Color.Transparent,
        contentColor = palette.iconAccent,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            AppIcon(
                packageName = app.packageName,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f),
            )
            Text(
                text = app.label,
                color = palette.barLabel,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
internal fun AppIcon(
    packageName: String,
    modifier: Modifier = Modifier,
) {
    val icon = rememberAppIcon(packageName)
    if (icon == null) {
        Icon(
            imageVector = Icons.Default.Apps,
            contentDescription = null,
            modifier = modifier,
        )
    } else {
        Image(
            bitmap = icon,
            contentDescription = null,
            modifier = modifier,
        )
    }
}

@Composable
private fun AddTile(
    onClick: () -> Unit,
    tileSize: Dp,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(tileSize),
        shape = RoundedCornerShape(TileCorner),
        color = Color.Transparent,
        contentColor = palette.iconAccent,
        border = BorderStroke(TileBorder, palette.barCenter),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = AddAppDescription,
                modifier = Modifier.size(tileSize * AddIconFraction),
            )
        }
    }
}

@Preview(
    name = "App grid – night",
    widthDp = 960,
    heightDp = 540,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
)
@Preview(
    name = "App grid – day",
    widthDp = 960,
    heightDp = 540,
    uiMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL,
)
@Composable
private fun AppGridPanelPreview() {
    CarAssistantTheme(style = Styles.AQUAMARINE) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = ScreenInsetHorizontal,
                    vertical = ScreenInsetVertical,
                ),
        ) {
            AppGridPanel(modifier = Modifier.fillMaxSize())
        }
    }
}
