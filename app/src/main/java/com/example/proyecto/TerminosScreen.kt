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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

private val VerdeOscuro = Color(0xFF0B3D2E)

private data class Seccion(val titulo: String, val texto: String)

private val secciones = listOf(
    Seccion(
        "1. Aceptación de los Términos",
        "Al acceder, navegar o utilizar la aplicación EcoRescate, aceptas estar vinculado/a por estos Términos y Condiciones y por nuestro Aviso de Privacidad. Si no estás de acuerdo con alguno de los puntos descritos, te pedimos que te abstengas de utilizar la aplicación."
    ),
    Seccion(
        "2. Objetivo del Servicio",
        "EcoRescate es una plataforma ciudadana para reportar incidentes ambientales urbanos, como basureros a cielo abierto, contaminación o estancamiento de agua, tala de árboles y mala calidad del aire. Los reportes se canalizan a la autoridad correspondiente para su atención y seguimiento."
    ),
    Seccion(
        "3. Uso del Servicio",
        "Elegibilidad: Debes ser mayor de edad o contar con la autorización y supervisión de tus padres o tutores legales para utilizar esta aplicación.\n\nCuenta de usuario: Eres responsable de mantener la confidencialidad de tus credenciales de acceso (correo y contraseña), así como de todas las actividades que ocurran bajo tu cuenta.\n\nTipos de cuenta: Existen cuentas de Ciudadano y de Autoridad. Las cuentas de Autoridad son exclusivas para personal de dependencias municipales o gubernamentales."
    ),
    Seccion(
        "4. Reportes Ciudadanos",
        "Los reportes deben ser verídicos y referirse a incidentes ambientales reales. Está prohibido enviar reportes falsos, repetidos de mala fe, ofensivos o que busquen perjudicar a otras personas.\n\nAl enviar un reporte, aceptas que la categoría, la descripción, las fotografías y la ubicación sean compartidas con la autoridad responsable de atenderlo.\n\nEcoRescate canaliza los reportes, pero no garantiza que la autoridad los atienda dentro de un plazo determinado ni que el problema se resuelva."
    ),
    Seccion(
        "5. Fotografías y Ubicación",
        "Para enviar un reporte, la aplicación puede solicitar acceso a tu cámara, galería y ubicación GPS. Estos permisos se usan únicamente para documentar y localizar el incidente.\n\nNo subas imágenes en las que aparezcan personas identificables, menores de edad, placas de vehículos o información personal de terceros. Eres responsable del contenido que cargues."
    ),
    Seccion(
        "6. EcoPuntos",
        "Los EcoPuntos son un reconocimiento por la participación ciudadana. No tienen valor monetario, no son canjeables por dinero y pueden modificarse o cancelarse. Se otorgan por reportes válidos, y pueden retirarse si se detecta uso indebido de la aplicación."
    ),
    Seccion(
        "7. Protección de Datos Personales",
        "EcoRescate recopila tu nombre, correo electrónico, teléfono (opcional), barrio de residencia y los datos de tus reportes. Estos datos se usan para gestionar tu cuenta, dar seguimiento a tus reportes y mejorar el servicio.\n\nNo vendemos tu información personal. Solo se comparte con las autoridades que atienden tus reportes cuando es necesario para darles seguimiento."
    ),
    Seccion(
        "8. Conductas Prohibidas",
        "Queda prohibido: usar la aplicación con fines distintos a los ambientales, suplantar la identidad de otra persona o de una autoridad, intentar acceder a cuentas ajenas, alterar o dañar el funcionamiento de la aplicación y publicar contenido ilegal u ofensivo.\n\nEl incumplimiento puede resultar en la suspensión o eliminación de tu cuenta."
    ),
    Seccion(
        "9. Limitación de Responsabilidad",
        "EcoRescate se ofrece tal como está. No nos hacemos responsables por retrasos o falta de respuesta de las autoridades, por interrupciones del servicio, ni por daños derivados del uso de la aplicación o de la información publicada por otros usuarios."
    ),
    Seccion(
        "10. Modificaciones",
        "Podemos actualizar estos Términos y Condiciones en cualquier momento. Los cambios se publicarán en la aplicación y, al seguir utilizándola, aceptas la versión vigente."
    ),
    Seccion(
        "11. Contacto",
        "Si tienes dudas sobre estos términos o sobre el uso de tus datos, puedes escribirnos desde la sección de Contacto de la aplicación."
    )
)

@Composable
fun TerminosScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        TextButton(onClick = { navController.popBackStack() }) {
            Text("← Regresar", color = VerdeOscuro)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Términos y Condiciones", fontSize = 26.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Última actualización: 21 de septiembre de 2026",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Bienvenido/a a EcoRescate. Por favor, lee detenidamente los siguientes términos y condiciones antes de utilizar nuestros servicios o registrarte en la aplicación.",
                fontSize = 14.sp
            )

            secciones.forEach { seccion ->
                Spacer(modifier = Modifier.height(16.dp))
                Text(seccion.titulo, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(seccion.texto, fontSize = 14.sp)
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
            Text("Entendido")
        }
    }
}