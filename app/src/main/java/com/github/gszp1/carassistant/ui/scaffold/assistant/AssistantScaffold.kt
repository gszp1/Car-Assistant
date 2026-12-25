package com.github.gszp1.carassistant.ui.scaffold.assistant

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.github.gszp1.carassistant.ui.scaffold.drive.driveContentBackground
import com.github.gszp1.carassistant.ui.theme.CarAssistantTheme
import com.github.gszp1.carassistant.ui.theme.DrivePalette
import com.github.gszp1.carassistant.ui.theme.LocalDrivePalette
import com.github.gszp1.carassistant.ui.theme.Styles

private const val TopBarWeight = 0.075f
private const val NavBarWeight = 0.075f
private const val ContentWeight = 1f - TopBarWeight - NavBarWeight

private const val NightMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL
private const val DayMode = Configuration.UI_MODE_NIGHT_NO or Configuration.UI_MODE_TYPE_NORMAL

@Composable
fun AssistantScaffold(
    modifier: Modifier = Modifier,
    palette: DrivePalette = LocalDrivePalette.current,
    menuItems: (AssistantTab) -> List<AssistantMenuItem> = { emptyList() },
    onBack: (() -> Unit)? = null,
    content: @Composable (AssistantTab) -> Unit = { tab -> AssistantTabLabel(tab) },
) {
    var selectedTab by rememberSaveable { mutableStateOf(AssistantTab.STATISTICS) }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .driveContentBackground(palette)
                .padding(innerPadding),
        ) {
            AssistantTopBar(
                tab = selectedTab,
                modifier = Modifier.weight(TopBarWeight),
                palette = palette,
                menuItems = menuItems(selectedTab),
                onBack = onBack,
            )
            Box(
                modifier = Modifier
                    .weight(ContentWeight)
                    .fillMaxWidth(),
            ) {
                content(selectedTab)
            }
            AssistantNavBar(
                modifier = Modifier.weight(NavBarWeight),
                palette = palette,
                selected = selectedTab,
                onSelect = { tab -> selectedTab = tab },
            )
        }
    }
}

@Composable
internal fun AssistantTabLabel(
    tab: AssistantTab,
    palette: DrivePalette = LocalDrivePalette.current,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = tab.label,
            color = palette.iconAccent,
            style = MaterialTheme.typography.headlineMedium,
        )
    }
}

@Preview(name = "Style – aquamarine – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Style – aquamarine – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun AssistantScaffoldAquamarinePreview() = AssistantScaffoldPreview(Styles.AQUAMARINE)

@Preview(name = "Style – amber shift – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Style – amber shift – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun AssistantScaffoldAmberShiftPreview() = AssistantScaffoldPreview(Styles.AMBER_SHIFT)

@Preview(name = "Style – emerald core – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Style – emerald core – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun AssistantScaffoldEmeraldCorePreview() = AssistantScaffoldPreview(Styles.EMERALD_CORE)

@Preview(name = "Style – ruby dynamic – night", widthDp = 960, heightDp = 540, uiMode = NightMode)
@Preview(name = "Style – ruby dynamic – day", widthDp = 960, heightDp = 540, uiMode = DayMode)
@Composable
private fun AssistantScaffoldRubyDynamicPreview() = AssistantScaffoldPreview(Styles.RUBY_DYNAMIC)

@Composable
private fun AssistantScaffoldPreview(style: Styles) {
    CarAssistantTheme(style = style) {
        AssistantScaffold()
    }
}
