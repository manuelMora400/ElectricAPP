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
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.electricapp.R
import com.example.electricapp.model.FormularioEquipos
import com.example.electricapp.model.FormularioRegistros
import com.example.electricapp.model.Rol
import com.example.electricapp.ui.components.LogoPerfil
import com.example.electricapp.ui.components.etiquetaRol
import com.example.electricapp.ui.styles.EstilosBarra
import com.example.electricapp.ui.styles.EstilosTarjetas
import com.example.electricapp.ui.theme.Dimens
import com.example.electricapp.ui.theme.ElectricAppTheme
import com.example.electricapp.viewModel.EquiposViewModel


@Composable
fun screensEquipos(
    viewModel: EquiposViewModel = viewModel(),
    onAgregarEquipo: () -> Unit,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val equipos by viewModel.equipos.collectAsStateWithLifecycle()
    val clientes by viewModel.clientes.collectAsStateWithLifecycle()
    val clienteSeleccion by viewModel.clienteSeleccion.collectAsStateWithLifecycle()
    val cargando by viewModel.cargando.collectAsStateWithLifecycle()

    EquiposScreens(
        uiState = uiState,
        equipos = equipos,
        clientes = clientes,
        clienteSeleccion = clienteSeleccion,
        cargando = cargando,
        onAgregarEquipo = onAgregarEquipo,
        onVolver = onVolver,
        onSeleccionCliente = viewModel::onClienteSeleccion
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquiposScreens(
    uiState: FormularioEquipos,
    equipos: List<FormularioEquipos>,
    clientes: List<FormularioRegistros>,
    clienteSeleccion: FormularioRegistros?,
    cargando: Boolean,
    onAgregarEquipo: () -> Unit,
    onVolver: () -> Unit,
    onSeleccionCliente: (FormularioRegistros) -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAgregarEquipo,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.background
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_agregar),
                    contentDescription = stringResource(R.string.agregar_equipo)
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.titulo_equipos_sistema),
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


            Column(verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico)) {
                Text(
                    text = stringResource(R.string.titulo_lista_equipos),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.ayuda_lista_equipos),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }


            uiState.errorGeneral?.let { mensaje ->
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            SelectorCliente(
                clientes = clientes,
                seleccion = clienteSeleccion,
                onSeleccion = onSeleccionCliente
            )

            when {
                clienteSeleccion == null -> MensajeCentrado(
                    stringResource(R.string.equipos_selecciona_cliente)
                )

                cargando -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

                equipos.isEmpty() -> MensajeCentrado(
                    stringResource(R.string.equipos_cliente_sin_equipos)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioGrilla)
                ) {
                    items(equipos, key = { it.id }) { equipo ->
                        EquipoItem(equipo)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorCliente(
    clientes: List<FormularioRegistros>,
    seleccion: FormularioRegistros?,
    onSeleccion: (FormularioRegistros) -> Unit
) {

    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = seleccion?.nombre ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(stringResource(R.string.equipos_campo_cliente)) },
            placeholder = { Text(stringResource(R.string.equipos_placeholder_cliente)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            clientes.forEach { cliente ->
                DropdownMenuItem(
                    text = { Text(cliente.nombre) },
                    onClick = {
                        onSeleccion(cliente)
                        expandido = false
                    }
                )
            }
        }
    }
}


@Composable
private fun EquipoItem(equipo: FormularioEquipos) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = EstilosTarjetas.colores(),
        border = EstilosTarjetas.bordeado()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LogoPerfil(
                iniciales = equipo.tag.take(2).uppercase(),
                onClick = {}
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = equipo.tag,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(
                        R.string.equipo_tipo_instalacion,
                        equipo.tipo,
                        equipo.instalacion
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                etiquetaRol(
                    texto = equipo.cliente,
                    colorFondo = MaterialTheme.colorScheme.primaryContainer,
                    colorTexto = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}


@Composable
private fun MensajeCentrado(texto: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}


private val clientesEjemplo = listOf(
    FormularioRegistros(id = 1, nombre = "Marcela Fuentes Rojas", rol = Rol.CLIENTE),
    FormularioRegistros(id = 2, nombre = "Patricio Navarro Soto", rol = Rol.CLIENTE)
)

@Preview(showBackground = true)
@Composable
fun EquiposSinSeleccionView() {
    ElectricAppTheme(false) {
        EquiposScreens(
            uiState = FormularioEquipos(),
            equipos = emptyList(),
            clientes = clientesEjemplo,
            clienteSeleccion = null,
            cargando = false,
            onAgregarEquipo = {},
            onVolver = {},
            onSeleccionCliente = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EquiposConDatosView() {
    ElectricAppTheme(false) {
        EquiposScreens(
            uiState = FormularioEquipos(),
            equipos = listOf(
                FormularioEquipos(
                    id = 1, tag = "TR-01", tipo = "Transformador",
                    instalacion = "Planta Lampa", cliente = "Marcela Fuentes Rojas"
                )
            ),
            clientes = clientesEjemplo,
            clienteSeleccion = clientesEjemplo[0],
            cargando = false,
            onAgregarEquipo = {},
            onVolver = {},
            onSeleccionCliente = {}
        )
    }
}