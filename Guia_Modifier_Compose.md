# Jetpack Compose — Guia de Modifier

Manual pràctic d'Interfícies · Kotlin i Material 3

## Índex

1. Què és Modifier i com es passa a un component
2. Mides i restriccions
3. Padding i espaiat
4. Weight i repartiment de l'espai
5. Alineació i posicionament
6. Aparença: background, border, clip i shadow
7. Interacció
8. Scroll i insets del sistema
9. Imatges, transformacions i accessibilitat
10. Ordre dels modificadors
11. Components propis reutilitzables
12. Imports i taula de consulta ràpida

## 1. Què és Modifier?

`Modifier` és una interfície que representa una cadena immutable de modificacions aplicables a un component. Permet modificar-ne la mida, la disposició, l'aparença, la interacció i altres comportaments sense haver de crear un component nou.

Les funcions com `padding()` i `background()` són funcions d'extensió: retornen un Modifier nou que incorpora la modificació. No modifiquen la cadena original.

```kotlin
val base = Modifier.fillMaxWidth()
val ambEspai = base.padding(16.dp)
// base continua sense padding
```

La convenció quan crees un Composable propi és rebre `modifier: Modifier = Modifier`, després dels paràmetres obligatoris i abans dels opcionals restants, i aplicar-lo al contenidor arrel.

```kotlin
@Composable
fun Etiqueta(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier)
}

// Crida dins d'un Composable
Etiqueta("Hola", Modifier.padding(8.dp))
```

`Modifier` sense cap extensió és la cadena buida. `modifier` (minúscula) és el paràmetre rebut; `Modifier` (majúscula) és el punt de partida d'una cadena nova.

## 2. Mides i restriccions

El pare indica al fill les mides mínimes i màximes disponibles (constraints). El fill decideix la seva mida dins d'aquestes restriccions. Per tant, indicar 200.dp no garanteix sempre que hi hagi 200.dp disponibles.

`dp` és una unitat independent de la densitat de pantalla; `sp` s'utilitza habitualment per a text i respecta l'escala de font de l'usuari.

| Modificador | Funció |
|---|---|
| `width(120.dp)` | Amplada preferida |
| `height(80.dp)` | Alçada preferida |
| `size(80.dp)` | Amplada i alçada iguals |
| `size(120.dp, 80.dp)` | Amplada i alçada diferents |
| `fillMaxWidth()` | Ocupa l'amplada màxima disponible |
| `fillMaxHeight()` | Ocupa l'alçada màxima disponible |
| `fillMaxSize()` | Ocupa ambdues dimensions |
| `widthIn(min = 80.dp, max = 240.dp)` | Limita l'amplada |
| `heightIn(min = 48.dp)` | Estableix una alçada mínima preferida |
| `sizeIn(minWidth = 80.dp, maxHeight = 200.dp)` | Restringeix diverses dimensions |
| `defaultMinSize(minHeight = 48.dp)` | Mínim per defecte si el mínim rebut és zero |
| `wrapContentSize()` | Permet ajustar el contingut i alinear-lo dins l'espai assignat |
| `aspectRatio(1f)` | Intenta mantenir una proporció quadrada |

### 2.1. fillMax i fraccions

```kotlin
Box(Modifier.fillMaxWidth(0.5f).height(80.dp))
```

Ocupa la meitat de l'amplada màxima que li ofereix el pare. No necessàriament la meitat de la pantalla. La fracció ha d'estar entre 0 i 1.

```kotlin
Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
```

Intenta crear una caixa panoràmica. `aspectRatio` rep amplada dividida per alçada. Si les restriccions són incompatibles, no sempre es pot respectar la proporció.

En un eix amb màxim infinit (per exemple, l'eix vertical dins d'una Column amb scroll), `fillMaxHeight()` no pot convertir aquest màxim en una alçada finita.

### 2.2. size contra requiredSize

