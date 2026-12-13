# Jetpack Compose amb Kotlin — Manual d'Interfícies DAM2

Manual d'aprenentatge i consulta. Basat en els apunts originals de 17 pàgines; les ampliacions són explicacions i exemples nous. Els fragments són independents, tret que s'indiqui el contrari. S'assumeix un projecte Android amb Compose i Material 3 configurats.

## Índex

1. Com funciona Compose i les previews
2. Modifier: mida, ordre, espai i aparença
3. Layouts: Alignment, Arrangement, Row, Column, Box i Spacer
4. Text i components interactius
5. Estat, remember, delegació i callbacks
6. Llistes lazy i scroll
7. Scaffold i components reutilitzables
8. Navegació tipada
9. Material 3, tema i estils
10. Recursos, traduccions i icones
11. Exemple integrador i consulta ràpida

## 1. Com funciona Compose

### 1.1. Composició i recomposició

En una interfície declarativa no diem al sistema «busca aquest Text i canvia'l». Descrivim què s'ha de mostrar segons les dades actuals. Compose executa les funcions composables per construir la interfície (composició inicial). Quan canvia un estat observable llegit per aquestes funcions, pot tornar a executar les parts afectades (recomposició). No significa que tota la pantalla es recreï a cada fotograma.

```kotlin
@Composable
fun Salutacio(nom: String) {
    Text(text = "Hola, $nom")
}
```

Si el pare torna a cridar Salutacio amb un nom diferent, el text pot actualitzar-se. Compose pot ometre treball quan les entrades no han canviat. No posis operacions amb efectes externs, com escriure un fitxer, directament al cos d'un composable: podria executar-se més d'una vegada.

### 1.2. @Composable

L'anotació indica que una funció participa en la composició. Pot cridar altres composables i normalment retorna Unit. Una funció Kotlin ordinària no pot cridar Text directament.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text

@Composable
fun Titol(text: String, modifier: Modifier = Modifier) {
    Text(text = text, modifier = modifier)
}
```

El paràmetre modifier permet que el consumidor decideixi la mida o la posició del component sense modificar-ne el codi intern. Per convenció s'aplica al primer contenidor visual.

### 1.3. @Preview

Permet veure un composable a Android Studio sense iniciar tota l'aplicació. Crea una funció sense arguments obligatoris que cridi el component amb dades de prova.

```kotlin
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "Salutació", showBackground = true,
    backgroundColor = 0xFFF0F0F0, widthDp = 320, heightDp = 160)
@Composable
fun SalutacioPreview() {
    Salutacio("Anna")
}
```

| Paràmetre | Tipus | Utilitat |
|---|---|---|
| name | String | Nom de la preview |
| showBackground | Boolean | Mostra un fons |
| backgroundColor | Long | Color hexadecimal ARGB |
| widthDp / heightDp | Int | Dimensions de prova |
| showSystemUi | Boolean | Mostra la UI del sistema |
| fontScale | Float | Prova diferents escales de text |

Pots crear diverses previews del mateix component: amb text llarg, tema fosc o dades buides. Una preview no substitueix provar l'aplicació real.

## 2. Modifier

Un Modifier és una cadena immutable d'instruccions que afecta la mida, la disposició, el dibuix o la interacció d'un component. Cada funció d'extensió retorna una cadena nova. L'ordre importa perquè cada modificador envolta el següent.

### 2.1. Padding, border, background i clip

```kotlin
Modifier.padding(16.dp)
Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
Modifier.padding(start = 4.dp, top = 8.dp, end = 12.dp, bottom = 0.dp)
Modifier.border(width = 2.dp, color = Color.Red,
    shape = RoundedCornerShape(12.dp))
Modifier.background(Color.Blue, shape = RoundedCornerShape(12.dp))
Modifier.clip(RoundedCornerShape(12.dp))
```

Les tres variants de padding són sobrecàrregues diferents; no barregis `horizontal` amb `start` a la mateixa crida. Padding no és sempre interior: depèn de la posició respecte del fons o la vora.

```kotlin
// Espai exterior abans del fons, interior després del fons
Text("Hola", Modifier.padding(8.dp)
    .background(Color.Yellow).padding(16.dp))
