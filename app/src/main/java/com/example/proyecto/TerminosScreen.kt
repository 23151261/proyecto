package com.example.proyecto

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val VerdeOscuro = Color(0xFF0B3D2E)

private data class SeccionRes(val tituloRes: Int, val textoRes: Int)

private val secciones = listOf(
    SeccionRes(R.string.terms_s1_t, R.string.terms_s1_b),
    SeccionRes(R.string.terms_s2_t, R.string.terms_s2_b),
    SeccionRes(R.string.terms_s3_t, R.string.terms_s3_b),
    SeccionRes(R.string.terms_s4_t, R.string.terms_s4_b),
    SeccionRes(R.string.terms_s5_t, R.string.terms_s5_b),
    SeccionRes(R.string.terms_s6_t, R.string.terms_s6_b),
    SeccionRes(R.string.terms_s7_t, R.string.terms_s7_b),
    SeccionRes(R.string.terms_s8_t, R.string.terms_s8_b),
    SeccionRes(R.string.terms_s9_t, R.string.terms_s9_b),
    SeccionRes(R.string.terms_s10_t, R.string.terms_s10_b),
    SeccionRes(R.string.terms_s11_t, R.string.terms_s11_b)
)

@Composable
fun TerminosScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            Text(stringResource(R.string.action_go_back), color = VerdeOscuro)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(stringResource(R.string.terms_title), fontSize = 26.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                stringResource(R.string.terms_updated),
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                stringResource(R.string.terms_intro),
                fontSize = 14.sp
            )

            secciones.forEach { seccion ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(seccion.tituloRes), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(stringResource(seccion.textoRes), fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = VerdeOscuro)
        ) {
            Text(stringResource(R.string.action_understood))
        }
    }
}