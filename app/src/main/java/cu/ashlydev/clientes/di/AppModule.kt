package cu.ashlydev.clientes.di

import android.content.Context
import androidx.room.Room
import cu.ashlydev.clientes.data.local.ClientesDatabase
import cu.ashlydev.clientes.data.local.dao.CitaDao
import cu.ashlydev.clientes.data.local.dao.ClienteDao
import cu.ashlydev.clientes.data.local.dao.DeudaDao
import cu.ashlydev.clientes.data.local.dao.GastoDao
import cu.ashlydev.clientes.data.local.dao.MaterialDao
import cu.ashlydev.clientes.data.local.dao.PagoDao
import cu.ashlydev.clientes.data.local.dao.ServicioDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ClientesDatabase =
        Room.databaseBuilder(context, ClientesDatabase::class.java, "clientes.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideClienteDao(db: ClientesDatabase): ClienteDao = db.clienteDao()
    @Provides fun provideServicioDao(db: ClientesDatabase): ServicioDao = db.servicioDao()
    @Provides fun provideCitaDao(db: ClientesDatabase): CitaDao = db.citaDao()
    @Provides fun providePagoDao(db: ClientesDatabase): PagoDao = db.pagoDao()
    @Provides fun provideGastoDao(db: ClientesDatabase): GastoDao = db.gastoDao()
    @Provides fun provideMaterialDao(db: ClientesDatabase): MaterialDao = db.materialDao()
    @Provides fun provideDeudaDao(db: ClientesDatabase): DeudaDao = db.deudaDao()
}