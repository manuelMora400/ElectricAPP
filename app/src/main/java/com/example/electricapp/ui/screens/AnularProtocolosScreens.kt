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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electricapp.R
import com.example.electricapp.data.remote.ProtocoloResponse
import com.example.electricapp.ui.components.etiquetaRol
import com.example.electricapp.ui.styles.EstilosBarra
import com.example.electricapp.ui.styles.EstilosTarjetas
import com.example.electricapp.ui.theme.Dimens
import com.example.electricapp.ui.theme.ElectricAppTheme
import com.example.electricapp.viewModel.AnularProtocolosState
import com.example.electricapp.viewModel.AnularProtocolosViewModel

@Composable
fun screensAnularProtocolos(
    idUsuario: Long,
    viewModel: AnularProtocolosViewModel = viewModel(),
    onVolver: () -> Unit
) {
    val protocolos by viewModel.protocolos.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.onUsuarioSesion(idUsuario)
        viewModel.cargarAnulables()
    }

    AnularProtocolosScreens(
        protocolos = protocolos,
        cargando = cargando,
        uiState = uiState,
        onProtocoloSeleccionado = viewModel::onProtocoloSeleccionado,
        onMotivoCambia = viewModel::onMotivoCambia,
        onConfirmar = viewModel::onConfirmarAnular,
        onCancelar = viewModel::onCancelar,
        onMensajeMostrado = viewModel::onMensajeMostrado,
        onVolver = onVolver
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnularProtocolosScreens(
    protocolos: List<ProtocoloResponse>,
    cargando: Boolean,
    uiState: AnularProtocolosState,
    onProtocoloSeleccionado: (ProtocoloResponse) -> Unit,
    onMotivoCambia: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
    onMensajeMostrado: () -> Unit,
    onVolver: () -> Unit
) {
    val snackbarState = remember { SnackbarHostState() }
    val mensajeExito = stringResource(R.string.anular_exito)

    LaunchedEffect(uiState.mensajeExito) {
        if (uiState.mensajeExito) {
            snackbarState.showSnackbar(mensajeExito)
            onMensajeMostrado()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.anular_titulo),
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
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioGrilla)
        ) {

            Text(
                text = stringResource(R.string.anular_ayuda),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )


            if (uiState.protocoloSeleccionado == null) {
                uiState.errorGeneral?.let { mensaje ->
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }


            when {
                cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                protocolos.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.anular_vacio),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioGrilla)
                ) {
                    items(protocolos, key = { it.idProtocolo }) { protocolo ->
                        ProtocoloItem(
                            protocolo = protocolo,
                            onClick = { onProtocoloSeleccionado(protocolo) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }

    uiState.protocoloSeleccionado?.let { protocolo ->
        DialogoAnular(
            protocolo = protocolo,
            uiState = uiState,
            onMotivoCambia = onMotivoCambia,
            onConfirmar = onConfirmar,
            onCancelar = onCancelar
        )
    }
}


@Composable
private fun ProtocoloItem(
    protocolo: ProtocoloResponse,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = EstilosTarjetas.colores(),
        border = EstilosTarjetas.bordeado()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.anular_protocolo_numero, protocolo.idProtocolo),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = protocolo.fechaPrueba.orEmpty().take(10),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                etiquetaRol(
                    texto = protocolo.resultadoPrueba.orEmpty(),
                    colorFondo = MaterialTheme.colorScheme.secondaryContainer,
                    colorTexto = MaterialTheme.colorScheme.onSecondaryContainer
                )
                etiquetaRol(
                    texto = stringResource(R.string.anular_estado_pendiente),
                    colorFondo = MaterialTheme.colorScheme.primaryContainer,
                    colorTexto = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun DialogoAnular(
    protocolo: ProtocoloResponse,
    uiState: AnularProtocolosState,
    onMotivoCambia: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!uiState.anulando) onCancelar() },
        title = {
            Text(stringResource(R.string.anular_dialogo_titulo, protocolo.idProtocolo))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.anular_dialogo_aviso),
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = uiState.motivo,
                    onValueChange = onMotivoCambia,
                    label = { Text(stringResource(R.string.anular_campo_motivo)) },
                    placeholder = { Text(stringResource(R.string.anular_placeholder_motivo)) },
                    isError = uiState.errorMotivo != null,
                    supportingText = { uiState.errorMotivo?.let { Text(it) } },
                    enabled = !uiState.anulando,
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                uiState.errorGeneral?.let { mensaje ->
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmar,
                enabled = !uiState.anulando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                if (uiState.anulando) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 0.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onError
                    )
                } else {
                    Text(stringResource(R.string.anular_boton_anular))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !uiState.anulando) {
                Text(stringResource(R.string.anular_boton_cancelar))
            }
        }
    )
}



@Preview(showBackground = true)
@Composable
fun AnularProtocolosVacioView() {
    ElectricAppTheme(false) {
        AnularProtocolosScreens(
            protocolos = emptyList(),
            cargando = false,
            uiState = AnularProtocolosState(),
            onProtocoloSeleccionado = {},
            onMotivoCambia = {},
            onConfirmar = {},
            onCancelar = {},
            onMensajeMostrado = {},
            onVolver = {}
        )
    }
}