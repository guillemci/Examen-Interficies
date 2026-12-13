package com.guillemci.prova_examen.ui.pantalla

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.enums.EnumEntries

enum class Sexe {
    HOME,
    DONA,
    NGA
}

@Preview
@Composable
fun PreviewExercici1() {
    Exercici1(Sexe.entries)
}

@Composable
fun <T : Enum<T>>Exercici1(valorsEnum : List<T>) {
    var element by remember { mutableStateOf(valorsEnum[0]) }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {

        Text("Amb caselles")
        CasellesEnums(valorsEnum, enClickarCheck = { element = it }, esClicat = { it == element })

        Text("Amb interruptor")
        SwitchEnum(opcio1 = valorsEnum[0], opcio2 = valorsEnum[1], element) {
            element = it
        }

        Text(text = "sexe seleccionat ${element}")

        Button(onClick = { if (element == valorsEnum[0]) element = valorsEnum[1] else element = valorsEnum[0] }) {
            Text("Canvia l'opcio")
        }
    }
}

@Composable
fun <T : Enum<T>> CasellesEnums(
    valors: List<T>,
    enClickarCheck : (T) -> Unit,
    esClicat : (T) -> Boolean
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        valors.forEach { valorEnum ->
            Checkbox(
                onCheckedChange = { enClickarCheck(valorEnum) },
                checked = esClicat(valorEnum)
            )
            Text(text = valorEnum.toString(), modifier = Modifier.padding(end = 10.dp))
        }
    }
}

@Composable
fun <T : Enum<T>> SwitchEnum(
    opcio1 : T,
    opcio2 : T,
    valor : T,
    enClickarSwitch : (T) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = opcio1.toString())
        Switch(checked = opcio2 == valor, onCheckedChange = { enClickarSwitch(if (opcio2 == valor) opcio1 else opcio2 ) } )
        Text(text = opcio2.toString())
    }
}