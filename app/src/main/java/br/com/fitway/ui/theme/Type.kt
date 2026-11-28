package br.com.fitway.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import br.com.fitway.R

val Lato = FontFamily(
    Font(R.font.lato_regular, FontWeight.Normal),
    Font(R.font.lato_medium, FontWeight.Medium),
    Font(R.font.lato_semibold, FontWeight.SemiBold),
    Font(R.font.lato_bold, FontWeight.Bold),
    Font(R.font.lato_extrabold, FontWeight.ExtraBold),
)

val Poppins = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
)

private val CssLineHeight = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

private fun lato(weight: FontWeight, size: Float, lineHeight: Float = size * 1.2f, letterSpacing: Float = 0f) =
    TextStyle(
        fontFamily = Lato,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
        lineHeightStyle = CssLineHeight,
    )

private fun poppins(weight: FontWeight, size: Float, lineHeight: Float = size * 1.5f) =
    TextStyle(
        fontFamily = Poppins,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = 0.sp,
        lineHeightStyle = CssLineHeight,
    )

object FitWayType {
    val ScreenTitle = lato(FontWeight.ExtraBold, 24f)
    val ImageTitle = lato(FontWeight.Bold, 24f)
    val Section = lato(FontWeight.Bold, 18f)
    val SectionTall = lato(FontWeight.Bold, 18f, lineHeight = 24f)
    val SectionLarge = lato(FontWeight.Bold, 20f)
    val CardTitle = lato(FontWeight.Bold, 18f, lineHeight = 28f)
    val Lead = lato(FontWeight.Normal, 15f)
    val Body = lato(FontWeight.Normal, 15f, lineHeight = 22f)
    val Label = lato(FontWeight.SemiBold, 14f)
    val LabelMedium = lato(FontWeight.Medium, 14f, lineHeight = 24f)
    val Placeholder = lato(FontWeight.Normal, 14f)
    val Link = lato(FontWeight.Bold, 14f)
    val ItemTitle = lato(FontWeight.Medium, 16f, lineHeight = 22f)
    val Highlight = lato(FontWeight.SemiBold, 16f)
    val Caption = lato(FontWeight.Normal, 13f)
    val CaptionMedium = lato(FontWeight.Medium, 13f)
    val Counter = lato(FontWeight.SemiBold, 13f, lineHeight = 28f)
    val NavLabel = lato(FontWeight.Medium, 13f, lineHeight = 24f)
    val Tag = lato(FontWeight.Normal, 12f)
    val Chip = lato(FontWeight.Normal, 12f, lineHeight = 18f)
    val Overline = lato(FontWeight.SemiBold, 12f, lineHeight = 25f, letterSpacing = 0.48f)
    val RoundCounter = lato(FontWeight.Medium, 16f, lineHeight = 30f)
    val BigGlyph = lato(FontWeight.SemiBold, 40f, letterSpacing = 1.6f)
    val ButtonAlt = lato(FontWeight.Bold, 16f, lineHeight = 24f)
    val StoryValue = lato(FontWeight.ExtraBold, 44f, lineHeight = 50f)
    val StoryTitle = lato(FontWeight.ExtraBold, 32f, lineHeight = 38f)
    val StoryCaption = lato(FontWeight.SemiBold, 18f, lineHeight = 26f)

    val Button = poppins(FontWeight.SemiBold, 16f, lineHeight = 24f)
    val TopBarTitle = poppins(FontWeight.Medium, 16f, lineHeight = 24f)
    val Metric = poppins(FontWeight.SemiBold, 16f)
    val PlanTitle = poppins(FontWeight.Medium, 16f)
    val PlanSubtitle = poppins(FontWeight.Normal, 13f)
    val PlanTitleSmall = poppins(FontWeight.Medium, 12f)
    val PlanSubtitleSmall = poppins(FontWeight.Normal, 10f)
    val Badge = poppins(FontWeight.Normal, 10f)
    val BadgeTiny = poppins(FontWeight.Normal, 5f)
    val ProgressLabel = poppins(FontWeight.Medium, 8f, lineHeight = 8f)
    val StatCaption = poppins(FontWeight.Normal, 10f, lineHeight = 10f)
    val StatValue = poppins(FontWeight.Medium, 12f, lineHeight = 12f)
    val Timer = poppins(FontWeight.Medium, 48f)
}

private fun TextStyle.inLato() = copy(fontFamily = Lato)

internal val FitWayMaterialTypography = Typography().run {
    copy(
        displayLarge = displayLarge.inLato(),
        displayMedium = displayMedium.inLato(),
        displaySmall = displaySmall.inLato(),
        headlineLarge = headlineLarge.inLato(),
        headlineMedium = headlineMedium.inLato(),
        headlineSmall = headlineSmall.inLato(),
        titleLarge = titleLarge.inLato(),
        titleMedium = titleMedium.inLato(),
        titleSmall = titleSmall.inLato(),
        bodyLarge = bodyLarge.inLato(),
        bodyMedium = bodyMedium.inLato(),
        bodySmall = bodySmall.inLato(),
        labelLarge = labelLarge.inLato(),
        labelMedium = labelMedium.inLato(),
        labelSmall = labelSmall.inLato(),
    )
}
