package br.com.fitway.ui.explore

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.labelRes
import br.com.fitway.ui.components.BottomBarSpacer
import br.com.fitway.ui.components.InfoTag
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient

data class ExploreBannerUi(
    val id: Long,
    val title: String,
    val imageKey: String?,
)

data class WorkoutTileUi(
    val id: Long,
    val title: String,
    val minutes: Int,
    val level: FitnessLevel,
    val imageKey: String?,
)

enum class ChallengeTone(val container: Color, val content: Color) {
    Lime(FitWayColors.Lime, FitWayColors.Ink),
    Dark(FitWayColors.Ink, FitWayColors.White),
    Light(FitWayColors.White, FitWayColors.Ink),
}

data class ChallengeTileUi(
    val id: Long,
    val title: String,
    @DrawableRes val icon: Int,
    val tone: ChallengeTone,
    val iconTint: Color? = null,
)

data class ExploreUiState(
    val banner: ExploreBannerUi?,
    val bestForYou: List<WorkoutTileUi>,
    val challenges: List<ChallengeTileUi>,
    val warmups: List<WorkoutTileUi>,
)

@Composable
fun ExploreScreen(
    state: ExploreUiState,
    onWorkoutClick: (workoutId: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarsAppearance(lightBackground = true)
    Column(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(statusBarsAtLeast(40.dp)),
    ) {
        state.banner?.let { banner ->
            Banner(
                banner = banner,
                onClick = { onWorkoutClick(banner.id) },
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            Spacer(Modifier.height(24.dp))
        }
        SectionTitle(stringResource(R.string.explore_best_for_you))
        LazyHorizontalGrid(
            rows = GridCells.Fixed(2),
            modifier = Modifier.height(182.dp),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(state.bestForYou, key = { it.id }) { tile ->
                WorkoutTile(tile, width = 194.dp, height = 86.dp, slot = ArtSlot.Tile, onClick = { onWorkoutClick(tile.id) })
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionTitle(stringResource(R.string.explore_challenges))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.challenges, key = { it.id }) { challenge ->
                ChallengeTile(challenge, onClick = { onWorkoutClick(challenge.id) })
            }
        }
        Spacer(Modifier.height(24.dp))
        SectionTitle(stringResource(R.string.explore_warmups))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(state.warmups, key = { it.id }) { tile ->
                WorkoutTile(tile, width = 190.dp, height = 80.dp, slot = ArtSlot.Warmup, onClick = { onWorkoutClick(tile.id) })
            }
        }
        BottomBarSpacer()
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        style = FitWayType.Section,
        color = FitWayColors.Ink,
    )
}

@Composable
private fun Banner(banner: ExploreBannerUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val seeMore = stringResource(R.string.explore_see_more)
    Box(
        modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(23.dp))
            .clickable(role = Role.Button, onClickLabel = seeMore, onClick = onClick),
    ) {
        WorkoutImage(banner.imageKey, ArtSlot.Banner, Modifier.matchParentSize())
        Box(
            Modifier
                .matchParentSize()
                .figmaGradient(FitWayGradients.BannerShade),
        )
        Box(
            Modifier
                .fillMaxHeight()
                .width(230.dp)
                .figmaGradient(FitWayGradients.BannerTextShade),
        )
        Text(
            text = banner.title,
            modifier = Modifier
                .padding(start = 26.dp, top = 26.dp)
                .width(210.dp),
            style = FitWayType.ImageTitle,
            color = FitWayColors.White,
        )
        Row(
            Modifier.padding(start = 26.dp, top = 133.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(seeMore, style = FitWayType.Link, color = FitWayColors.Lime)
            Spacer(Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_chevron_small),
                contentDescription = null,
                modifier = Modifier.scale(scaleX = -1f, scaleY = 1f),
                tint = Color.Unspecified,
            )
        }
    }
}

@Composable
private fun WorkoutTile(tile: WorkoutTileUi, width: Dp, height: Dp, slot: ArtSlot, onClick: () -> Unit) {
    Row(
        Modifier
            .size(width, height)
            .clip(RoundedCornerShape(9.dp))
            .background(FitWayColors.White)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(7.dp),
    ) {
        WorkoutImage(
            imageKey = tile.imageKey,
            slot = slot,
            modifier = Modifier.size(slot.width.dp),
            shape = RoundedCornerShape(6.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(
            Modifier
                .fillMaxHeight()
                .padding(top = 1.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(tile.title, style = FitWayType.Label, color = FitWayColors.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InfoTag(stringResource(R.string.minutes_value_lower, tile.minutes))
                InfoTag(stringResource(tile.level.labelRes()))
            }
        }
    }
}

@Composable
private fun ChallengeTile(challenge: ChallengeTileUi, onClick: () -> Unit) {
    Box(
        Modifier
            .size(110.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(challenge.tone.container)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Image(
            painter = painterResource(challenge.icon),
            contentDescription = null,
            modifier = Modifier
                .padding(start = 38.dp, top = 32.dp)
                .size(72.dp)
                .alpha(0.5f),
            colorFilter = challenge.iconTint?.let { ColorFilter.tint(it) },
        )
        Text(
            text = challenge.title,
            modifier = Modifier.padding(start = 8.dp, top = 54.dp, end = 8.dp),
            style = FitWayType.LabelMedium,
            color = challenge.tone.content,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ExploreScreenPreview() {
    FitWayTheme { ExploreScreen(PreviewData.explore, onWorkoutClick = {}) }
}

@Preview(name = "Banner", group = "Itens do Explorar", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 390)
@Composable
private fun BannerPreview() {
    FitWayTheme { Banner(PreviewData.explore.banner!!, onClick = {}, modifier = Modifier.padding(20.dp)) }
}

@Preview(name = "Melhor para Você e Aquecimentos", group = "Itens do Explorar", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 430)
@Composable
private fun WorkoutTilesPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PreviewData.explore.bestForYou.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    pair.forEach { WorkoutTile(it, width = 194.dp, height = 86.dp, slot = ArtSlot.Tile, onClick = {}) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                PreviewData.explore.warmups.forEach { WorkoutTile(it, width = 190.dp, height = 80.dp, slot = ArtSlot.Warmup, onClick = {}) }
            }
        }
    }
}

@Preview(name = "Desafios", group = "Itens do Explorar", showBackground = true, backgroundColor = 0xFFF7F6FA, widthDp = 520)
@Composable
private fun ChallengeTilesPreview() {
    FitWayTheme {
        Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            PreviewData.explore.challenges.forEach { ChallengeTile(it, onClick = {}) }
        }
    }
}
