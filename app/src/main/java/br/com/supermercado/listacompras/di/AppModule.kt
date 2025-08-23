package br.com.supermercado.listacompras.di

import android.content.Context
import androidx.room.Room
import br.com.supermercado.listacompras.data.source.local.AppDatabase
import br.com.supermercado.listacompras.data.source.local.ShoppingListDao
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "shopping_app_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideShoppingListDao(db: AppDatabase): ShoppingListDao {
        return db.shoppingListDao()
    }
}