// La vora envolta el text i el padding interior
Text("Hola", Modifier.border(2.dp, Color.Red).padding(16.dp))
// El padding queda fora de la vora
Text("Hola", Modifier.padding(16.dp).border(2.dp, Color.Red))
```

`background(shape=...)` dibuixa un fons amb forma però no retalla necessàriament els fills; `clip(shape)` sí. `border` dibuixa la vora, no reserva automàticament espai interior.

### 2.2. Mides i restriccions

`dp` és una unitat independent de la densitat; `sp` és la unitat de text que respecta l'escala de lletra. El pare envia restriccions de mida al fill, que es mesura dins d'aquests límits.

| Sintaxi | Efecte |
|---|---|
| size(80.dp) | Amplada i alçada desitjades |
| size(80.dp, 40.dp) | Amplada i alçada diferents |
| width(100.dp), height(40.dp) | Una dimensió |
| fillMaxWidth() | Tota l'amplada disponible i acotada |
| fillMaxHeight() | Tota l'alçada disponible i acotada |
| fillMaxSize() | Ambdues dimensions |
| fillMaxWidth(0.5f) | Meitat de l'amplada disponible |
| widthIn(min = 40.dp, max = 200.dp) | Interval de mida |
| wrapContentSize() | Ajust al contingut segons restriccions |
| aspectRatio(1f) | Proporció amplada/alçada 1:1 |
| requiredSize(100.dp) | Força la mida del fill, fins i tot fora de restriccions |

En un eix sense límit finit, com l'eix de scroll, fillMaxHeight o fillMaxWidth pot no tenir l'efecte esperat. `size` respecta les restriccions rebudes. No hi ha una regla universal que obligui a posar padding després de size: `size(100.dp).padding(10.dp)` deixa 80 dp interiors; `padding(10.dp).size(100.dp)` demana 120 dp totals si el pare ho permet.

### 2.3. Safe drawing padding

`Modifier.safeDrawingPadding()` reserva espai per evitar que el contingut quedi sota zones del sistema com barres o retalls. Altres opcions: `statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()` (teclat). Si Scaffold ja proporciona innerPadding, evita afegir indiscriminadament el mateix espai una segona vegada. `consumeWindowInsets(innerPadding)` permet informar els descendents dels insets ja aplicats.

## 3. Layout i components d'organització

### 3.1. Alignment i Arrangement: la diferència

Alignment indica on s'alinea un fill dins de l'espai disponible. Arrangement distribueix els fills al llarg de l'eix principal. Row té eix principal horitzontal; Column, vertical.

| Contenidor | Eix principal | Eix transversal |
|---|---|---|
| Row | horizontalArrangement | verticalAlignment |
| Column | verticalArrangement | horizontalAlignment |
| Box | No distribueix consecutivament | contentAlignment (dos eixos) |

Posicions de Box:

| | Esquerra lògica (Start) | Centre | Dreta lògica (End) |
|---|---|---|---|
| Dalt | TopStart | TopCenter | TopEnd |
| Centre | CenterStart | Center | CenterEnd |
| Baix | BottomStart | BottomCenter | BottomEnd |

Totes són propietats de `Alignment`, per exemple `Alignment.BottomEnd`. Start i End depenen de la direcció d'escriptura. Row accepta `Alignment.Top`, `CenterVertically`, `Bottom`; Column accepta `Start`, `CenterHorizontally`, `End`.

| Arrangement | Com distribueix l'espai |
|---|---|
| Start / End | Agrupa al principi/final horitzontal |
| Top / Bottom | Agrupa a dalt/baix vertical |
| Center | Agrupa al centre |
| SpaceBetween | Espai igual entre fills, zero als extrems |
| SpaceAround | Espai als extrems igual a la meitat de l'espai entre fills |
| SpaceEvenly | Espai igual entre fills i extrems |
| spacedBy(16.dp) | Separació fixa entre fills |

Arrangement.Horizontal i Arrangement.Vertical són tipus d'interfície, no valors que hagis de posar directament. `Arrangement.Center` implementa ambdós. Sense espai sobrant, SpaceBetween i Center poden semblar que no fan res.

### 3.2. Row

Organitza els fills un al costat de l'altre.

```kotlin
Row(modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically) {
    Text("Nom")
    Button(onClick = {}) { Text("Editar") }
}
```

Per alinear un fill concret de manera diferent, usa `Modifier.align(Alignment.Bottom)` dins del RowScope.

### 3.3. Column

Organitza els fills un sota l'altre.

```kotlin
Column(modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    horizontalAlignment = Alignment.CenterHorizontally) {
    Text("Títol")
    Text("Descripció", Modifier.align(Alignment.Start))
}
```

### 3.4. Box

Permet superposar elements i situar-los independentment. Els fills posteriors es dibuixen normalment sobre els anteriors.

```kotlin
Box(Modifier.size(160.dp).background(Color.LightGray),
    contentAlignment = Alignment.Center) {
    Text("Centre")
    Text("Nou", Modifier.align(Alignment.TopEnd).zIndex(1f))
    Text("Peu", Modifier.align(Alignment.BottomCenter).offset(y = (-4).dp))
}
```

`align` només funciona en el scope corresponent. `zIndex` modifica l'ordre de dibuix entre germans; `offset` desplaça sense canviar l'espai reservat durant la mesura. `matchParentSize()` (BoxScope) fa que un fill coincideixi amb la mida final del Box sense determinar-la.

### 3.5. Spacer i weight

Spacer és un element buit. `Spacer(Modifier.width(16.dp))` separa en Row; `height(16.dp)` en Column. Amb weight pot empènyer elements als extrems.

```kotlin
Row(Modifier.fillMaxWidth()) {
    Text("Esquerra")
    Spacer(Modifier.weight(1f))
    Text("Dreta")
}
Row(Modifier.fillMaxWidth()) {
    Text("1/3", Modifier.weight(1f))
    Text("2/3", Modifier.weight(2f))
}
```

Weight reparteix l'espai restant després de mesurar els fills sense pes. Amb pesos 1 i 2, cadascú rep 1/3 i 2/3 de l'espai restant. `weight(1f, fill = false)` permet que el fill ocupi menys que la seva quota. Només existeix a RowScope i ColumnScope, i actua sobre fills directes. En Row reparteix amplada; en Column, alçada. Combinar weight amb fillMaxHeight en Row és habitual (eixos diferents). En el mateix eix, fillMaxWidth no permet saltar-se la quota del weight. Un fill sense weight amb fillMaxWidth pot consumir tot l'espai abans de repartir-lo. En eixos de scroll sense límit, weight no és una manera fiable de repartir espai.

## 4. Text i interacció

### 4.1. Text

```kotlin
Text(text = "Un text llarg que pot ocupar diverses línies",
    modifier = Modifier.fillMaxWidth(), color = Color.Black,
    fontSize = 20.sp, fontWeight = FontWeight.Bold,
    fontStyle = FontStyle.Italic, textAlign = TextAlign.Center,
    maxLines = 2, overflow = TextOverflow.Ellipsis,
    lineHeight = 24.sp)
