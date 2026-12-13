# Material 3: components predefinits i personalització

Manual de consulta de Jetpack Compose · Kotlin · DAM2

## 1. Com es personalitza un component?

Un component Material 3 ja incorpora una aparença, comportament, accessibilitat i valors per defecte. No cal reconstruir-lo amb Box i clickable només per canviar-ne el color.

```kotlin
Button(onClick = { /* acció */ }) { Text("Desar") }
```

La personalització té cinc nivells:

| Mecanisme | Què controla |
|---|---|
| `MaterialTheme` | Estil general de l'aplicació |
| `modifier` | Mida, posició, espai exterior i altres modificacions |
| `colors`, `shape`, `elevation`, `border` | Aparença interna del component |
| `enabled`, `selected`, `checked`, `value` | Estat i comportament |
| Slots com `content`, `label`, `icon` | Composables que es dibuixen a l'interior |

### Imports comuns

```kotlin
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
```

Amb un Compose BOM configurat, la dependència és `implementation("androidx.compose.material3:material3")`. Per a les icones clàssiques, si el projecte no les inclou, afegeix `implementation("androidx.compose.material:material-icons-extended")` amb una versió compatible. Les icones no impliquen que hagis d'importar els components de Material 2.

Els fragments següents s'han d'utilitzar dins d'una funció `@Composable`, excepte les declaracions completes de funcions. Algunes API requereixen `@OptIn(ExperimentalMaterial3Api::class)` segons la versió. No són signatures exhaustives.

## 2. Defaults: què són i com s'utilitzen?

`ButtonDefaults`, `CardDefaults` i similars són objectes que ofereixen fàbriques i valors de configuració. Per exemple, `ButtonDefaults.buttonColors()` retorna un `ButtonColors`, no un `Color`. El component utilitza aquesta configuració per escollir el color segons l'estat.

```kotlin
val colors = ButtonDefaults.buttonColors(
    containerColor = MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
)
Button(onClick = {}, colors = colors) { Text("Acceptar") }
```

Pots definir `colors` just abans de la crida, o directament dins del paràmetre. Si utilitzes MaterialTheme, fes-ho dins d'un context composable; no en una constant global. Els paràmetres que omets mantenen els defaults de la fàbrica.

### Color intern o Modifier.background?

`Modifier.background()` pinta una capa exterior, però no substitueix necessàriament el fons que pinta el component. Per canviar el fons d'un Button, utilitza `colors`. Per a Surface, utilitza `color`. Per a Scaffold, `containerColor`.

### Colors semàntics

| Fons | Contingut compatible | Cas |
|---|---|---|
| primary | onPrimary | Acció principal |
| secondaryContainer | onSecondaryContainer | Acció secundària o selecció |
| tertiaryContainer | onTertiaryContainer | Accent alternatiu |
| surface | onSurface | Contingut general |
| surfaceVariant | onSurfaceVariant | Contingut menys destacat |
| errorContainer | onErrorContainer | Missatge d'error |

No imposis `Color.Black` a tots els textos: pot resultar il·legible en mode fosc. Molts components proporcionen el color als fills mitjançant `LocalContentColor`.

## 3. Text i Icon

```kotlin
Text(
    text = "Nom del producte",
    modifier = Modifier.fillMaxWidth(),
    style = MaterialTheme.typography.titleLarge,
    fontWeight = FontWeight.Bold,
    color = MaterialTheme.colorScheme.onSurface,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis
)
Icon(
    imageVector = Icons.Default.Add,
    contentDescription = "Afegir",
    modifier = Modifier.size(24.dp),
    tint = MaterialTheme.colorScheme.primary
)
```

`style` agrupa tipografia, mida, gruix i altres propietats. Els paràmetres explícits com `fontWeight` sobreescriuen el valor corresponent de l'estil. `Icon.tint` controla el color; `Color.Unspecified` permet conservar els colors originals quan escau. Una icona decorativa pot tenir `contentDescription = null`; una acció representada només per una icona necessita una descripció accessible.

## 4. Buttons

| Component | Quan utilitzar-lo | Fàbrica de colors |
|---|---|---|
| Button | Acció principal | buttonColors |
| FilledTonalButton | Acció secundària destacada | filledTonalButtonColors |
| OutlinedButton | Acció alternativa amb vora | outlinedButtonColors |
| TextButton | Acció de poca prominència | textButtonColors |
| ElevatedButton | Acció amb elevació | elevatedButtonColors |

