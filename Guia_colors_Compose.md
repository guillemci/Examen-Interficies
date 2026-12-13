# Gestió de colors en Composables propis

Manual pràctic de Jetpack Compose · Material 3 · Kotlin

## 1. La idea principal: separar el color de la seva funció

Quan crees una targeta, una insígnia o un botó propi, no pensis només «vull blau». Pensa «necessito un color de fons, un color de contingut i un color de vora». Això permet canviar l'aparença sense modificar l'estructura del component.

Un `Color` és un valor; `Modifier.background()` pinta un fons; `Text(color = ...)` pinta el text; `Icon(tint = ...)` tenyeix una icona. No són intercanviables.

## 2. D'on obtenim els colors?

| Sintaxi | Quan utilitzar-la |
|---|---|
| `Color.Red` | Proves ràpides o colors explícits |
| `Color(0xFF2196F3)` | Color hexadecimal concret |
| `BlauMarca` | Constant pròpia reutilitzable |
| `MaterialTheme.colorScheme.primary` | Color semàntic del tema actual |
| `colorResource(R.color.blau)` | Recurs XML existent |
| `color.copy(alpha = 0.5f)` | Variant transparent |

### Hexadecimal

```kotlin
val blau = Color(0xFF2196F3)
val blauTransparent = Color(0x802196F3)
```

El format és `0xAARRGGBB`: AA és l'opacitat, RR el vermell, GG el verd i BB el blau. FF significa totalment opac; 00, transparent. `Color.Transparent` és un color transparent, no una ordre per recuperar el color del tema.

## 3. Quins colors de MaterialTheme utilitzar?

`MaterialTheme.colorScheme` retorna l'esquema actiu. Els noms representen funcions visuals, no colors concrets. `primary` pot ser blau en un tema i lila en un altre.

| Fons | Contingut corresponent | Ús |
|---|---|---|
| `primary` | `onPrimary` | Acció principal destacada |
| `primaryContainer` | `onPrimaryContainer` | Targeta o selecció destacada menys intensa |
| `secondary` | `onSecondary` | Accions secundàries |
| `secondaryContainer` | `onSecondaryContainer` | Etiquetes i seleccions secundàries |
| `tertiary` | `onTertiary` | Accent complementari |
| `tertiaryContainer` | `onTertiaryContainer` | Contenidor d'accent |
| `surface` | `onSurface` | Superfícies normals |
| `surfaceContainer` | `onSurface` | Targetes i agrupacions |
| `surfaceContainerLow` / `High` | `onSurface` | Diferents nivells de superfície |
| `error` | `onError` | Error destacat |
| `errorContainer` | `onErrorContainer` | Missatge d'error amb fons suau |
| `background` | `onBackground` | Fons general (rols antics; es prefereix surface en dissenys nous) |
| `inverseSurface` | `inverseOnSurface` | Superfície de contrast invertit |

Altres rols: `onSurfaceVariant` per text o icones secundàries, `outline` per vores visibles, `outlineVariant` per separadors subtils, `scrim` per enfosquir el fons d'un diàleg.

**Regla:** combina els colors de fons amb el seu `on...` corresponent. No assumeixis que el text ha de ser blanc o negre. Els colors personalitzats necessiten comprovar el contrast.

## 4. On definir els colors?

### 4.1. Fora de la funció: constants independents del tema

Fitxer `ui/theme/Color.kt`:

```kotlin
val BlauMarca = Color(0xFF1565C0)
val VerdCorrecte = Color(0xFF146C43)
```

Es poden importar des de qualsevol fitxer. No s'incorporen automàticament a MaterialTheme. Són adequats per a identitat visual o colors de domini, com els tipus d'una carta Pokémon. No canviaran automàticament amb el mode fosc.

### 4.2. Dins de la funció: decisions internes

```kotlin
@Composable
fun Avis(text: String, error: Boolean) {
    val esquema = MaterialTheme.colorScheme
    val fons = if (error) esquema.errorContainer
               else esquema.surfaceContainer
    val contingut = if (error) esquema.onErrorContainer
                    else esquema.onSurface

    Surface(color = fons, contentColor = contingut) {
        Text(text, Modifier.padding(12.dp))
    }
}
```

Defineix els colors al principi del cos quan depenen de l'estat o del tema. No cal `remember`: són valors derivats i barats de calcular. Si canvia `error` o el tema, Compose pot actualitzar el component.

### 4.3. Als paràmetres: colors personalitzables

