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
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Testa a RN08: excluir uma categoria NÃO pode apagar os itens dela. */
@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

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
    fun excluir_categoria_com_itens_deixa_categoryId_nulo_nao_apaga_o_item() = runBlocking<Unit> {
        val listId = db.listDao().insert(ItemListEntity(ownerUid = "uid1", name = "Mercado", typeId = "mercado", createdAt = 0, updatedAt = 0))
        val category = CategoryEntity(listId = listId, name = "Limpeza", nameNormalized = "limpeza", colorIndex = 0, createdAt = 0)
        val categoryId = db.categoryDao().insert(category)
        db.itemDao().insert(ItemEntity(listId = listId, categoryId = categoryId, name = "Detergente", createdAt = 0))

        db.categoryDao().delete(category.copy(id = categoryId))

        val items = db.itemDao().observeForList(listId).first()
        assertNull(items.single().categoryId)
    }
}