```

`textAlign` alinea el text dins de la seva pròpia amplada, no el component dins del pare. `maxLines` limita línies; `minLines` reserva un mínim; `softWrap = false` desactiva el salt automàtic. Overflow: `Clip` retalla, `Ellipsis` mostra punts suspensius, `Visible` permet dibuixar fora dels límits del text (el pare encara pot retallar). `style = MaterialTheme.typography.bodyLarge` aplica un estil complet; els paràmetres explícits poden sobreescriure'l.

### 4.2. Button i variants

```kotlin
Button(onClick = { println("Premut") }, enabled = true,
    modifier = Modifier.fillMaxWidth(),
    contentPadding = PaddingValues(12.dp)) {
    Text("Desar")
}
```

onClick és una funció `() -> Unit`: s'executa quan es prem, no quan es compon. enabled=false desactiva la interacció. Altres variants Material 3: OutlinedButton, TextButton, FilledTonalButton, ElevatedButton. Totes tenen un slot de contingut composable. Shape, colors, elevation i contentPadding permeten personalitzar-les (segons variant).

### 4.3. Switch, Checkbox i TextField

```kotlin
@Composable
fun Formulari() {
    var activat by remember { mutableStateOf(false) }
    var nom by rememberSaveable { mutableStateOf("") }
    Column {
        Switch(checked = activat,
            onCheckedChange = { nouValor -> activat = nouValor })
        Checkbox(checked = activat, onCheckedChange = { activat = it })
        OutlinedTextField(value = nom, onValueChange = { nom = it },
            label = { Text("Nom") }, singleLine = true)
        Button(onClick = {}, enabled = nom.isNotBlank()) { Text("Desar") }
    }
}
```

Switch rep un Boolean i un callback `(Boolean) -> Unit`. No modifica per si sol la variable del pare. TextField rep el valor actual i comunica el nou String a onValueChange. Altres paràmetres: placeholder, leadingIcon, trailingIcon, isError, supportingText, readOnly, enabled, keyboardOptions. Si no actualitzes value, l'entrada no canviarà visualment.

### 4.4. Modifier.clickable

```kotlin
Text("Obrir", Modifier.clickable { println("Obrir") }.padding(16.dp))
```

Qualsevol composable que accepti Modifier pot fer-se clicable. L'ordre determina l'àrea interactiva: clickable abans de padding inclou el padding; després, no. Per a accions normals és preferible Button o IconButton, que ja aporten semàntica i comportament adequats.

## 5. Estat i arquitectura

### 5.1. mutableStateOf i MutableState<T>

`mutableStateOf(0)` crea un contenidor observable `MutableState<Int>`. Compose registra les lectures de value durant la composició. Quan el valor canvia segons la política d'igualtat, invalida les lectures afectades. No és una ordre de repintar tota la pantalla.

```kotlin
val estat: MutableState<Int> = remember { mutableStateOf(0) }
Text("${estat.value}")
Button(onClick = { estat.value++ }) { Text("+1") }
```

`val` impedeix substituir el contenidor, però no canviar-ne value. Per a un valor inicial nul, especifica el tipus: `mutableStateOf<String?>(null)`.

### 5.2. by: delegació de propietats

```kotlin
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

