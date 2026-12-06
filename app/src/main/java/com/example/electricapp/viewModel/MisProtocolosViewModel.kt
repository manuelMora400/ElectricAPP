package com.example.electricapp.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.electricapp.data.ProtocoloRepository
import com.example.electricapp.data.remote.ProtocoloResponse
import com.example.electricapp.model.FiltrosProtocolos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Collections.emptyList

class MisProtocolosViewModel() : ViewModel() {

    private val repositorio = ProtocoloRepository()

    private val _todos = MutableStateFlow<List<ProtocoloResponse>>(emptyList())

    private val _filtro = MutableStateFlow(FiltrosProtocolos.TODOS)
    val filtro: StateFlow<FiltrosProtocolos> = _filtro.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val protocolos : StateFlow<List<ProtocoloResponse>> =
        combine(_todos, _filtro){ lista , filtro ->

            when(filtro){
                FiltrosProtocolos.TODOS -> lista
                FiltrosProtocolos.PENDIENTES -> lista.filter {
                    it.estadoProtocolo == "PENDIENTE"
                }
                FiltrosProtocolos.FORMALIZADOS -> lista.filter {
                    it.estadoProtocolo == "FORMALIZADO"
                }
                FiltrosProtocolos.ANULADOS -> lista.filter {
                    it.estadoProtocolo == "ANULADO"
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cargar(idTecnico : Long){
        if(idTecnico == 0L){
            _error.value = "No se pudo cargar"
            return
        }
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _todos.value = repositorio.protocolosDelTecnico(idTecnico)
            } catch (e: Exception) {
                _error.value = e.message ?: "Ocurrio un error inesperado"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun onFiltroCambia(filtro: FiltrosProtocolos) {
        _filtro.value = filtro
    }
}