```kotlin
Modifier.size(100.dp)
Modifier.requiredSize(100.dp)
Modifier.requiredWidth(100.dp)
Modifier.requiredHeight(100.dp)
```

`size` respecta les restriccions rebudes. `requiredSize` pot imposar una mida que les incompleixi; el pare continua veient una mida ajustada a les seves restriccions i Compose pot centrar el fill que sobresurt. No és una solució general per a problemes de layout.

### 2.3. wrapContent

```kotlin
Modifier.wrapContentWidth(Alignment.CenterHorizontally)
Modifier.wrapContentHeight(Alignment.CenterVertically)
Modifier.wrapContentSize(Alignment.Center)
```

Són útils per deixar que el contingut es mesuri sense el mínim imposat en l'eix corresponent i després alinear-lo dins l'espai que ocupa el modificador. No equivalen sempre a reduir la mida exterior del component.

## 3. Padding i espaiat

`padding` reserva espai al voltant del contingut. Pot actuar visualment com a marge exterior o com a espai interior segons l'ordre de la cadena. Compose no té un Modifier.margin estàndard.

```kotlin
Modifier.padding(16.dp)
Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
Modifier.padding(start = 8.dp, top = 12.dp, end = 8.dp, bottom = 4.dp)
Modifier.padding(PaddingValues(horizontal = 16.dp, vertical = 8.dp))
```

`start` i `end` respecten la direcció de lectura. Els valors de padding no poden ser negatius.

```kotlin
Text("Hola", Modifier.background(Color.Yellow).padding(16.dp))
Text("Hola", Modifier.padding(16.dp).background(Color.Yellow))
```

En el primer cas el groc inclou l'espai de padding; en el segon queda fora del fons groc.

Per separar fills d'una Row o Column, sovint és més net `Arrangement.spacedBy(8.dp)` (paràmetre del contenidor, no Modifier) o `Spacer(Modifier.height(8.dp))`.

## 4. Weight: repartir espai

`weight(weight: Float, fill: Boolean = true)` només està disponible dins de RowScope o ColumnScope. Row reparteix amplada; Column reparteix alçada. Primer es mesuren els fills sense weight i després es reparteix l'espai restant proporcionalment.

```kotlin
Row(Modifier.fillMaxWidth()) {
    Box(Modifier.weight(1f).height(60.dp).background(Color.Red))
    Box(Modifier.weight(2f).height(60.dp).background(Color.Blue))
}
```

El primer ocupa un terç i el segon dos terços de l'espai repartible. El pes no és un percentatge i ha de ser positiu.

```kotlin
Row(Modifier.fillMaxWidth()) {
    Text("Esquerra")
    Spacer(Modifier.weight(1f))
    Text("Dreta")
}
```

`fill = false` permet que el fill ocupi menys espai que la seva quota; l'espai sobrant no es redistribueix automàticament als altres fills.

### Weight i fillMaxWidth

Dins una Row, un fill sense weight amb `fillMaxWidth()` pot consumir tot l'espai disponible abans de repartir els pesos. En canvi, `weight(1f).fillMaxHeight()` combina dos eixos diferents i és habitual. Si el fill ponderat ja té `fill = true`, normalment no necessita `fillMaxWidth()` en una Row.

En una Column amb scroll vertical, els pesos no serveixen per repartir un espai vertical infinit. Utilitza una estructura amb alçada limitada si necessites repartir-la.

## 5. Alineació i posicionament

### 5.1. align: depèn del scope

| Contenidor | Tipus d'alineació individual | Exemple |
|---|---|---|
| Box | Dos eixos | `Modifier.align(Alignment.BottomEnd)` |
| Row | Eix vertical | `Modifier.align(Alignment.CenterVertically)` |
| Column | Eix horitzontal | `Modifier.align(Alignment.End)` |

```kotlin
Box(Modifier.size(150.dp)) {
    Text("Dalt", Modifier.align(Alignment.TopCenter))
    Text("Baix", Modifier.align(Alignment.BottomEnd))
}
```