Totes aquestes fàbriques pertanyen a `ButtonDefaults`.

```kotlin
Button(
    onClick = { println("Desat") },
    modifier = Modifier.fillMaxWidth(),
    enabled = true,
    shape = RoundedCornerShape(12.dp),
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
    ),
    elevation = ButtonDefaults.buttonElevation(
        defaultElevation = 2.dp, pressedElevation = 6.dp
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
) {
    Icon(Icons.Default.Check, contentDescription = null)
    Spacer(Modifier.width(8.dp))
    Text("Desar")
}
```

- `onClick: () -> Unit`: callback executat en prémer.
- `enabled: Boolean`: desactiva la interacció i aplica l'estil desactivat.
- `shape: Shape`: contorn del component.
- `border: BorderStroke?`: vora opcional; `null` elimina la vora.
- `contentPadding: PaddingValues`: espai interior, diferent del padding exterior del modifier.
- `content: @Composable RowScope.() -> Unit`: contingut intern disposat horitzontalment.

```kotlin
OutlinedButton(onClick = {}, border = BorderStroke(2.dp, Color.Blue)) {
    Text("Alternativa")
}
TextButton(onClick = {}) { Text("Cancel·lar") }
```

### IconButton i FAB

```kotlin
IconButton(
    onClick = {},
    colors = IconButtonDefaults.iconButtonColors(
        contentColor = MaterialTheme.colorScheme.primary
    )
) { Icon(Icons.Default.Edit, "Editar") }

FloatingActionButton(
    onClick = {},
    shape = MaterialTheme.shapes.large,
    containerColor = MaterialTheme.colorScheme.primaryContainer,
    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
) { Icon(Icons.Default.Add, "Afegir") }
```

El FAB representa una acció principal de pantalla. `ExtendedFloatingActionButton` permet afegir text. `FilledIconButton` i `OutlinedIconButton` tenen fàbriques pròpies dins d'IconButtonDefaults.

## 5. Card i Surface

Card agrupa informació relacionada. Surface és una base més genèrica per crear contenidors amb color, forma i elevació.

```kotlin
Card(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
) {
    Column(Modifier.padding(16.dp)) {
        Text("Pikachu", style = MaterialTheme.typography.titleLarge)
        Text("Tipus elèctric")
    }
}
```

Card ofereix un `ColumnScope` com a contingut. No incorpora automàticament el padding que necessita el teu disseny. Existeix una sobrecàrrega amb `onClick` i `enabled` per fer-la interactiva.

`ElevatedCard` utilitza `CardDefaults.elevatedCardColors()` i `elevatedCardElevation()`. `OutlinedCard` utilitza `outlinedCardColors()` i `outlinedCardElevation()`.

```kotlin
Surface(
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface,
    shape = RoundedCornerShape(16.dp),
    tonalElevation = 3.dp,
    shadowElevation = 4.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
) { Text("Contingut", Modifier.padding(16.dp)) }
```

`tonalElevation` modifica el tractament tonal de la superfície quan correspon; `shadowElevation` dibuixa ombra. No són el mateix. L'elevació no substitueix `Modifier.zIndex()`.

## 6. TextField i OutlinedTextField

Són camps d'entrada controlats per estat. `value` és el valor que es mostra; `onValueChange` rep el valor nou. Si no actualitzes l'estat, el text no canvia.

```kotlin
var nom by remember { mutableStateOf("") }
val error = nom.length > 20
OutlinedTextField(
    value = nom,
    onValueChange = { nom = it },
    modifier = Modifier.fillMaxWidth(),
    label = { Text("Nom") },
    placeholder = { Text("Escriu aquí") },
    leadingIcon = { Icon(Icons.Default.Person, null) },
    trailingIcon = {
        IconButton(onClick = { nom = "" }) {
            Icon(Icons.Default.Clear, "Esborrar")
        }
    },
    supportingText = { Text("${nom.length}/20") },
    singleLine = true,
    isError = error,
    shape = RoundedCornerShape(12.dp),
    colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = MaterialTheme.colorScheme.primary
    )
)
```

| Paràmetre | Funció |
|---|---|
| label | Etiqueta que identifica el camp |
| placeholder | Exemple o pista quan està buit |
| supportingText | Ajuda, error o comptador |
| prefix / suffix | Contingut abans/després del text |
| leadingIcon / trailingIcon | Icones laterals |
| enabled | Permet o impedeix interacció |
| readOnly | Permet consultar i seleccionar, però no editar |
| singleLine / maxLines / minLines | Control de línies |
| isError | Activa l'estil d'error; no valida per si sol |
| textStyle | Estil del text introduït |

