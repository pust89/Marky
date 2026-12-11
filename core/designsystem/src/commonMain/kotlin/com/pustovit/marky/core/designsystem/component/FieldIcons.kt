package com.pustovit.marky.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import marky.core.designsystem.generated.resources.Res
import marky.core.designsystem.generated.resources.ic_back
import marky.core.designsystem.generated.resources.ic_delete
import marky.core.designsystem.generated.resources.ic_export
import marky.core.designsystem.generated.resources.ic_import
import marky.core.designsystem.generated.resources.ic_more
import marky.core.designsystem.generated.resources.ic_note
import marky.core.designsystem.generated.resources.ic_pin
import marky.core.designsystem.generated.resources.ic_plus
import marky.core.designsystem.generated.resources.ic_search
import marky.core.designsystem.generated.resources.ic_settings
import marky.core.designsystem.generated.resources.ic_sun
import marky.core.designsystem.generated.resources.ic_tasks
import org.jetbrains.compose.resources.painterResource

object FieldIcons {
    val Search: Painter @Composable get() = painterResource(Res.drawable.ic_search)
    val Import: Painter @Composable get() = painterResource(Res.drawable.ic_import)
    val Export: Painter @Composable get() = painterResource(Res.drawable.ic_export)
    val Back: Painter @Composable get() = painterResource(Res.drawable.ic_back)
    val More: Painter @Composable get() = painterResource(Res.drawable.ic_more)
    val Plus: Painter @Composable get() = painterResource(Res.drawable.ic_plus)
    val Pin: Painter @Composable get() = painterResource(Res.drawable.ic_pin)
    val Delete: Painter @Composable get() = painterResource(Res.drawable.ic_delete)
    val Note: Painter @Composable get() = painterResource(Res.drawable.ic_note)
    val Tasks: Painter @Composable get() = painterResource(Res.drawable.ic_tasks)
    val Sun: Painter @Composable get() = painterResource(Res.drawable.ic_sun)
    val Settings: Painter @Composable get() = painterResource(Res.drawable.ic_settings)
}
