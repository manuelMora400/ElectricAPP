package com.example.electricapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electricapp.data.ProtocoloRepository
import com.example.electricapp.data.remote.ProtocoloResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnularProtocolosState(
    val protocoloSeleccionado: ProtocoloResponse? = null,
    val motivo: String = "",
    val errorMotivo: String? = null,
    val errorGeneral: String? = null,
    val anulando: Boolean = false,
    val mensajeExito: Boolean = false
)

class AnularProtocolosViewModel : ViewModel() {

    private val repositorio = ProtocoloRepository()

    private var idUsuario = 0L

    private val _protocolos = MutableStateFlow<List<ProtocoloResponse>>(emptyList())
    val protocolos: StateFlow<List<ProtocoloResponse>> = _protocolos.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _uiState = MutableStateFlow(AnularProtocolosState())
    val uiState: StateFlow<AnularProtocolosState> = _uiState.asStateFlow()

    fun onUsuarioSesion(id: Long) {
        idUsuario = id
    }

    fun cargarAnulables() {
        viewModelScope.launch {
            _cargando.value = true
            try {
                _protocolos.value = repositorio.listarAnulables()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorGeneral = e.message ?: "Ocurrió un error inesperado") }
            } finally {
                _cargando.value = false
            }
        }
    }

    fun onProtocoloSeleccionado(protocolo: ProtocoloResponse) {
        _uiState.update {
            it.copy(
                protocoloSeleccionado = protocolo,
                motivo = "",
                errorMotivo = null,
                errorGeneral = null,
                mensajeExito = false
            )
        }
    }

    fun onMotivoCambia(valor: String) {
        _uiState.update { it.copy(motivo = valor, errorMotivo = null, errorGeneral = null) }
    }

    fun onCancelar() {
        _uiState.update {
            it.copy(protocoloSeleccionado = null, motivo = "", errorMotivo = null, errorGeneral = null)
        }
    }

    fun onConfirmarAnular() {
        val estado = _uiState.value
        val protocolo = estado.protocoloSeleccionado ?: return
        if (estado.anulando) return

        val motivo = estado.motivo.trim()

        val errorMotivo =
            if (motivo.isBlank()) {
                "El motivo es obligatorio"
            } else if (motivo.length !in 10..200) {
                "El motivo debe tener entre 10 y 200 caracteres"
            } else
                null

        if (errorMotivo != null) {
            _uiState.update { it.copy(errorMotivo = errorMotivo) }
            return
        }

        if (idUsuario == 0L) {
            _uiState.update { it.copy(errorGeneral = "No se pudo anular, vuelva a iniciar sesion") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(anulando = true, errorGeneral = null) }
            try {
                repositorio.anularProtocolo(protocolo.idProtocolo, motivo, idUsuario)


                _protocolos.update { lista -> lista.filter { it.idProtocolo != protocolo.idProtocolo } }
                _uiState.value = AnularProtocolosState(mensajeExito = true)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(anulando = false, errorGeneral = e.message ?: "Ocurrió un error inesperado")
                }
            }
        }
    }

    fun onMensajeMostrado() {
        _uiState.update { it.copy(mensajeExito = false) }
    }
}