Per a un TextField normal, utilitza `TextFieldDefaults.colors(focusedContainerColor = ..., unfocusedContainerColor = ..., focusedIndicatorColor = ...)`. No confonguis `focusedIndicatorColor` amb `focusedBorderColor` del camp outlined.

### Teclat

```kotlin
// Imports addicionals:
// androidx.compose.foundation.text.KeyboardOptions
// androidx.compose.ui.text.input.KeyboardType
// androidx.compose.ui.text.input.ImeAction
TextField(
    value = nom, onValueChange = { nom = it },
    keyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Text,
        imeAction = ImeAction.Done
    )
)
```

El tipus de teclat és una ajuda, no una validació. Cal validar les dades separadament.

## 7. Switch, Checkbox i RadioButton

```kotlin
var activat by remember { mutableStateOf(false) }
Switch(
    checked = activat,
    onCheckedChange = { activat = it },
    enabled = true,
    colors = SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
        checkedTrackColor = MaterialTheme.colorScheme.primary,
        uncheckedThumbColor = MaterialTheme.colorScheme.outline,
        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
    ),
    thumbContent = {
        if (activat) Icon(Icons.Default.Check, null, Modifier.size(16.dp))
    }
)
Checkbox(
    checked = activat,
    onCheckedChange = { activat = it },
    colors = CheckboxDefaults.colors(
        checkedColor = MaterialTheme.colorScheme.primary,
        uncheckedColor = MaterialTheme.colorScheme.outline,
        checkmarkColor = MaterialTheme.colorScheme.onPrimary
    )
)
```

Switch: configuració activada/desactivada. Checkbox: selecció independent. RadioButton: una opció entre diverses. L'exemple anterior comparteix estat només per demostrar la sintaxi.

```kotlin
var seleccionat by remember { mutableStateOf("Clar") }
Column {
    listOf("Clar", "Fosc", "Sistema").forEach { opcio ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
                selected = seleccionat == opcio,
                onClick = { seleccionat = opcio },
                colors = RadioButtonDefaults.colors(
                    selectedColor = MaterialTheme.colorScheme.primary
                )
            )
            Text(opcio)
        }
    }
}
```

Per fer tota la fila interactiva, utilitza `Modifier.selectable` amb el rol adequat i `onClick = null` al RadioButton intern, evitant dues accions accessibles duplicades. El mateix patró existeix amb `toggleable` i Checkbox.

## 8. Slider i indicadors de progrés

```kotlin
var volum by remember { mutableStateOf(50f) }
Slider(
    value = volum,
    onValueChange = { volum = it },
    valueRange = 0f..100f,
    steps = 9,
    onValueChangeFinished = { println(volum) },
    colors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
    )
)
```

`steps` compta les posicions intermèdies, no els extrems. Amb 9 passos interns entre 0 i 100 obtens salts de 10. `steps = 0` permet moviment continu.

```kotlin
LinearProgressIndicator(
    progress = { 0.65f },
    modifier = Modifier.fillMaxWidth(),
    color = MaterialTheme.colorScheme.primary,
    trackColor = MaterialTheme.colorScheme.surfaceVariant
)
CircularProgressIndicator(
    modifier = Modifier.size(40.dp),
    color = MaterialTheme.colorScheme.primary,
    strokeWidth = 4.dp
)
```

El progrés determinat va de 0f a 1f. Si no coneixes el progrés, omet `progress` per mostrar una animació indeterminada. Versions antigues poden requerir `progress = 0.65f` en comptes d'una lambda.

## 9. ListItem, Divider, Badge i Chips

```kotlin
ListItem(
    headlineContent = { Text("Configuració") },
    supportingContent = { Text("Preferències generals") },
    leadingContent = { Icon(Icons.Default.Settings, null) },
    trailingContent = { Icon(Icons.Default.KeyboardArrowRight, null) },
    colors = ListItemDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surface,
        headlineColor = MaterialTheme.colorScheme.onSurface
    ),
    modifier = Modifier.clickable { /* obrir */ }
)
HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
BadgedBox(badge = { Badge { Text("3") } }) {
    Icon(Icons.Default.Notifications, "Notificacions")
}
```

