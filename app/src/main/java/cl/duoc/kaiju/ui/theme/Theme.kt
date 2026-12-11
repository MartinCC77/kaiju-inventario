package cl.duoc.kaiju.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = KaijuVerdeOscuro,
    onPrimary = KaijuSobreVerdeOscuro,
    primaryContainer = KaijuVerdeContenedorOscuro,
    onPrimaryContainer = KaijuVerdeContenedor,
    secondary = KaijuGrisVerdeOscuro,
    onSecondary = KaijuSobreGrisVerdeOscuro,
    secondaryContainer = KaijuGrisVerdeContenedorOscuro,
    onSecondaryContainer = KaijuGrisVerdeContenedor,
    tertiary = KaijuNaranjaOscuro,
    onTertiary = KaijuSobreNaranjaOscuro,
    tertiaryContainer = KaijuNaranjaContenedorOscuro,
    onTertiaryContainer = KaijuNaranjaContenedor,
    background = KaijuFondoOscuro,
    onBackground = KaijuTextoOscuro,
    surface = KaijuFondoOscuro,
    onSurface = KaijuTextoOscuro,
    surfaceVariant = KaijuTextoVariante,
    onSurfaceVariant = KaijuBordeSuave,
    outline = KaijuBordeOscuro,
    outlineVariant = KaijuTextoVariante,
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF252C27),
    surfaceContainerHighest = Color(0xFF303631)
)

private val LightColorScheme = lightColorScheme(
    primary = KaijuVerde,
    onPrimary = Color.White,
    primaryContainer = KaijuVerdeContenedor,
    onPrimaryContainer = KaijuSobreVerdeContenedor,
    secondary = KaijuGrisVerde,
    onSecondary = Color.White,
    secondaryContainer = KaijuGrisVerdeContenedor,
    onSecondaryContainer = KaijuSobreGrisVerdeContenedor,
    tertiary = KaijuNaranja,
    onTertiary = Color.White,
    tertiaryContainer = KaijuNaranjaContenedor,
    onTertiaryContainer = KaijuSobreNaranjaContenedor,
    background = KaijuFondo,
    onBackground = KaijuTexto,
    surface = KaijuFondo,
    onSurface = KaijuTexto,
    surfaceVariant = KaijuSuperficieVariante,
    onSurfaceVariant = KaijuTextoVariante,
    outline = KaijuBorde,
    outlineVariant = KaijuBordeSuave,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainer = Color(0xFFEAF0E9),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDFE4DD)
)

@Composable
fun KaijuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // false: se usa SIEMPRE la paleta propia de Kaiju, sin importar el fondo de pantalla del celular
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}