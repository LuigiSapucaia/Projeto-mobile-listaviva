package br.edu.unasp.listaviva.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.unasp.listaviva.data.local.database.AppDatabase
import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import br.edu.unasp.listaviva.data.local.entity.ItemEntity
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Testa a RN09: excluir uma lista precisa apagar suas categorias e itens (cascata). */
@RunWith(AndroidJUnit4::class)
class ListDaoTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        db.userDao().upsert(UserEntity("uid1", "Teste", "t@t.com", null, createdAt = 0))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun excluir_lista_remove_suas_categorias_e_itens() = runBlocking<Unit> {
        val listId = db.listDao().insert(ItemListEntity(ownerUid = "uid1", name = "Mercado", typeId = "mercado", createdAt = 0, updatedAt = 0))

        val categoryId = db.categoryDao().insert(CategoryEntity(listId = listId, name = "Limpeza", nameNormalized = "limpeza", colorIndex = 0, createdAt = 0))
        db.itemDao().insert(ItemEntity(listId = listId, categoryId = categoryId, name = "Detergente", createdAt = 0))

        val listEntity = db.listDao().observeById(listId).first()!!
        db.listDao().delete(listEntity)

        assertTrue(db.categoryDao().observeForList(listId).first().isEmpty())
        assertTrue(db.itemDao().observeForList(listId).first().isEmpty())
    }
}