En un Box hi ha nou posicions: TopStart, TopCenter, TopEnd, CenterStart, Center, CenterEnd, BottomStart, BottomCenter i BottomEnd.

`align` individual té prioritat sobre l'alineació general del contenidor. `Arrangement` distribueix els fills al llarg de l'eix principal i no és un Modifier.

```kotlin
Row {
    Text("Gran", fontSize = 30.sp, modifier = Modifier.alignByBaseline())
    Text("Petit", modifier = Modifier.alignByBaseline())
}
```

`alignByBaseline()` alinea les línies base del text dins una Row.

### 5.2. matchParentSize

Només dins de BoxScope. Ocupa la mida final del Box sense contribuir a determinar-la. És útil per a capes superposades.

```kotlin
Box {
    Text("Contingut", Modifier.padding(24.dp))
    Box(Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.1f)))
}
```

A diferència de `fillMaxSize()`, no força el Box a expandir-se fins al màxim disponible.

### 5.3. offset i zIndex

```kotlin
Modifier.offset(x = 12.dp, y = (-4).dp)
Modifier.absoluteOffset(x = 12.dp, y = 0.dp)
Modifier.zIndex(2f)
```

`offset` desplaça la posició del component sense canviar l'espai reservat durant la mesura. Els germans no es reorganitzen. `absoluteOffset` ignora la direcció de lectura per a l'eix horitzontal.

`zIndex` modifica l'ordre de dibuix entre germans del mateix pare. Un valor més alt es dibuixa davant; no modifica la mida ni la posició.

## 6. Aparença

### 6.1. background

```kotlin
Modifier.background(MaterialTheme.colorScheme.surface)
Modifier.background(Color.Blue, shape = RoundedCornerShape(12.dp))
Modifier.background(brush = Brush.horizontalGradient(listOf(Color.Blue, Color.Cyan)))
```

Dibuixa el fons, però no retalla automàticament els fills a la forma indicada. Tampoc estableix el color del text.

### 6.2. border i clip

```kotlin
val forma = RoundedCornerShape(16.dp)
Modifier
    .clip(forma)
    .background(MaterialTheme.colorScheme.surface)
    .border(2.dp, MaterialTheme.colorScheme.outline, forma)
    .padding(12.dp)
```

`border(width, color, shape)` dibuixa una vora; també admet un Brush. No substitueix el padding que necessites per separar el contingut de la vora. `clip(shape)` retalla el dibuix a la forma indicada.

Formes habituals: `RectangleShape`, `CircleShape`, `RoundedCornerShape(12.dp)`, `CutCornerShape(8.dp)`, `MaterialTheme.shapes.medium`.

Per obtenir una imatge circular, combina mida quadrada, `clip(CircleShape)` i `ContentScale.Crop` a Image.

### 6.3. shadow i alpha

```kotlin
Modifier.shadow(8.dp, RoundedCornerShape(16.dp))
Modifier.alpha(0.5f)
```

`shadow` dibuixa una ombra, però no augmenta l'espai reservat ni equival a zIndex. El paràmetre `clip` permet controlar si també es retalla el contingut (per defecte és true quan l'elevació és positiva).

`alpha` afecta el dibuix del component i els seus fills. `Color.Red.copy(alpha = 0.5f)` només modifica aquell color. Un component amb alpha zero pot continuar sent interactiu i accessible.

## 7. Interacció

```kotlin
Text("Prem aquí", Modifier.clickable { println("Clic") })
```

`clickable` afegeix interacció i semàntica de clic. Paràmetres habituals: `enabled`, `onClickLabel`, `role`, `onClick`. Les sobrecàrregues també permeten configurar `interactionSource` i `indication`.

```kotlin
Modifier.clickable(enabled = activat, role = Role.Button) {
    onAccio()
}
```

