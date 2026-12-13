package com.guillemci.prova_examen.ui.pantalla

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

val colors = listOf(
    "Vermell", "Verd", "Blau", "Groc", "Taronja", "Lila", "Rosa", "Negre", "Blanc", "Gris"
)
val colorsInicials = listOf(false, true, false, false, true, false, false, false, true, false)

@Preview
@Composable
fun PreviewExercici7() {
    Exercici7(valors = colors, estatValors = colorsInicials)
}

@Composable
fun Exercici7(valors : List<String>, estatValors : List<Boolean>) {
    var Seleccionats = valors.filterIndexed { index, _ ->
        estatValors[index]
    }.joinToString()
    
    var estats by remember { mutableStateOf(estatValors) }



    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp, 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("tria els colors preferits")

        MulitpleChoiceFrame(text = "tria els colors preferits", valors, estats) { nouEstat, indexAfectat ->
            val nousEstats = estats.mapIndexed { indexMap, bool ->
                if (indexAfectat == indexMap)
                    nouEstat
                else
                    bool
            }

            estats = nousEstats
        }

        Text(text = "colors seleccionats ${Seleccionats}")

        Row() {

        }
    }
}

@Composable
fun MulitpleChoiceFrame(
    text : String,
    valors : List<String>,
    estatValors : List<Boolean>,
    maxim : Int = 4,
    colorPrimariContenidor : Color = MaterialTheme.colorScheme.primaryContainer,
    colorPrimariText : Color = MaterialTheme.colorScheme.onPrimaryContainer,
    colorPrimariSeleccionat : Color = MaterialTheme.colorScheme.primary,
    colorPrimariTextSeleccionat : Color = MaterialTheme.colorScheme.onPrimary,
    encambiarSwitch : (Boolean, Int) -> Unit,

    ) {

    val total = estatValors.count { it }

    Column(modifier = Modifier.fillMaxWidth().border(2.dp, colorPrimariText, shape = RoundedCornerShape(12.dp)).padding(8.dp).verticalScroll(rememberScrollState())) {
        Text(text = text, modifier = Modifier.fillMaxWidth().background(colorPrimariContenidor), color = colorPrimariText)
        valors.forEachIndexed { index, string ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Switch(onCheckedChange = { encambiarSwitch(it, index)}, checked = estatValors[index], enabled =
                    if (estatValors[index] || (total < maxim))
                        true
                    else
                        false
                )
                Text(text = string, modifier = Modifier.fillMaxWidth()
                    .then(
                        if (estatValors[index])
                            Modifier.background(colorPrimariSeleccionat)
                        else
                            Modifier.background(colorPrimariContenidor)
                    ),
                    color = if (estatValors[index]) colorPrimariTextSeleccionat else colorPrimariText
                )
            }
        }
    }
}