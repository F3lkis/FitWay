package br.com.fitway.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayType

enum class FitWayTab(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    Home(R.string.tab_home, R.drawable.ic_home, R.drawable.ic_home),
    Explore(R.string.tab_explore, R.drawable.ic_search, R.drawable.ic_search),
    Activity(R.string.tab_activity, R.drawable.ic_stats, R.drawable.ic_stats_filled),
    Profile(R.string.tab_profile, R.drawable.ic_profile, R.drawable.ic_profile),
}

val BottomBarHeight = 64.dp
val BottomBarBottomMargin = 12.dp
val BottomBarSideMargin = 25.dp

@Composable
fun FitWayBottomBar(
    selectedTab: FitWayTab,
    onTabSelected: (FitWayTab) -> Unit,
    modifier: Modifier = Modifier,
    enabledTabs: Set<FitWayTab> = FitWayTab.entries.toSet(),
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BottomBarHeight)
            .background(FitWayColors.Ink, RoundedCornerShape(32.dp))
            .padding(horizontal = 14.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FitWayTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val label = stringResource(tab.label)
            val shape = if (selected) RoundedCornerShape(43.dp) else CircleShape
            val itemModifier = Modifier
                .clip(shape)
                .selectable(
                    selected = selected,
                    enabled = tab in enabledTabs,
                    role = Role.Tab,
                    onClick = { onTabSelected(tab) },
                )
            if (selected) {
                Row(
                    modifier = itemModifier
                        .background(FitWayColors.Lime)
                        .padding(start = 16.dp, end = 19.dp, top = 6.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(tab.selectedIcon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = FitWayColors.Ink,
                    )
                    Text(text = label, style = FitWayType.NavLabel, color = FitWayColors.Ink)
                }
            } else {
                Box(itemModifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(tab.icon),
                        contentDescription = label,
                        modifier = Modifier.size(24.dp),
                        tint = FitWayColors.White,
                    )
                }
            }
        }
    }
}

@Composable
fun BottomBarSpacer(extra: androidx.compose.ui.unit.Dp = 24.dp) {
    Column {
        Spacer(Modifier.height(BottomBarHeight + extra))
        Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(BottomBarBottomMargin)))
    }
}
