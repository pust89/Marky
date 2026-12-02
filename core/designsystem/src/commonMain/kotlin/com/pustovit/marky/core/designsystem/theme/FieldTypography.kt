package com.pustovit.marky.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.figtree_bold
import marky.core.designsystem.generated.resources.figtree_italic
import marky.core.designsystem.generated.resources.figtree_regular
import marky.core.designsystem.generated.resources.figtree_semibold
import marky.core.designsystem.generated.resources.ibm_plex_mono_regular
import org.jetbrains.compose.resources.Font

object FieldFonts {
    val sans: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.figtree_regular, FontWeight.Normal, FontStyle.Normal),
            Font(Res.font.figtree_italic, FontWeight.Normal, FontStyle.Italic),
            Font(Res.font.figtree_semibold, FontWeight.SemiBold, FontStyle.Normal),
            Font(Res.font.figtree_bold, FontWeight.Bold, FontStyle.Normal),
        )

    val mono: FontFamily
        @Composable get() = FontFamily(
            Font(Res.font.ibm_plex_mono_regular, FontWeight.Normal, FontStyle.Normal),
        )
}

object FieldTypography {
    val listTitle: TextStyle
        @Composable get() = sans(
            size = 34.sp,
            lineHeight = 40.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.03).em,
        )

    val documentTitle: TextStyle
        @Composable get() = sans(
            size = 30.sp,
            lineHeight = 34.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.03).em,
        )

    val heading1: TextStyle
        @Composable get() = sans(
            size = 22.sp,
            lineHeight = 28.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.02).em,
            color = LocalFieldColors.current.sageText,
        )

    val heading2: TextStyle
        @Composable get() = sans(
            size = 18.sp,
            lineHeight = 24.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.02).em,
            color = LocalFieldColors.current.ink,
        )

    val heading3: TextStyle
        @Composable get() = sans(
            size = 16.sp,
            lineHeight = 22.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.02).em,
            color = LocalFieldColors.current.sageText,
        )

    val body: TextStyle
        @Composable get() = sans(
            size = 16.5.sp,
            lineHeight = 25.sp,
            weight = FontWeight.Normal,
        )

    val cardTitle: TextStyle
        @Composable get() = sans(
            size = 17.sp,
            lineHeight = 22.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = (-0.02).em,
        )

    val preview: TextStyle
        @Composable get() = sans(
            size = 14.sp,
            lineHeight = 19.sp,
            weight = FontWeight.Normal,
            color = LocalFieldColors.current.ink2,
        )

    val meta: TextStyle
        @Composable get() = sans(
            size = 12.sp,
            lineHeight = 16.sp,
            weight = FontWeight.SemiBold,
            color = LocalFieldColors.current.sageText,
        )

    val sectionLabel: TextStyle
        @Composable get() = sans(
            size = 13.sp,
            lineHeight = 16.sp,
            weight = FontWeight.SemiBold,
            letterSpacing = 0.02.em,
            color = LocalFieldColors.current.sageText,
        )

    val code: TextStyle
        @Composable get() = TextStyle(
            fontFamily = FieldFonts.mono,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 20.sp,
        )

    val button: TextStyle
        @Composable get() = sans(
            size = 16.sp,
            weight = FontWeight.SemiBold,
        )
}

@Composable
private fun sans(
    size: TextUnit,
    weight: FontWeight,
    lineHeight: TextUnit = TextUnit.Unspecified,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    color: Color = Color.Unspecified,
): TextStyle = TextStyle(
    fontFamily = FieldFonts.sans,
    fontWeight = weight,
    fontSize = size,
    lineHeight = lineHeight,
    letterSpacing = letterSpacing,
    color = color,
)