var comptador by remember { mutableStateOf(0) }
// comptador++ equival a llegir i escriure value del contenidor.
```

Amb by, la variable exposa Int en lloc de MutableState<Int>. Sense by, treballes amb .value; és útil quan vols passar el contenidor d'estat o manipular-lo explícitament. No són dos mecanismes d'estat diferents.

### 5.3. remember i rememberSaveable

remember conserva un objecte mentre aquella posició segueix dins la composició. No converteix un objecte ordinari en observable. mutableStateOf fa observable el valor; remember conserva el contenidor entre recomposicions.

```kotlin
@Composable
fun Comptador() {
    var comptador by remember { mutableStateOf(0) }
    Column {
        Text("Comptador: $comptador")
        Button(onClick = { comptador++ }) { Text("Incrementar") }
        Button(onClick = { comptador = 0 }) { Text("Reiniciar") }
    }
}
```

| Eina | Quan utilitzar-la |
|---|---|
| remember | Estat local mentre el component existeix |
| remember(clau) | Recalcular quan canvia la clau |
| rememberSaveable | Estat petit recuperable després de recreació, si és desable |
| ViewModel | Estat de pantalla i lògica que sobreviu a canvis de configuració |

`rememberSaveable` no és una base de dades; tipus personalitzats poden requerir Saver. Exemple de clau: `val filtrats = remember(persones, cerca) { persones.filter { it.nom.contains(cerca) } }`. No mutis una MutableList ordinària esperant que Compose detecti cada canvi. Usa una llista immutable reemplaçada (`llista = llista + element`) o `mutableStateListOf()`.

### 5.4. Lambdas i callbacks

Una lambda és una funció que podem guardar o passar com a argument. Un callback és una funció que un component crida per comunicar un esdeveniment.

```kotlin
val accio: () -> Unit = { println("Hola") }
val canvi: (Boolean) -> Unit = { valor -> println(valor) }
accio()
canvi(true)
```

`it` és el nom implícit del paràmetre únic. `onClick = accio` passa la funció; `onClick = { accio() }` crea una lambda que la crida. `onClick = accio()` seria incorrecte perquè passa Unit, no una funció.

### 5.5. State Hoisting

Consisteix a pujar l'estat al pare que el necessita i passar al fill el valor i els callbacks. Dades cap avall, esdeveniments cap amunt. Així dos components poden compartir estat sense duplicar-lo.

```kotlin
@Composable
fun ComptadorVisual(valor: Int, onIncrement: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("$valor")
        Button(onClick = onIncrement) { Text("+1") }
    }
}
@Composable
fun PantallaComptador() {
    var valor by rememberSaveable { mutableStateOf(0) }
    Column {
        ComptadorVisual(valor, onIncrement = { valor++ })
        Text("Total: $valor")
    }
}
```

El fill no sap on es guarda l'estat. Puja'l fins al pare comú més proper dels components que el llegeixen o modifiquen. No cal pujar tot l'estat local purament visual. Una lambda de contingut `@Composable () -> Unit` és diferent d'un callback normal: la primera pot emetre UI; el segon comunica accions.

## 6. LazyColumn, LazyRow i scroll

### 6.1. Què vol dir lazy?

Una Column normal compon tots els fills que declares. Una LazyColumn compon i mesura principalment els elements necessaris per a la zona visible i alguns de propers. Això permet llistes grans eficients; no vol dir que només recomposi elements visibles en qualsevol circumstància.

```kotlin
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed

