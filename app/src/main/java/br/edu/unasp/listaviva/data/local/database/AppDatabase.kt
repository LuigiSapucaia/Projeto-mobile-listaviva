package br.edu.unasp.listaviva.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import br.edu.unasp.listaviva.data.local.converter.Converters
import br.edu.unasp.listaviva.data.local.dao.CategoryDao
import br.edu.unasp.listaviva.data.local.dao.ItemDao
import br.edu.unasp.listaviva.data.local.dao.ListDao
import br.edu.unasp.listaviva.data.local.dao.PreferredTypeDao
import br.edu.unasp.listaviva.data.local.dao.UserDao
import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import br.edu.unasp.listaviva.data.local.entity.ItemEntity
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.local.entity.PreferredTypeEntity
import br.edu.unasp.listaviva.data.local.entity.UserEntity

/**
 * Banco Room do ListaViva — a fonte da verdade de todos os dados do app
 * (RNF02). O Firebase Auth cuida só da AUTENTICAÇÃO; tudo o que o usuário
 * vê e edita (listas, categorias, itens, perfil) mora aqui.
 */
@Database(
    entities = [
        UserEntity::class,
        PreferredTypeEntity::class,
        ItemListEntity::class,
        CategoryEntity::class,
        ItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun preferredTypeDao(): PreferredTypeDao
    abstract fun listDao(): ListDao
    abstract fun categoryDao(): CategoryDao
    abstract fun itemDao(): ItemDao

    companion object {
        const val DATABASE_NAME = "listaviva.db"
    }
}
