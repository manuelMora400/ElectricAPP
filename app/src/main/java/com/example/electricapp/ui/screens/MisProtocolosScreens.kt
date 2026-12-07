package com.example.electricapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electricapp.R
import com.example.electricapp.data.remote.ProtocoloResponse
import com.example.electricapp.model.FiltrosProtocolos
import com.example.electricapp.ui.components.etiquetaRol
import com.example.electricapp.ui.styles.EstilosBarra
import com.example.electricapp.ui.styles.EstilosTarjetas
import com.example.electricapp.viewModel.MisProtocolosViewModel



@Composable
fun screensMisProtocolos(
    idTecnico: Long,
    viewModel: MisProtocolosViewModel = viewModel(),
    onProtocoloClick: (Long) -> Unit,
    onVolver: () -> Unit
) {
    val protocolos by viewModel.protocolos.collectAsStateWithLifecycle()
    val filtro by viewModel.filtro.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    LaunchedEffect(idTecnico) { viewModel.cargar(idTecnico) }

    MisProtocolosScreens(
        protocolos = protocolos,
        filtro = filtro,
        cargando = cargando,
        error = error,
        onFiltroCambia = viewModel::onFiltroCambia,
        onReintentar = { viewModel.cargar(idTecnico) },
        onProtocoloClick = onProtocoloClick,
        onVolver = onVolver
    )
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisProtocolosScreens(
    protocolos: List<ProtocoloResponse>,
    filtro: FiltrosProtocolos,
    cargando: Boolean,
    error: String?,
    onFiltroCambia: (FiltrosProtocolos) -> Unit,
    onReintentar: () -> Unit,
    onProtocoloClick: (Long) -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.mis_titulo),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            painter = painterResource(R.drawable.ic_volver),
                            contentDescription = stringResource(R.string.volver)
                        )
                    }
                },
                colors = EstilosBarra.colores()
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp, top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.mis_ayuda),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FiltrosProtocolos.values().toList()) { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { onFiltroCambia(opcion) },
                        label = { Text(textoFiltro(opcion)) }
                    )
                }
            }

            when {
                cargando -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }

                error != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    TextButton(onClick = onReintentar) {
                        Text(stringResource(R.string.mis_reintentar))
                    }
                }

                protocolos.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            if (filtro == FiltrosProtocolos.TODOS) R.string.mis_vacio
                            else R.string.mis_vacio_filtro
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(protocolos, key = { it.idProtocolo }) { protocolo ->
                        MiProtocoloItem(
                            protocolo = protocolo,
                            onClick = { onProtocoloClick(protocolo.idProtocolo) }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun MiProtocoloItem(protocolo: ProtocoloResponse, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = EstilosTarjetas.colores(),
        border = EstilosTarjetas.bordeado()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.mis_protocolo_numero, protocolo.idProtocolo),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = fechaCorta(protocolo.fechaPrueba),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                etiquetaRol(
                    texto = protocolo.resultadoPrueba.orEmpty().lowercase().replaceFirstChar { it.uppercase() },
                    colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                    colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
                )

                when (protocolo.estadoProtocolo) {
                    "FORMALIZADO" -> etiquetaRol(
                        texto = stringResource(R.string.mis_estado_formalizado),
                        colorFondo = MaterialTheme.colorScheme.primaryContainer,
                        colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    "ANULADO" -> etiquetaRol(
                        texto = stringResource(R.string.mis_estado_anulado),
                        colorFondo = MaterialTheme.colorScheme.errorContainer,
                        colorTexto = MaterialTheme.colorScheme.onErrorContainer
                    )
                    else -> etiquetaRol(
                        texto = stringResource(R.string.mis_estado_pendiente),
                        colorFondo = MaterialTheme.colorScheme.tertiaryContainer,
                        colorTexto = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }


            if (protocolo.estadoProtocolo == "ANULADO" && !protocolo.motivoAnulacion.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.mis_motivo_anulacion, protocolo.motivoAnulacion),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}



@Composable
private fun textoFiltro(filtro: FiltrosProtocolos): String = stringResource(
    when (filtro) {
        FiltrosProtocolos.TODOS -> R.string.mis_filtro_todos
        FiltrosProtocolos.PENDIENTES -> R.string.mis_filtro_pendientes
        FiltrosProtocolos.FORMALIZADOS -> R.string.mis_filtro_formalizados
        FiltrosProtocolos.ANULADOS -> R.string.mis_filtro_anulados
    }
)


private fun fechaCorta(iso: String?): String {
    if (iso.isNullOrBlank()) return ""
    val m = Regex("""(\d{4})-(\d{2})-(\d{2})[T ](\d{2}):(\d{2})""").find(iso) ?: return iso
    val (anio, mes, dia, hora, min) = m.destructured
    return "$dia/$mes/$anio $hora:$min"
}