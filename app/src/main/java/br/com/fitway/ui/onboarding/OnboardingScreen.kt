package br.com.fitway.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.components.CroppedImage
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.ImageCrop
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient

private val OnboardingCrop = ImageCrop(390f, 565f, -411f, -118f, 1210f, 806f)

@Composable
fun OnboardingScreen(onStart: () -> Unit, modifier: Modifier = Modifier) {
    SystemBarsAppearance(lightBackground = true)
    Column(
        modifier
            .fillMaxSize()
            .background(FitWayColors.White),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            CroppedImage(
                image = R.drawable.img_onboarding,
                crop = OnboardingCrop,
                modifier = Modifier.matchParentSize(),
            )
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(193.dp)
                    .figmaGradient(FitWayGradients.OnboardingFade),
            )
            DecorStripe(FitWayColors.Lime, 129.dp, 23.dp, Modifier.align(Alignment.BottomStart).offset(x = (-22).dp, y = (-58).dp))
            DecorStripe(FitWayColors.Purple, 71.dp, 14.dp, Modifier.align(Alignment.BottomEnd).offset(x = 10.dp, y = 9.dp))
            DecorStripe(FitWayColors.Purple, 71.dp, 14.dp, Modifier.align(Alignment.BottomStart).offset(x = (-5).dp, y = (-51).dp))
            DecorStripe(FitWayColors.Lime, 71.dp, 14.dp, Modifier.align(Alignment.TopEnd).offset(x = 17.dp, y = 55.dp))
            DecorStripe(FitWayColors.Purple, 107.dp, 23.dp, Modifier.align(Alignment.TopEnd).offset(y = 32.dp))
        }
        Box(Modifier.fillMaxWidth()) {
            DecorStripe(FitWayColors.Lime, 71.dp, 14.dp, Modifier.offset(x = (-11).dp, y = 63.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(9.dp))
                Text(
                    text = stringResource(R.string.onboarding_title),
                    modifier = Modifier.widthIn(max = 270.dp),
                    style = FitWayType.ScreenTitle,
                    color = FitWayColors.Ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.onboarding_subtitle),
                    style = FitWayType.Lead,
                    color = FitWayColors.Ink.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(39.dp))
                PageIndicator()
                Spacer(Modifier.height(46.dp))
                FitWayButton(
                    text = stringResource(R.string.onboarding_start),
                    onClick = onStart,
                    containerColor = FitWayColors.Ink,
                    contentColor = FitWayColors.White,
                    textStyle = FitWayType.ButtonAlt,
                )
                Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
            }
        }
    }
}

@Composable
private fun DecorStripe(color: Color, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(width, height)
            .background(color),
    )
}

@Composable
private fun PageIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(65.dp, 5.dp)
            .background(FitWayColors.Ink, RoundedCornerShape(5.dp)),
    ) {
        Box(
            Modifier
                .offset(1.dp, 1.dp)
                .size(21.dp, 3.dp)
                .background(FitWayColors.Lime, RoundedCornerShape(5.dp)),
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun OnboardingScreenPreview() {
    FitWayTheme { OnboardingScreen(onStart = {}) }
}