```kotlin
@Composable
fun Etiqueta(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = contentColorFor(containerColor)
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(text, Modifier.padding(8.dp))
    }
}
```

Crides:

```kotlin
Etiqueta("Normal")
Etiqueta("Error", containerColor = MaterialTheme.colorScheme.errorContainer)
Etiqueta("Especial", containerColor = Color.Yellow, contentColor = Color.Black)
```

Els paràmetres obligatoris van primer, després `modifier` i els opcionals. Un valor per defecte pot consultar MaterialTheme perquè la funció és `@Composable`. `contentColorFor()` busca el rol de contingut corresponent a un color conegut de l'esquema; si no el troba, la versió composable recupera `LocalContentColor.current`. No calcula automàticament el contrast d'un hexadecimal arbitrari.

## 5. Com aplicar cada color

```kotlin
Box(
    modifier = Modifier
        .clip(RoundedCornerShape(12.dp))
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .border(1.dp, MaterialTheme.colorScheme.outline,
            RoundedCornerShape(12.dp))
        .padding(16.dp)
) {
    Text("Hola", color = MaterialTheme.colorScheme.onSurface)
}
```

| Element | Paràmetre o modificador |
|---|---|
| Box, Row, Column | `Modifier.background(color)` |
| Text | `color = color` |
| Icon | `tint = color` |
| Vora | `Modifier.border(width, color, shape)` |
| Surface | `color`, `contentColor`, `border` |
| Button | `colors = ButtonDefaults.buttonColors(...)` |
| Card | `colors = CardDefaults.cardColors(...)` |
| Switch | `colors = SwitchDefaults.colors(...)` |
| TextField | `colors = TextFieldDefaults.colors(...)` |
| Scaffold | `containerColor`, `contentColor` |

L'ordre dels modificadors importa: `background().padding()` pinta també l'espai del padding; `padding().background()` deixa l'espai exterior sense pintar. `background(color, shape)` dibuixa una forma però no retalla necessàriament els fills; `clip(shape)` sí.

## 6. Surface i LocalContentColor

`Modifier.background()` no comunica als fills quin color de text han d'utilitzar. `Surface` sí que proporciona un color de contingut mitjançant `LocalContentColor`.

```kotlin
Surface(
    color = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary
) {
    Row(Modifier.padding(12.dp)) {
        Icon(Icons.Default.Add, contentDescription = null)
        Text("Afegir")
    }
}
```

Text i Icon de Material 3 poden heretar aquest color si no se'ls indica un altre explícitament. Una icona decorativa pot tenir `contentDescription = null`; una icona que comunica informació necessita una descripció adequada.

També pots proporcionar-lo manualment:

```kotlin
CompositionLocalProvider(LocalContentColor provides Color.White) {
    Text("Text blanc")
}
```

Això no pinta cap fons. Per a un contenidor Material, normalment és més senzill utilitzar Surface.

## 7. Components Material: els Defaults

Els components prefabricats tenen colors per a diferents estats. No pintis el fons d'un Button amb `Modifier.background()` esperant substituir-ne el color intern.

```kotlin
Button(
    onClick = {},
    enabled = true,
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
) { Text("Desar") }
```

```kotlin
Card(colors = CardDefaults.cardColors(
    containerColor = MaterialTheme.colorScheme.secondaryContainer,
    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
)) { Text("Informació", Modifier.padding(16.dp)) }
```

```kotlin
Switch(
    checked = activat,
    onCheckedChange = onActivatChange,
    colors = SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    )
)
```

En un TextField pots configurar `focusedContainerColor`, `unfocusedContainerColor`, `focusedIndicatorColor`, `unfocusedIndicatorColor`, `cursorColor`, `errorIndicatorColor`, entre altres. Si només canvies un paràmetre, els altres conserven els valors per defecte.

## 8. Crear els teus propis Defaults

Quan un component necessita molts colors, agrupa'ls en una classe. Aquest patró imita els Defaults de Material 3.

```kotlin
data class InsigniaColors(
    val containerColor: Color,
    val contentColor: Color,
    val borderColor: Color
)

object InsigniaDefaults {
    @Composable
    fun colors(
        containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
        contentColor: Color = contentColorFor(containerColor),
        borderColor: Color = MaterialTheme.colorScheme.outline
    ): InsigniaColors = InsigniaColors(
        containerColor, contentColor, borderColor
    )
}

@Composable
fun Insignia(
    text: String,
    modifier: Modifier = Modifier,
    colors: InsigniaColors = InsigniaDefaults.colors()
) {
    Surface(
        modifier = modifier,
        color = colors.containerColor,
        contentColor = colors.contentColor,
        border = BorderStroke(1.dp, colors.borderColor),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text, Modifier.padding(12.dp))
    }
}
```

