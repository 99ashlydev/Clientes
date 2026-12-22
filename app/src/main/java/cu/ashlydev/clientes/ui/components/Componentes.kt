package cu.ashlydev.clientes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cu.ashlydev.clientes.ui.theme.TikTokGray
import cu.ashlydev.clientes.ui.theme.TikTokGrayLight
import cu.ashlydev.clientes.ui.theme.TikTokPink
import cu.ashlydev.clientes.ui.theme.TikTokSurface
import cu.ashlydev.clientes.ui.theme.TikTokTextPrimary
import cu.ashlydev.clientes.ui.theme.TikTokTextSecondary
import cu.ashlydev.clientes.ui.theme.TikTokWhite

@Composable
fun PantallaHeader(
    titulo: String,
    onBack: (() -> Unit)? = null,
    accion: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = TikTokTextPrimary
                )
            }
        } else {
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = titulo,
            color = TikTokTextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (accion != null) accion()
    }
}

@Composable
fun TarjetaTikTok(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contenido: @Composable () -> Unit
) {
    val m = if (onClick != null) modifier.clickable { onClick() } else modifier
    Column(
        modifier = m
            .clip(RoundedCornerShape(14.dp))
            .background(TikTokSurface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        contenido()
    }
}

@Composable
fun CampoTexto(
    valor: String,
    onValorChange: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    teclado: KeyboardType = KeyboardType.Text,
    multilinea: Boolean = false,
    maxLineas: Int = if (multilinea) 4 else 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        label = { Text(etiqueta) },
        modifier = modifier.fillMaxWidth(),
        singleLine = !multilinea,
        maxLines = maxLineas,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TikTokTextPrimary,
            unfocusedTextColor = TikTokTextPrimary,
            focusedBorderColor = TikTokPink,
            unfocusedBorderColor = TikTokGrayLight,
            focusedLabelColor = TikTokPink,
            unfocusedLabelColor = TikTokTextSecondary,
            cursorColor = TikTokPink
        )
    )
}

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    color: Color = TikTokPink
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = TikTokWhite,
            disabledContainerColor = TikTokGrayLight,
            disabledContentColor = TikTokGray
        ),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun ChipEtiqueta(
    texto: String,
    onClick: (() -> Unit)? = null,
    colorFondo: Color = TikTokPink.copy(alpha = 0.12f),
    colorTexto: Color = TikTokPink
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(colorFondo)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = texto, color = colorTexto, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun AvatarInicial(nombre: String, modifier: Modifier = Modifier) {
    val inicial = nombre.trim().firstOrNull()?.uppercase() ?: "?"
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(TikTokPink.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = inicial, color = TikTokPink, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}

@Composable
fun Buscador(
    valor: String,
    onValorChange: (String) -> Unit,
    placeholder: String = "Buscar..."
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorChange,
        placeholder = { Text(placeholder, color = TikTokTextSecondary) },
        leadingIcon = {
            Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = TikTokTextSecondary)
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TikTokTextPrimary,
            unfocusedTextColor = TikTokTextPrimary,
            focusedBorderColor = TikTokPink,
            unfocusedBorderColor = TikTokGrayLight,
            cursorColor = TikTokPink,
            focusedContainerColor = TikTokSurface,
            unfocusedContainerColor = TikTokSurface
        )
    )
}

@Composable
fun SeparadorVertical(altura: Int = 8) {
    Spacer(Modifier.height(altura.dp))
}

@Composable
fun EstadoVacio(titulo: String, subtitulo: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = titulo, color = TikTokTextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = subtitulo, color = TikTokTextSecondary, fontSize = 14.sp)
    }
}