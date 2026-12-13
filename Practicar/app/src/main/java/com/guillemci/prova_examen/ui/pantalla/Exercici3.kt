package com.guillemci.prova_examen.ui.pantalla

import android.graphics.drawable.Icon
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

data class Estat(val boolean: Boolean?, val missatge: String) {

}

@Preview
@Composable
fun Exercici3Preview() {
    Exercici3()
}

@Composable
fun Exercici3() {
    var escrit by remember { mutableStateOf("") }
    var estatText = esCorrecte(escrit)


    Column() {
        CampNumero(enCanviarValor = { escrit = it }, valor = escrit, label = "Numero de l'1 al 100", estatText.boolean)
        Text(text = estatText.missatge)
    }
}

fun esCorrecte(input : String) : Estat {
    if (input.isEmpty())
        return Estat(null, "Escriu un número de l'1 al 100")

    val numeroProcesat = input.toIntOrNull()

    if (numeroProcesat == null)
        return Estat(false, "Això no és un número enter")

    if (numeroProcesat > 100 || numeroProcesat < 1 )
        return Estat(false, "El número ${numeroProcesat} ha d'estar entre 1 i 100")

    return Estat(true, "numero Correcte: ${numeroProcesat}")
}

@Composable
fun CampNumero(enCanviarValor : (String) -> Unit, valor : String, label : String, estat : Boolean?) {
    val icona = when (estat) {
        true -> Icons.Filled.CheckCircle
        false -> Icons.Filled.Error
        else -> null
    }

    OutlinedTextField(
        onValueChange = enCanviarValor,
        value = valor,
        label = { Text(text = label, color =
            if (estat == true)
                Color.Green
            else if (estat == false)
                Color.Red
            else
                Color.Unspecified
        ) },
        colors = if (estat == true) {
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Green
            )
        } else if (estat == false) {
            OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Red
            )
        } else {
            OutlinedTextFieldDefaults.colors()
        },
        isError = if (estat == false) true else false,
        trailingIcon = {
            if (icona != null) {
                Icon(
                    imageVector = icona,
                    contentDescription = when (estat) {
                        true -> "correcte"
                        false -> "incorrecte"
                        else -> "vuit"
                    }, tint = if (estat == true)
                        Color.Green
                    else Color.Red
                )
            }
        },

    )
}