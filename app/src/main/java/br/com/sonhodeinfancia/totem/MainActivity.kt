package br.com.sonhodeinfancia.totem

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import br.com.sonhodeinfancia.totem.data.OrderRepository
import br.com.sonhodeinfancia.totem.payment.PlugPagService
import br.com.sonhodeinfancia.totem.printing.FichaPrinter
import br.com.sonhodeinfancia.totem.ui.TotemApp
import br.com.sonhodeinfancia.totem.ui.TotemViewModel
import br.com.uol.pagseguro.plugpagservice.wrapper.PlugPag
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val plugPag: PlugPag? by inject()

    @Suppress("UNCHECKED_CAST")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A tela do totem não apaga enquanto o app está aberto.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val repository = OrderRepository(applicationContext)
        val fichaPrinter = FichaPrinter(applicationContext)
        val plugPagService = PlugPagService(plugPag)

        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return TotemViewModel(plugPagService, repository, fichaPrinter) as T
            }
        }
        val viewModel = ViewModelProvider(this, factory)[TotemViewModel::class.java]

        setContent {
            TotemApp(viewModel = viewModel)
        }
    }
}