val noms = listOf("Anna", "Pau", "Marc")
LazyColumn(contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)) {
    item { Text("Persones") }
    items(noms) { nom -> Text(nom) }
    itemsIndexed(noms) { index, nom -> Text("$index: $nom") }
    item { Text("Final") }
}
```

`item` afegeix un element; `items` recorre una col·lecció; `itemsIndexed` ofereix índex i element. També existeix `items(10) { index -> ... }`. LazyRow funciona horitzontalment i usa horizontalArrangement i verticalAlignment. `contentPadding` és espai dins la zona de scroll, diferent de Modifier.padding aplicat al contenidor.

### 6.2. key: identitat estable

```kotlin
data class Persona(val id: Int, val nom: String)
val persones = listOf(Persona(10, "Anna"), Persona(20, "Pau"))
LazyColumn {
    items(items = persones, key = { persona -> persona.id }) { persona ->
        Text(persona.nom)
    }
}
```

La funció items és genèrica: rep List<T>; com que persones és List<Persona>, Kotlin dedueix T=Persona. La lambda key rep una Persona i retorna el seu identificador; la lambda de contingut rep una Persona independentment. Els noms dels paràmetres són arbitraris. Sense key, la posició és la identitat per defecte. Si insereixes o reordenes elements, una key estable ajuda Compose a conservar la identitat i l'estat associat a cada element. Ha de ser única dins la llista i estable; evita l'índex quan la llista canvia i evita generar un UUID nou a cada recomposició.

### 6.3. Scroll normal i compartit

```kotlin
val scrollState = rememberScrollState()
Column(Modifier.verticalScroll(scrollState)) {
    repeat(30) { Text("Element $it") }
}
```

`horizontalScroll(rememberScrollState())` és l'equivalent horitzontal. ScrollState exposa value (píxels), maxValue i funcions suspend scrollTo/animateScrollTo. Per a LazyColumn usa rememberLazyListState i scrollToItem/animateScrollToItem.

Perquè dues columnes es desplacin juntes, fes que el seu pare sigui l'únic contenidor amb scroll:

```kotlin
Row(Modifier.verticalScroll(rememberScrollState())) {
    Column(Modifier.weight(1f)) {
        repeat(30) { Text("Columna 1 - $it") }
    }
    Column(Modifier.weight(1f)) {
        repeat(30) { Text("Columna 2 - $it") }
    }
}
```

Això mou ambdues columnes com un bloc; no garanteix que les files coincideixin si tenen alçades diferents. Si cal alinear files, crea una Column o LazyColumn de Rows. Evita posar una LazyColumn sense alçada acotada dins una Column amb verticalScroll: pot provocar una excepció de restriccions infinites.

## 7. Scaffold

Scaffold de Material 3 proporciona una estructura estàndard de pantalla. No has de calcular manualment la posició de les barres.

| Paràmetre | Tipus o funció |
|---|---|
| topBar | @Composable () -> Unit; barra superior |
| bottomBar | @Composable () -> Unit; barra inferior |
| floatingActionButton | Slot per a acció flotant |
| floatingActionButtonPosition | FabPosition.End, Center, Start |
| snackbarHost | Slot per mostrar avisos |
| containerColor / contentColor | Colors del contenidor i contingut |
| contentWindowInsets | Insets que es tenen en compte |
| content | @Composable (PaddingValues) -> Unit |

Material 3 no té drawerContent com a paràmetre de Scaffold; per a menú lateral usa ModalNavigationDrawer al voltant del Scaffold.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pantalla() {
    Scaffold(topBar = { TopAppBar(title = { Text("Aplicació") }) },
        bottomBar = { NavigationBar {
            NavigationBarItem(selected = true, onClick = {},
                icon = { Icon(Icons.Default.Home, "Inici") },
                label = { Text("Inici") })
        } },
        floatingActionButton = {
            FloatingActionButton(onClick = {}) { Icon(Icons.Default.Add, "Afegir") }
        }) { innerPadding ->
        Column(Modifier.padding(innerPadding).fillMaxSize()) {
            Text("Contingut principal")
        }
    }
}
```

### 7.1. D'on surt innerPadding?

Scaffold calcula PaddingValues segons les barres i insets i crida la lambda content amb aquest objecte. `innerPadding` és el nom que nosaltres donem al paràmetre, no una variable global. Si no l'apliquem, el contingut pot quedar sota les barres. En una LazyColumn també podem passar-lo a contentPadding, segons l'efecte desitjat.