Per a un botó Material 3, utilitza preferentment Button o IconButton, que ja gestionen la interacció i l'accessibilitat.

```kotlin
Modifier.combinedClickable(
    onClick = { /* clic */ },
    onLongClick = { /* pulsació llarga */ },
    onDoubleClick = { /* doble clic */ }
)
```

Segons la versió de Foundation, pot requerir `@OptIn(ExperimentalFoundationApi::class)`.

Per a seleccions i interruptors personalitzats:

```kotlin
Modifier.selectable(selected = seleccionat, onClick = onSeleccionar, role = Role.RadioButton)
Modifier.toggleable(value = activat, onValueChange = onCanvi, role = Role.Switch)
```

Si crees un grup de selecció exclusiva, aplica `Modifier.selectableGroup()` al contenidor. Evita duplicar el clic al pare i al fill si representen una única acció.

`pointerInput` permet gestionar gestos de baix nivell; no proporciona automàticament totes les prestacions d'accessibilitat de clickable. Reserva'l per a gestos especials.

## 8. Scroll i insets

```kotlin
val scroll = rememberScrollState()
Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
    repeat(40) { Text("Element $it") }
}
```

`verticalScroll(state)` i `horizontalScroll(state)` permeten desplaçar contingut que excedeix l'espai disponible. Una Column normal compon tots els fills; LazyColumn compon principalment els necessaris. LazyColumn ja incorpora scroll: no li afegeixis verticalScroll.

Per fer que dues columnes es desplacin juntes, posa el scroll al pare comú:

```kotlin
Row(Modifier.verticalScroll(rememberScrollState())) {
    Column(Modifier.weight(1f)) { repeat(30) { Text("A $it") } }
    Column(Modifier.weight(1f)) { repeat(30) { Text("B $it") } }
}
```

### Insets: evitar barres del sistema i teclat

| Modificador | Ús |
|---|---|
| `safeDrawingPadding()` | Evita zones del sistema que poden tapar contingut |
| `statusBarsPadding()` | Respecta la barra d'estat |
| `navigationBarsPadding()` | Respecta la barra de navegació del sistema |
| `imePadding()` | Respecta l'espai ocupat pel teclat |
| `windowInsetsPadding(WindowInsets.safeDrawing)` | Aplica un conjunt explícit d'insets |

```kotlin
Scaffold { innerPadding ->
    Column(Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)) {
        Text("Contingut")
    }
}
```

Scaffold proporciona PaddingValues, però no els aplica al contingut automàticament. `consumeWindowInsets` informa els descendents que aquell espai ja s'ha tingut en compte; no afegeix padding per si mateix. Evita aplicar el mateix espai dues vegades.

## 9. Transformacions, observació i accessibilitat

```kotlin
Modifier.rotate(15f)
Modifier.scale(1.2f)
Modifier.graphicsLayer {
    rotationZ = 15f
    scaleX = 1.2f
    scaleY = 1.2f
    alpha = 0.8f
}
```

Les transformacions visuals no canvien la mida reservada al layout. Per canviar la mida real, utilitza size, width o height.

```kotlin
Modifier.onSizeChanged { mida ->
    // mida.width i mida.height en píxels (IntSize)
}
```

`onGloballyPositioned` permet consultar les coordenades finals del layout. Evita utilitzar aquests callbacks per crear bucles de canvi de mida; si un fill depèn de la mida d'un altre, pot ser necessari un layout personalitzat.

```kotlin
Modifier.semantics { contentDescription = "Insígnia de nivell" }
Modifier.testTag("insignia_nivell")
```

`semantics` aporta informació accessible; `testTag` identifica elements en proves de UI. A Image i Icon és preferible utilitzar el paràmetre `contentDescription` quan sigui suficient. Si són purament decoratius, pot ser null.

## 10. L'ordre dels modificadors

La cadena s'aplica de fora cap a dins: els modificadors de layout transmeten restriccions cap al contingut i després retornen les mides cap al pare. Els modificadors de dibuix i interacció actuen sobre la zona corresponent a la seva posició a la cadena.

