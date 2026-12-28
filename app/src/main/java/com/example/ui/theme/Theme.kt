package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class FinanceSemanticColors(
  val income: Color,
  val incomeContainer: Color,
  val expense: Color,
  val expenseContainer: Color,
  val warning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val heroStart: Color,
  val heroEnd: Color,
)

private val LightSemanticColors = FinanceSemanticColors(
  income = EmeraldPrimary,
  incomeContainer = MintContainer,
  expense = CoralExpense,
  expenseContainer = CoralContainer,
  warning = AmberWarning,
  warningContainer = AmberContainer,
  onWarningContainer = AmberOnContainer,
  heroStart = Color(0xFF16A34A),
  heroEnd = Color(0xFF0D9488),
)

private val DarkSemanticColors = FinanceSemanticColors(
  income = EmeraldLight,
  incomeContainer = DarkPrimaryContainer,
  expense = DarkExpense,
  expenseContainer = DarkExpenseContainer,
  warning = DarkWarning,
  warningContainer = DarkWarningContainer,
  onWarningContainer = Color(0xFFFDE68A),
  heroStart = Color(0xFF15803D),
  heroEnd = Color(0xFF0F766E),
)

val LocalFinanceColors = staticCompositionLocalOf { LightSemanticColors }

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = Color.White,
  primaryContainer = MintContainer,
  onPrimaryContainer = ForestOnContainer,
  secondary = TealSecondary,
  onSecondary = Color.White,
  secondaryContainer = TealContainer,
  onSecondaryContainer = TealOnContainer,
  tertiary = AmberWarning,
  onTertiary = Color.White,
  tertiaryContainer = AmberContainer,
  onTertiaryContainer = AmberOnContainer,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  surfaceContainerLowest = Color.White,
  surfaceContainerLow = Color(0xFFF9FDFA),
  surfaceContainer = Color(0xFFF1F9F3),
  surfaceContainerHigh = Color(0xFFE7F3EA),
  surfaceContainerHighest = Color(0xFFDCECE0),
  outline = LightOutline,
  outlineVariant = LightOutlineVariant,
  error = CoralExpense,
  onError = Color.White,
  errorContainer = CoralContainer,
  onErrorContainer = CoralOnContainer,
)

private val DarkColorScheme = darkColorScheme(
  primary = EmeraldLight,
  onPrimary = Color(0xFF052E16),
  primaryContainer = DarkPrimaryContainer,
  onPrimaryContainer = DarkOnPrimaryContainer,
  secondary = Color(0xFF2DD4BF),
  onSecondary = Color(0xFF042F2E),
  secondaryContainer = Color(0xFF134E4A),
  onSecondaryContainer = Color(0xFFCCFBF1),
  tertiary = DarkWarning,
  onTertiary = Color(0xFF451A03),
  tertiaryContainer = DarkWarningContainer,
  onTertiaryContainer = Color(0xFFFDE68A),
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkOnSurfaceVariant,
  surfaceContainerLowest = Color(0xFF08100C),
  surfaceContainerLow = Color(0xFF101C15),
  surfaceContainer = Color(0xFF14241C),
  surfaceContainerHigh = Color(0xFF1B2F25),
  surfaceContainerHighest = Color(0xFF233B2F),
  outline = DarkOutline,
  outlineVariant = DarkOutlineVariant,
  error = DarkExpense,
  onError = Color(0xFF450A0A),
  errorContainer = DarkExpenseContainer,
  onErrorContainer = Color(0xFFFECACA),
)

val AppShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SoChiTieuTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

  CompositionLocalProvider(LocalFinanceColors provides semanticColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = AppTypography,
      shapes = AppShapes,
      content = content,
    )
  }
}

object FinanceTheme {
  val colors: FinanceSemanticColors
    @Composable get() = LocalFinanceColors.current
}