```kotlin
Insignia("Llegenda", colors = InsigniaDefaults.colors(
    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
    borderColor = MaterialTheme.colorScheme.tertiary
))
```

Si a classe no podeu utilitzar `object`, substitueix `InsigniaDefaults.colors()` per una funció composable de nivell superior `insigniaColors()`. Per a dos colors simples, no cal crear una classe: els paràmetres individuals són suficients.

## 9. Colors segons l'estat i State Hoisting

```kotlin
@Composable
fun Opcio(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esquema = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = if (selected) esquema.primaryContainer else esquema.surface,
        contentColor = if (selected) esquema.onPrimaryContainer else esquema.onSurface,
        border = BorderStroke(1.dp,
            if (selected) esquema.primary else esquema.outlineVariant)
    ) {
        Text(if (selected) "✓ $text" else text, Modifier.padding(12.dp))
    }
}

@Composable
fun ExempleOpcio() {
    var seleccionat by remember { mutableStateOf(false) }
    Opcio("Preferit", seleccionat, { seleccionat = !seleccionat })
}
```

L'estat es guarda al pare. El component rep el valor i comunica el clic. No guardis un segon estat per al color: deriva'l de `selected`. El símbol també indica la selecció, de manera que no depèn únicament del color.

Per animar una transició opcionalment:

```kotlin
val fons by animateColorAsState(
    targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surface,
    label = "fons"
)
```

## 10. Configurar el tema clar i fosc

`Color.kt` defineix els valors; `Theme.kt` els assigna a rols semàntics. `Type.kt` defineix tipografia, no els colors generals.

```kotlin
private val Clar = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4E3FF),
    onPrimaryContainer = Color(0xFF001C39)
)
private val Fosc = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF00315D),
    primaryContainer = Color(0xFF004785),
    onPrimaryContainer = Color(0xFFD4E3FF)
)

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Fosc else Clar,
        content = content
    )
}
```

A `setContent { AppTheme { App() } }`, tots els composables descendents poden consultar el tema. Aquest exemple només personalitza quatre rols; en una aplicació real convé definir un esquema coherent complet. Els colors dinàmics d'Android 12+ poden substituir l'esquema si els actives amb `dynamicLightColorScheme(context)` o `dynamicDarkColorScheme(context)`.

### Colors de domini que no encaixen a Material

Material 3 no té un rol `success` ni un rol `pokemonFire`. No reutilitzis `error` per representar foc si no és un error. Pots definir una paleta pròpia amb variants clares i fosques i passar-la com a paràmetre, o proporcionar-la amb un CompositionLocal si molts components la necessiten.

## 11. Recursos XML i transparència

`res/values/colors.xml`:

```xml
<resources>
    <color name="blau_marca">#1565C0</color>
</resources>
```

```kotlin
val blau = colorResource(R.color.blau_marca)
val suau = blau.copy(alpha = 0.2f)
```

Importa la classe `R` del teu projecte, no `android.R`. Pots definir variants a `res/values-night/colors.xml`. `copy(alpha = ...)` modifica l'opacitat del color, mentre que `Modifier.alpha()` afecta visualment el component complet, inclosos els fills. Per a degradats, utilitza `Modifier.background(Brush.horizontalGradient(listOf(color1, color2)))`.

## 12. Imports de consulta

```kotlin
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
```

Els fragments són independents i assumeixen les dependències de Compose Material 3 i, quan cal, Material Icons. No s'han compilat en un projecte Android; alguns rols de superfície requereixen una versió relativament recent de Material 3.

## 13. Resum: com decidir ràpidament

- Color normal del tema: `MaterialTheme.colorScheme`.
- Color fix reutilitzat: constant a `Color.kt`.
- Color dependent de l'estat: `val` dins del composable.
- Color que el pare ha de poder canviar: paràmetre amb valor per defecte.
- Molts colors relacionats: classe de colors i Defaults.
- Contenidor amb text i icones: `Surface` amb `color` i `contentColor`.
- Component Material prefabricat: els seus `Defaults`.
- No utilitzis `remember` per guardar colors derivats del tema sense necessitat.
- Prova sempre el component en mode clar i fosc, amb estats seleccionat, normal i desactivat quan correspongui.
