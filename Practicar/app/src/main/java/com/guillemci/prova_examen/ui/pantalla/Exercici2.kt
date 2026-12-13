package com.guillemci.prova_examen.ui.pantalla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class NivellAngles {
    VLORP,
    BAIX,
    MITJA,
    ALT,
}

@Preview
@Composable
fun PreviewExercici2() {
    Exercici2(NivellAngles.entries)
}

@Composable
fun <T : Enum<T>> Exercici2(valors : List<T>) {

    require(valors.size > 1) {
        throw Exception("espabila")
    }

    var nivell by remember { mutableStateOf<T>(valors[valors.size / 2]) }

    Column(modifier = Modifier.width(900.dp)) {
        sliderAngles(nivell = nivell.ordinal.toFloat(), enCanviarValor = { nivell = valors[it.roundToInt()] }, valors.size)
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            valors.forEach {
                Text(text = "$it")
            }
        }
        Text("Text: ${nivell}")
        Button(onClick = { nivell = valors[valors.size - 1]}) {
            Text("He aprovat l'examen")
        }
    }
}

@Composable
fun sliderAngles(nivell : Float, enCanviarValor : (Float) -> Unit, nombreValors : Int) {
    Slider(
        value = nivell,
        onValueChange = enCanviarValor,
        valueRange = 0f..nombreValors.toFloat() - 1,
        steps = nombreValors - 2
    )
}