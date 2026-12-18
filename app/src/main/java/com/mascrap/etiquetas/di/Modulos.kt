package com.mascrap.etiquetas.di

import android.content.Context
import androidx.room.Room
import com.mascrap.etiquetas.data.DataStoreConfiguracionRepository
import com.mascrap.etiquetas.data.RoomEtiquetaRepository
import com.mascrap.etiquetas.data.local.AppDatabase
import com.mascrap.etiquetas.data.local.EtiquetaDao
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.ImpresorasEmparejadas
import com.mascrap.etiquetas.domain.Reloj
import com.mascrap.etiquetas.impresion.BrotherQlImpresora
import com.mascrap.etiquetas.impresion.ImpresorasEmparejadasBluetooth
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloEnlaces {
    @Binds abstract fun etiquetas(impl: RoomEtiquetaRepository): EtiquetaRepository
    @Binds abstract fun configuracion(impl: DataStoreConfiguracionRepository): ConfiguracionRepository
    @Binds abstract fun impresora(impl: BrotherQlImpresora): ImpresoraEtiquetas
    @Binds abstract fun emparejadas(impl: ImpresorasEmparejadasBluetooth): ImpresorasEmparejadas
}

@Module
@InstallIn(SingletonComponent::class)
object ModuloDatos {
    @Provides
    @Singleton
    fun baseDeDatos(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "etiquetas.db").build()

    @Provides
    fun etiquetaDao(db: AppDatabase): EtiquetaDao = db.etiquetaDao()

    @Provides
    fun reloj(): Reloj = Reloj { System.currentTimeMillis() }
}
