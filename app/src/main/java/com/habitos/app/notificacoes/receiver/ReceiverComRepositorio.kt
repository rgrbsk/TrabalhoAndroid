package com.habitos.app.notificacoes.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.habitos.app.HabitosApp
import com.habitos.app.data.repository.HabitoRepositorio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Base dos receivers que precisam ler o banco: `goAsync()` segura o broadcast
 * enquanto a corrotina roda, e `finish()` é garantido mesmo se der erro — sem
 * isso o sistema mata o processo no meio e o lembrete some.
 */
abstract class ReceiverComRepositorio : BroadcastReceiver() {

    protected abstract suspend fun tratar(context: Context, intent: Intent)

    protected fun repositorio(context: Context): HabitoRepositorio =
        (context.applicationContext as HabitosApp).repositorio

    final override fun onReceive(context: Context, intent: Intent) {
        val resultado = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                tratar(context.applicationContext, intent)
            } catch (e: Exception) {
                Log.e(javaClass.simpleName, "Falha ao tratar o broadcast", e)
            } finally {
                resultado.finish()
            }
        }
    }
}