`ListItem` proporciona slots per organitzar files estàndard; `overlineContent` permet afegir un text superior. `VerticalDivider` separa elements horitzontals; necessita una alçada apropiada.

```kotlin
var filtre by remember { mutableStateOf(false) }
FilterChip(
    selected = filtre,
    onClick = { filtre = !filtre },
    label = { Text("Favorits") },
    leadingIcon = if (filtre) {{ Icon(Icons.Default.Check, null) }} else null,
    shape = RoundedCornerShape(12.dp),
    colors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
    )
)
AssistChip(onClick = {}, label = { Text("Ajuda") })
SuggestionChip(onClick = {}, label = { Text("Suggeriment") })
```

FilterChip representa un filtre seleccionable; AssistChip una acció contextual; SuggestionChip una proposta; InputChip una entitat introduïda per l'usuari, com una etiqueta que es pot eliminar.

## 10. Scaffold i barres de navegació

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pantalla(onBack: () -> Unit, onAdd: () -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text("Col·lecció") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Tornar") }
                },
                actions = {
                    IconButton(onClick = {}) { Icon(Icons.Default.Settings, "Configuració") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Afegir") }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
            Text("Contingut")
        }
    }
}
```

`innerPadding` és calculat per Scaffold i lliurat a la lambda de contingut. No és un valor que hagis de calcular manualment. Evita aplicar el mateix inset dues vegades. Altres slots: `bottomBar`, `snackbarHost`; `floatingActionButtonPosition` permet canviar la posició del FAB.

Altres barres: `CenterAlignedTopAppBar`, `MediumTopAppBar`, `LargeTopAppBar`. Les barres poden tenir `scrollBehavior`; per coordinar-lo amb el scroll, cal connectar el `nestedScrollConnection` al contenidor adequat.

```kotlin
var pagina by remember { mutableStateOf(0) }
NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
    listOf("Inici", "Favorits").forEachIndexed { index, titol ->
        NavigationBarItem(
            selected = pagina == index,
            onClick = { pagina = index },
            icon = { Icon(if (index == 0) Icons.Default.Home else Icons.Default.Favorite, null) },
            label = { Text(titol) },
            alwaysShowLabel = true,
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )
    }
}
```

NavigationBar no navega automàticament: l'onClick ha de canviar l'estat o cridar el NavController. `NavigationRail` és una alternativa lateral per a pantalles més amples.

## 11. Diàlegs i menús

```kotlin
var obert by remember { mutableStateOf(false) }
Button(onClick = { obert = true }) { Text("Obrir diàleg") }
if (obert) {
    AlertDialog(
        onDismissRequest = { obert = false },
        title = { Text("Confirmació") },
        text = { Text("Vols desar els canvis?") },
        icon = { Icon(Icons.Default.Info, null) },
        confirmButton = {
            TextButton(onClick = { obert = false }) { Text("Desar") }
        },
        dismissButton = {
            TextButton(onClick = { obert = false }) { Text("Cancel·lar") }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface
    )
}
```

`onDismissRequest` és una petició de tancament, no una modificació automàtica de l'estat. Els botons també han de gestionar el tancament.

```kotlin
var expandit by remember { mutableStateOf(false) }
Box {
    IconButton(onClick = { expandit = true }) { Icon(Icons.Default.MoreVert, "Opcions") }
    DropdownMenu(expanded = expandit, onDismissRequest = { expandit = false }) {
        DropdownMenuItem(
            text = { Text("Editar") },
            leadingIcon = { Icon(Icons.Default.Edit, null) },
            onClick = { expandit = false },
            colors = MenuDefaults.itemColors(textColor = MaterialTheme.colorScheme.onSurface)
        )
    }
}
```

El Box agrupa l'ancoratge i el menú. `DropdownMenuItem` també té `enabled`, `trailingIcon` i `contentPadding`. Per a un selector associat a un camp de text existeix `ExposedDropdownMenuBox`, amb API d'ancoratge dependent de la versió.

## 12. Snackbar i ModalBottomSheet

```kotlin
val host = remember { SnackbarHostState() }
val scope = rememberCoroutineScope()
Scaffold(snackbarHost = { SnackbarHost(hostState = host) }) { padding ->
    Button(
        modifier = Modifier.padding(padding),
        onClick = {
            scope.launch {
                val resultat = host.showSnackbar("Canvis desats", actionLabel = "Desfer")
                if (resultat == SnackbarResult.ActionPerformed) { /* desfer */ }
            }
        }
    ) { Text("Desar") }
}
```

`showSnackbar` és una funció suspend; per això la cridem des d'una coroutine. Pots personalitzar la representació amb el slot de SnackbarHost i un `Snackbar(snackbarData = data, containerColor = ..., contentColor = ...)`.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Opcions() {
    var visible by remember { mutableStateOf(false) }
    Button(onClick = { visible = true }) { Text("Opcions") }
    if (visible) {
        ModalBottomSheet(
            onDismissRequest = { visible = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Text("Opcions addicionals", Modifier.padding(24.dp))
            TextButton(onClick = { visible = false }) { Text("Tancar") }
        }
    }
}
```

Per controlar l'expansió utilitza `rememberModalBottomSheetState()` i passa'l a `sheetState`. Les operacions suspend d'aquest estat necessiten una coroutine.

## 13. Crear una versió pròpia reutilitzable

No repeteixis els mateixos colors, padding i forma en vint botons. Encapsula les decisions comunes i exposa només les opcions que vols que el consumidor pugui modificar.

```kotlin
@Composable
fun BotoPrincipal(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.medium
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        shape = shape,
        contentPadding = PaddingValues(16.dp)
    ) { Text(text) }
}
```

Ús normal: `BotoPrincipal("Desar", onClick = { /* desar */ })`.

Ús personalitzat:

```kotlin
BotoPrincipal(
    text = "Eliminar",
    onClick = {},
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.error,
        contentColor = MaterialTheme.colorScheme.onError
    )
)
```

### Slots i callbacks

```kotlin
@Composable
fun TargetaAccio(
    titol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(onClick = onClick, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(titol, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}
```

El callback permet que el pare decideixi què passa. El slot permet que el pare decideixi què es dibuixa. `ColumnScope` ofereix operacions pròpies de Column, com weight. El component reutilitzable no necessita conèixer la pantalla ni el NavController.

## 14. Consulta ràpida: quina propietat necessito?

| Objectiu | Solució habitual |
|---|---|
| Canviar fons de Button | ButtonDefaults.buttonColors(containerColor = ...) |
| Canviar fons de Card | CardDefaults.cardColors(containerColor = ...) |
| Canviar fons de Surface | color |
| Canviar fons de Scaffold o FAB | containerColor |
| Canviar color d'Icon | tint |
| Canviar estil de Text | style, fontSize, fontWeight, color |
| Canviar forma | shape |
| Afegir vora interna | border, si està disponible |
| Canviar espai interior de Button | contentPadding |
| Canviar mida exterior | Modifier.size / width / height |
| Desactivar una acció | enabled = false |
| Canviar aparença quan està seleccionat | colors específics del component |
| Canviar estil de tota l'aplicació | MaterialTheme |

## 15. Errors habituals i com investigar qualsevol component

1. Importar `androidx.compose.material.Button` en comptes de `androidx.compose.material3.Button`: els paràmetres i Defaults poden ser diferents.
2. Assignar un Color directament a `colors`: normalment espera un objecte de configuració.
3. Utilitzar `Modifier.background` per substituir el color intern d'un component.
4. Posar `Modifier.clickable` sobre un Button que ja té `onClick`: duplica comportaments innecessàriament.
5. No actualitzar l'estat en un callback: el component controlat no canvia visualment.
6. Aplicar padding exterior quan es vol modificar l'espai interior.
7. Canviar només el color normal i oblidar els estats disabled, selected o error.
8. Confondre `shape` amb `Modifier.clip`: clip no configura per si sol l'estil intern del component.
9. Copiar una API d'una versió diferent: comprova la versió del BOM i la biblioteca.

A Android Studio, Ctrl+P mostra els paràmetres disponibles, Ctrl+B permet anar a la declaració i Ctrl+Space ofereix autocompleció (dreceres segons el keymap). Escriu `NomComponentDefaults.` per explorar les fàbriques disponibles. Si no hi ha un paràmetre que necessites, considera un wrapper, un slot o un component propi basat en Surface o Foundation.

## Referències i abast

- [Material 3 en Compose — Android Developers](https://developer.android.com/develop/ui/compose/designsystems/material3)
- [Referència de l'API Material 3](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary)
- [Versions de Material 3](https://developer.android.com/jetpack/androidx/releases/compose-material3)

Guia original de consulta centrada en els components habituals, no un catàleg exhaustiu de totes les API. Els exemples no s'han compilat; adapta els imports, les icones i les API experimentals a la versió del teu projecte.