### 7.2. Scaffold reutilitzable: patró dels apunts originals

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyScaffold(title: String,
    content: @Composable (PaddingValues) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text(title) }) }) { innerPadding ->
        content(innerPadding)
    }
}
@Composable
fun PantallaPerfil() {
    MyScaffold(title = "Perfil") { padding ->
        Column(Modifier.padding(padding)) { Text("Anna") }
    }
}
```

Flux: PantallaPerfil passa una lambda a MyScaffold; MyScaffold passa una lambda a Scaffold; Scaffold calcula el padding i crida la lambda; MyScaffold reenvia el padding a la lambda de PantallaPerfil. El tipus `@Composable (PaddingValues) -> Unit` permet rebre una funció que dibuixa UI i accepta PaddingValues. No crea per si sol un ColumnScope.

Variant amb slots personalitzables:

```kotlin
@Composable
fun MyScaffold(topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit) {
    Scaffold(topBar = topBar, bottomBar = bottomBar) { padding ->
        content(padding)
    }
}
```

Les lambdes buides són valors per defecte. També podries fer que el component reutilitzable apliqués ell mateix el padding i rebés `@Composable () -> Unit`, però llavors el consumidor no controlaria directament els PaddingValues.

## 8. Navigation Compose

NavController gestiona la pila de navegació; NavHost mostra la destinació activa; composable<T> registra la UI associada a una ruta tipada. No és necessari crear una Activity per pantalla.

### 8.1. Dependències

Al build.gradle.kts del mòdul app, activa el plugin de serialització compatible amb la versió Kotlin del projecte. Exemple de configuració (substitueix els marcadors per versions compatibles del projecte):

```kotlin
plugins {
    kotlin("plugin.serialization") version "<versió Kotlin>"
}
dependencies {
    implementation("androidx.navigation:navigation-compose:<versió>")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:<versió>")
}
```

Les rutes tipades requereixen Navigation 2.8 o posterior. Si el plugin ja es declara al projecte arrel o al catàleg de versions, segueix aquella configuració i no el dupliquis. navigation-fragment, navigation-ui i navigation-dynamic-features-fragment no són necessaris per a l'exemple purament Compose; navigation-testing és per a proves.

### 8.2. Exemple complet de navegació tipada

```kotlin
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable object Inici
@Serializable data class Detall(val id: Int)

@Composable
fun AppNavegacio() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Inici) {
        composable<Inici> {
            Button(onClick = { navController.navigate(Detall(42)) }) {
                Text("Veure detall")
            }
        }
        composable<Detall> { entrada ->
            val ruta = entrada.toRoute<Detall>()
            Column {
                Text("ID: ${ruta.id}")
                Button(onClick = { navController.popBackStack() }) { Text("Tornar") }
            }
        }
    }
}
```

`object` declara una instància única, adequada per a una ruta sense arguments. `data class` permet crear instàncies amb arguments diferents. @Serializable genera suport per serialitzar la ruta. `composable<T>` és una funció del NavGraphBuilder que registra una destinació i una lambda de contingut; no navega per si mateixa. `navigate(Detall(42))` demana una nova destinació al controlador. `popBackStack()` elimina l'entrada actual si és possible. `NavHostController` és el tipus retornat per rememberNavController; pots passar-lo a un composable, però sovint és més reutilitzable passar callbacks com onObrirDetall.

```kotlin
navController.navigate(Inici) {
    launchSingleTop = true
    popUpTo<Inici> { inclusive = false }
}
```

launchSingleTop evita duplicar la destinació si ja és al cim; popUpTo elimina entrades fins a la destinació indicada (inclusive=true també l'elimina). Passa identificadors petits en comptes d'objectes de domini grans; recupera les dades a la pantalla de destí.

## 9. Material 3, estils i tema

Material 3 és el sistema de disseny i la biblioteca de components que proporciona Button, Card, Scaffold, Switch, etc. MaterialTheme distribueix colors semàntics, tipografia i formes als composables descendents. No és una carpeta ni un paràmetre global mutable.

### 9.1. Color.kt, Type.kt, Theme.kt i Shape.kt

Solen estar dins ui/theme. Els noms de fitxer són convencions, no requisits.

```kotlin
// Color.kt
val Blau = Color(0xFF1565C0)
val BlauClar = Color(0xFF90CAF9)
val Blanc = Color(0xFFFFFFFF)
```

El format és 0xAARRGGBB: AA és alfa (FF opac), RR vermell, GG verd, BB blau. Pots importar Blau directament des d'un altre fitxer; no cal afegir tots els colors a ColorScheme. Els colors semàntics són rols com primary, no colors fixos.

```kotlin
// Type.kt
val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold),
    bodyMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Normal)
)
// Shape.kt (opcional)
val AppShapes = Shapes(small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp), large = RoundedCornerShape(20.dp))
// Theme.kt
private val ColorsClars = lightColorScheme(primary = Blau, onPrimary = Blanc)
private val ColorsFoscos = darkColorScheme(primary = BlauClar, onPrimary = Color.Black)
@Composable
fun AppTheme(fosc: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (fosc) ColorsFoscos else ColorsClars,
        typography = AppTypography, shapes = AppShapes, content = content)
}
```

A MainActivity: `setContent { AppTheme { AppNavegacio() } }`. Els descendents llegeixen el tema actiu. Els esquemes anteriors són mínims; per a una app final cal revisar tots els rols i contrastos. Els projectes generats poden tenir colors dinàmics d'Android 12+ que substitueixen els colors personalitzats si estan activats.

### 9.2. Com utilitzar MaterialTheme

| Rol de color | Ús |
|---|---|
| primary / onPrimary | Acció principal / contingut a sobre |
| primaryContainer / onPrimaryContainer | Contenidor destacat / contingut |
| secondary / onSecondary | Accents secundaris |
| tertiary / onTertiary | Accent complementari |
| background / onBackground | Fons general / contingut |
| surface / onSurface | Superfícies / contingut |
| surfaceVariant / onSurfaceVariant | Superfícies alternatives / contingut |
| error / onError | Error / contingut sobre error |
| outline | Vores i separadors |

```kotlin
Text("Títol", color = MaterialTheme.colorScheme.primary,
    style = MaterialTheme.typography.titleLarge)
