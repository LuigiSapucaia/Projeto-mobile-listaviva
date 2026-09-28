package br.edu.unasp.listaviva.data.local.dao

import android.content.Context
import androidx.room.Room
import android.database.sqlite.SQLiteConstraintException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.unasp.listaviva.data.local.database.AppDatabase
import br.edu.unasp.listaviva.data.local.entity.CategoryEntity
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Testa a RN06 (nome de categoria único por lista) diretamente no banco. */
@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {

    private lateinit var db: AppDatabase
    private var listAId: Long = 0
    private var listBId: Long = 0

    @Before
    fun setUp() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()

        db.userDao().upsert(UserEntity("uid1", "Teste", "t@t.com", null, createdAt = 0))
        listAId = db.listDao().insert(ItemListEntity(ownerUid = "uid1", name = "Mercado", typeId = "mercado", createdAt = 0, updatedAt = 0))
        listBId = db.listDao().insert(ItemListEntity(ownerUid = "uid1", name = "Farmácia", typeId = "farmacia", createdAt = 0, updatedAt = 0))
    }

    @After
    fun tearDown() { db.close() }

    @Test
    fun categoria_duplicada_na_mesma_lista_falha_por_causa_do_indice_unico() = runBlocking<Unit> {
        db.categoryDao().insert(CategoryEntity(listId = listAId, name = "Limpeza", nameNormalized = "limpeza", colorIndex = 0, createdAt = 0))
        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking {
                db.categoryDao().insert(CategoryEntity(listId = listAId, name = "limpeza", nameNormalized = "limpeza", colorIndex = 1, createdAt = 0))
            }
        }
    }

    @Test
    fun mesmo_nome_em_listas_diferentes_e_permitido() = runBlocking<Unit> {
        db.categoryDao().insert(CategoryEntity(listId = listAId, name = "Higiene", nameNormalized = "higiene", colorIndex = 0, createdAt = 0))
        db.categoryDao().insert(CategoryEntity(listId = listBId, name = "Higiene", nameNormalized = "higiene", colorIndex = 0, createdAt = 0))
    }
}
