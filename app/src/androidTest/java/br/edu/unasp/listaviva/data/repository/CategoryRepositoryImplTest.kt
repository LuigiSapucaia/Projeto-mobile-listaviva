package br.edu.unasp.listaviva.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.edu.unasp.listaviva.core.AppError
import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.data.local.database.AppDatabase
import br.edu.unasp.listaviva.data.local.entity.ItemListEntity
import br.edu.unasp.listaviva.data.local.entity.UserEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Prova que a RN06 chega ao Repository como AppResult.Failure, não como uma exceção crua. */
@RunWith(AndroidJUnit4::class)
class CategoryRepositoryImplTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: CategoryRepositoryImpl
    private var listId: Long = 0

    @Before
    fun setUp() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        repository = CategoryRepositoryImpl(db.categoryDao())

        db.userDao().upsert(UserEntity("uid1", "Teste", "t@t.com", null, createdAt = 0))
        listId = db.listDao().insert(ItemListEntity(ownerUid = "uid1", name = "Mercado", typeId = "mercado", createdAt = 0, updatedAt = 0))
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun criar_categoria_duplicada_devolve_Failure_Validation_nao_lanca_excecao() = runBlocking<Unit> {
        repository.create(listId, "Limpeza", colorIndex = 0, sortOrder = 0)
        val second = repository.create(listId, "limpeza", colorIndex = 1, sortOrder = 1)

        assertTrue(second is AppResult.Failure)
        assertEquals(AppError.Validation("name", "duplicate"), (second as AppResult.Failure).error)
    }

    @Test
    fun criar_categoria_com_nome_novo_funciona_normalmente() = runBlocking<Unit> {
        val result = repository.create(listId, "Higiene", colorIndex = 2, sortOrder = 0)
        assertTrue(result is AppResult.Success)
    }
}