Box(Modifier.background(MaterialTheme.colorScheme.surface,
    MaterialTheme.shapes.medium)) { Text("Contingut") }
```

Tipografia: displayLarge/Medium/Small per a textos molt destacats; headlineLarge/Medium/Small per a encapçalaments; titleLarge/Medium/Small per a títols; bodyLarge/Medium/Small per a contingut; labelLarge/Medium/Small per a etiquetes. Formes: extraSmall, small, medium, large, extraLarge. Les formes descriuen geometria, no mida física del component.

### 9.3. Defaults: quan s'utilitzen?

Els components Material 3 tenen objectes Defaults que construeixen configuracions específiques del component. No tots accepten un Color directament al paràmetre colors: sovint esperen ButtonColors, CardColors, etc.

```kotlin
Button(onClick = {}, shape = MaterialTheme.shapes.large,
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary)) { Text("Desar") }
Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)) {
    Text("Targeta", Modifier.padding(16.dp))
}
```

No existeix ButtonDefaults.cardColors. Usa els Defaults del component correcte. Altres exemples:

```kotlin
TextField(value = text, onValueChange = { text = it },
    textStyle = MaterialTheme.typography.bodyLarge,
    colors = TextFieldDefaults.colors(focusedContainerColor = MaterialTheme.colorScheme.surface))
Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
    Text("Inici", Modifier.padding(padding))
}
TopAppBar(title = { Text("Inici") },
    colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.primary,
        titleContentColor = MaterialTheme.colorScheme.onPrimary))
