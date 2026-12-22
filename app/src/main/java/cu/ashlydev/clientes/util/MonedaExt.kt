package cu.ashlydev.clientes.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import cu.ashlydev.clientes.data.prefs.AjustesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MonedaViewModel @Inject constructor(
    ajustes: AjustesStore
) : ViewModel() {
    val moneda: StateFlow<String> = ajustes.moneda
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "USD")
}

@Composable
fun rememberMoneda(): String {
    val vm: MonedaViewModel = hiltViewModel()
    val m by vm.moneda.collectAsState()
    return m
}