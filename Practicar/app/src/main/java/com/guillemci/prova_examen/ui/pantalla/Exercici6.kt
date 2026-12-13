package com.guillemci.prova_examen.ui.pantalla

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar


val diesSetmana = listOf("Diumenge", "Dilluns", "Dimarts", "Dimecres", "Dijous", "Divendres", "Dissabte")

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewExercici6() {
    Exercici6(diesSetmana)
}

@Composable
fun Exercici6(valors : List<String>) {
    val Diumenge = 0
    var seleccionat by remember { mutableStateOf(Diumenge) }
    val avui = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1
    var habilitat by remember {
        mutableStateOf(true)
    }

    Column(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(start = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(text = "Quin dia vols l'entrega?", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

        DropDownButton(seleccionat, valors, tamany = 200, fontSize = 15, habilitat = habilitat) {
            seleccionat = it

        }

        Text(text = "Entrega: ${valors[seleccionat]}", fontSize = 18.sp)


        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(onClick = { seleccionat = avui }) {
                Text("Avui")
            }
            Button(onClick = { seleccionat = Diumenge }) {
                Text("Diumenge")
            }
        }

        Text("habilitat:")
            Switch(
                checked = habilitat,
                onCheckedChange = { habilitat = it }
            )
    }
}

@Composable
fun DropDownButton(
    seleccionat : Int,
    llista : List<String>,
    modifier : Modifier = Modifier,
    tamany : Int = 130,
    fontSize : Int = 13,
    habilitat : Boolean = true,
    colorPrimariContenidor : Color = MaterialTheme.colorScheme.primaryContainer,
    colorPrimariText : Color = MaterialTheme.colorScheme.onPrimaryContainer,
    colorPrimariSeleccionat : Color = MaterialTheme.colorScheme.primary,
    colorPrimariTextSeleccionat : Color = MaterialTheme.colorScheme.onPrimary,
    enclicar : (Int) -> Unit,
) {

    var activa by remember { mutableStateOf(false) }

    if (!habilitat)
        activa = false

    Column(modifier = modifier.width(width = tamany.dp).background(colorPrimariContenidor).padding(2.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().background(colorPrimariSeleccionat)) {
            Text(text = llista[seleccionat], modifier = Modifier.weight(1f), fontSize = fontSize.sp, color = colorPrimariTextSeleccionat)
             Icon(
                imageVector =
                    if (activa && habilitat)
                        Icons.Filled.ArrowDropUp
                    else
                        Icons.Filled.ArrowDropDown,
                contentDescription =
                    if (activa)
                        "DropUp"
                    else
                        "arrowDown",
                modifier
                    .size((fontSize + 2).dp)
                    .clickable {activa = !activa})
        }
        if (activa && habilitat) {
            llista.forEachIndexed { index, string ->
                Row(modifier.fillMaxWidth().then(if(index == seleccionat) Modifier.background(colorPrimariSeleccionat) else modifier)) {
                    Text(text = string, fontSize = fontSize.sp, modifier = Modifier.clickable{
                        enclicar(index)
                        activa = false
                    }, color = if (index == seleccionat) colorPrimariTextSeleccionat else colorPrimariText)
                }
            }
        }
    }
}