package br.edu.unasp.listaviva

import android.app.Application
import br.edu.unasp.listaviva.di.allModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Ponto de entrada do processo. Inicia o Koin com todos os módulos
 * (Fase 2/10/11/12) ANTES de qualquer Activity ser criada — é por isso
 * que isto precisa ser uma Application, não algo feito na MainActivity.
 */
class ListaVivaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@ListaVivaApp)
            modules(allModules)
        }
    }
}