```

TopAppBar pot requerir @OptIn(ExperimentalMaterial3Api::class) segons versió. TextField pressuposa una variable text observable.

### 9.4. TextStyle i FontWeight

```kotlin
Text("Especial", style = MaterialTheme.typography.bodyMedium.copy(
    fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
```

copy conserva la resta de propietats de l'estil. Pots definir fontFamily, fontSize, fontWeight, letterSpacing, lineHeight i fontStyle. FontWeight: Thin (100), ExtraLight (200), Light (300), Normal (400), Medium (500), SemiBold (600), Bold (700), ExtraBold (800), Black (900). Per usar fonts pròpies, desa fitxers a res/font i crea `FontFamily(Font(R.font.nom_font))`.

## 10. Resources i icones

Android genera la classe R amb identificadors Int dels recursos. Importa la R del teu projecte, no android.R per error.

| Recurs | Fitxer/carpeta | Accés Compose |
|---|---|---|
| Text | res/values/strings.xml | stringResource(R.string.nom) |
| Color | res/values/colors.xml | colorResource(R.color.nom) |
| Dimensió | res/values/dimens.xml | dimensionResource(R.dimen.nom) |
| Imatge/vector | res/drawable/ | painterResource(R.drawable.nom) |
| Plurals | res/values/strings.xml | pluralStringResource(...) |

```xml
<resources>
    <string name="salutacio">Hola, %1$s!</string>
    <string name="desar">Desar</string>
</resources>
```

```kotlin
Text(stringResource(R.string.salutacio, "Anna"))
Button(onClick = {}) { Text(stringResource(R.string.desar)) }
Image(painter = painterResource(R.drawable.logo),
    contentDescription = stringResource(R.string.desar),
    modifier = Modifier.size(80.dp), contentScale = ContentScale.Fit)
```

En una imatge real, usa una descripció que identifiqui la imatge (no «Desar» si és un logotip); null si és purament decorativa. ContentScale.Fit conserva proporció i mostra tota la imatge; Crop omple la zona retallant si cal; FillBounds pot deformar-la.

### 10.1. Traduccions

Crea res/values/strings.xml com a conjunt per defecte i res/values-ca/strings.xml, res/values-es/strings.xml o res/values-en/strings.xml per a idiomes específics. Mantén les mateixes claus i tradueix només els valors. Android selecciona el recurs segons l'idioma i recorre al valor per defecte si falta una traducció. No cal un if per idioma.

### 10.2. Material Icons

Si el projecte usa Compose BOM, pots afegir `implementation("androidx.compose.material:material-icons-extended")` per tenir més icones clàssiques (comprova la disponibilitat a la versió del projecte).

```kotlin
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

IconButton(onClick = { println("Afegir") }, enabled = true) {
    Icon(imageVector = Icons.Default.Add, contentDescription = "Afegir",
        tint = MaterialTheme.colorScheme.primary)
}
```

ImageVector és el tipus de les icones vectorials. Icons.Default equival a Filled; altres famílies: Outlined, Rounded, Sharp, TwoTone (imports corresponents). Icon pot rebre imageVector o painter. IconButton proporciona una acció accessible; Icon sol no és un botó. També pots importar vectors de Material Symbols com a recursos drawable.

## 11. Exemple integrador

Exemple de llista de tasques amb estat al pare, callbacks, identificadors estables i Scaffold. És un exemple nou; no substitueix els patrons originals.

```kotlin
data class Tasca(val id: Int, val nom: String, val feta: Boolean = false)

@Composable
fun FilaTasca(tasca: Tasca, onCanvi: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(tasca.nom, Modifier.weight(1f))
        Switch(checked = tasca.feta, onCheckedChange = onCanvi)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTasques() {
    var tasques by remember { mutableStateOf(listOf(
        Tasca(1, "Estudiar"), Tasca(2, "Llegir")
    )) }
    Scaffold(topBar = { TopAppBar(title = { Text("Tasques") }) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tasques, key = { it.id }) { tasca ->
                Card {
                    FilaTasca(tasca, onCanvi = { nouValor ->
                        tasques = tasques.map {
                            if (it.id == tasca.id) it.copy(feta = nouValor) else it
                        }
                    })
                }
            }
        }
    }
}
```

Quan es prem un Switch, el fill comunica el Boolean nou. El pare crea una llista nova amb la tasca actualitzada; mutableStateOf detecta el canvi i Compose pot recompondre la UI afectada. La key conserva la identitat de cada fila. L'estat és temporal: no es desa en disc.

### Imports de consulta

```kotlin
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
```

Els imports amb * són útils per consultar famílies, però a un projecte pots deixar que Android Studio importi només els símbols necessaris. Evita barrejar androidx.compose.material (Material 2) i androidx.compose.material3 per als components de pantalla; les icones clàssiques són una excepció habitual.

### Diagnòstic ràpid

| Problema | Què revisar |
|---|---|
| El text no canvia | Estat observable i actualització del valor |
| El comptador torna a zero | remember o rememberSaveable |
| No reconeix by | Imports getValue/setValue |
| weight no disponible | Scope de Row o Column i fill directe |
| SpaceBetween no separa | El pare necessita espai sobrant |
| El fons no cobreix padding | Ordre de Modifier |
| Contingut sota TopAppBar | Aplicar innerPadding |
| Doble espai a la barra | Insets aplicats dues vegades |
| items espera Int | Import androidx.compose.foundation.lazy.items |
| Files perden estat quan es reordenen | key única i estable |
| Scroll amb alçada infinita | Evitar scrolls verticals niats sense límit |
| Ruta no serialitzable | Plugin i @Serializable |
| Colors del tema no s'apliquen | AppTheme envolta la UI; comprovar colors dinàmics |

---

**Abast i verificació:** manual ampliat a partir de Document sense títol.docx. S'han conservat els apartats originals, incloent les taules de Scaffold i recursos, i s'han corregit les imprecisions sobre recomposició, padding, weight, lazy i Material 3. Els fragments no s'han compilat a Android Studio; les versions de dependències s'han deixat com a marcadors perquè depenen del projecte.