### Cas A: mida i padding

```kotlin
Modifier.size(100.dp).padding(10.dp)
Modifier.padding(10.dp).size(100.dp)
```

Si hi ha prou espai, el primer ocupa 100 dp totals i deixa 80 dp interiors. El segon ocupa 120 dp totals i deixa 100 dp interiors.

### Cas B: zona clicable

```kotlin
Modifier.clickable { }.padding(16.dp)
Modifier.padding(16.dp).clickable { }
```

En el primer el padding forma part de la zona clicable; en el segon queda fora de la zona definida pel clickable (Compose pot ampliar l'àrea tàctil mínima per accessibilitat).

### Cas C: forma i fons

```kotlin
Modifier.clip(CircleShape).background(Color.Blue)
Modifier.background(Color.Blue).clip(CircleShape)
```

El primer retalla també el fons blau. El segon pot deixar el fons rectangular perquè s'ha dibuixat fora del clip.

### Cas D: dues mides incompatibles

```kotlin
Modifier.size(100.dp).size(200.dp)
```

El primer size imposa restriccions de 100 dp si el pare ho permet; el segon no pot simplement sobreescriure-les. `then()` concatena cadenes, no substitueix propietats anteriors.

## 11. Crear un component reutilitzable

```kotlin
@Composable
fun Insignia(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    shape: Shape = MaterialTheme.shapes.medium
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, color = contentColor)
    }
}
```

Ús:

```kotlin
Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    Insignia("A", onClick = {}, modifier = Modifier.weight(1f))
    Insignia("B", onClick = {}, modifier = Modifier.weight(2f))
}
```

El pare decideix la mida i la posició; el component decideix el seu estil intern. No reutilitzis el mateix modifier rebut en tots els fills: podries duplicar padding, clics o mides.

### Modificadors condicionals

```kotlin
val forma = RoundedCornerShape(12.dp)
val estil = Modifier.clip(forma).then(
    if (seleccionat) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, forma)
    else Modifier
)
Box(modifier = modifier.then(estil)) { /* contingut */ }
```

No cal remember per a totes les cadenes de Modifier. Pots reutilitzar cadenes comunes quan sigui útil, però els modificadors amb scope (weight, align, matchParentSize) s'han d'aplicar al fill del contenidor adequat.

## 12. Imports i consulta ràpida

Imports habituals per als fragments d'aquesta guia (afegeix només els que necessitis):

```kotlin
import androidx.compose.runtime.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
```

| Si vull... | Utilitzo... |
|---|---|
| Ocupar tota l'amplada | fillMaxWidth |
| Repartir espai entre germans | weight |
| Separar contingut de la vora | padding |
| Separar tots els fills igual | Arrangement.spacedBy |
| Mantenir proporcions | aspectRatio |
| Posicionar un fill dins un Box | align |
| Superposar una capa de la mateixa mida | matchParentSize |
| Desplaçar sense reorganitzar | offset |
| Dibuixar davant d'un germà | zIndex |
| Pintar el fons | background |
| Retallar una forma | clip |
| Dibuixar una vora | border |
| Fer un element interactiu | clickable |
| Desplaçar una Column normal | verticalScroll |
| Evitar el teclat | imePadding |
| Evitar les barres del sistema | safeDrawingPadding |
| Identificar un element en proves | testTag |

**Recordatori:** els modificadors no són tots paràmetres del Composable; són funcions que construeixen una cadena passada al paràmetre `modifier`. Altres propietats, com `horizontalArrangement`, `contentAlignment`, `fontSize`, `shape` de Button o `contentScale` d'Image, són paràmetres directes dels components corresponents.

Els fragments són exemples didàctics, no un projecte complet. No s'han compilat a Android Studio; alguns imports, sobrecàrregues o anotacions experimentals poden variar segons la versió de Compose.
