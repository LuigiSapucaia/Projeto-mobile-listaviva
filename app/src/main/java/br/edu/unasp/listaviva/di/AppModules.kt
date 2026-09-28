package br.edu.unasp.listaviva.di

import androidx.room.Room
import br.edu.unasp.listaviva.core.NetworkMonitor
import br.edu.unasp.listaviva.core.NetworkMonitorContract
import br.edu.unasp.listaviva.data.auth.FirebaseAuthDataSource
import br.edu.unasp.listaviva.data.local.database.AppDatabase
import br.edu.unasp.listaviva.data.remote.HttpClientFactory
import br.edu.unasp.listaviva.data.remote.api.ProductApi
import br.edu.unasp.listaviva.data.remote.datasource.ProductRemoteDataSource
import br.edu.unasp.listaviva.data.repository.AuthRepositoryImpl
import br.edu.unasp.listaviva.data.repository.CategoryRepositoryImpl
import br.edu.unasp.listaviva.data.repository.ItemRepositoryImpl
import br.edu.unasp.listaviva.data.repository.ListRepositoryImpl
import br.edu.unasp.listaviva.data.repository.ProductSearchRepositoryImpl
import br.edu.unasp.listaviva.data.repository.ProfileRepositoryImpl
import br.edu.unasp.listaviva.domain.repository.AuthRepository
import br.edu.unasp.listaviva.domain.repository.CategoryRepository
import br.edu.unasp.listaviva.domain.repository.ItemRepository
import br.edu.unasp.listaviva.domain.repository.ListRepository
import br.edu.unasp.listaviva.domain.repository.ProductSearchRepository
import br.edu.unasp.listaviva.domain.repository.ProfileRepository
import br.edu.unasp.listaviva.domain.usecase.auth.ObserveCurrentUidUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.RegisterWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithEmailUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignInWithGoogleUseCase
import br.edu.unasp.listaviva.domain.usecase.auth.SignOutUseCase
import br.edu.unasp.listaviva.domain.usecase.category.CountItemsInCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.CreateCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.category.DeleteCategoryUseCase
import br.edu.unasp.listaviva.domain.usecase.item.AddItemUseCase
import br.edu.unasp.listaviva.domain.usecase.item.ObserveGroupedItemsUseCase
import br.edu.unasp.listaviva.domain.usecase.item.SearchProductsUseCase
import br.edu.unasp.listaviva.domain.usecase.list.CreateListUseCase
import br.edu.unasp.listaviva.domain.usecase.profile.SaveInterestTypesUseCase
import br.edu.unasp.listaviva.domain.usecase.profile.UpdateProfileUseCase
import br.edu.unasp.listaviva.presentation.auth.AuthViewModel
import br.edu.unasp.listaviva.presentation.categories.CategoriesViewModel
import br.edu.unasp.listaviva.presentation.items.ItemsViewModel
import br.edu.unasp.listaviva.presentation.lists.ListFormViewModel
import br.edu.unasp.listaviva.presentation.lists.ListsViewModel
import br.edu.unasp.listaviva.presentation.onboarding.OnboardingViewModel
import br.edu.unasp.listaviva.presentation.profile.ProfileViewModel
import br.edu.unasp.listaviva.presentation.splash.SplashViewModel
import com.google.firebase.auth.FirebaseAuth
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

// ------------------------------------------------------------------
// CONFIGURAÇÃO DE ROOT — módulos do Koin (Fase 2/10/11/12)
// Cada módulo agrupa uma camada; todos são registrados juntos em
// ListaVivaApp.onCreate(). Se um novo Repository/UseCase/ViewModel for
// criado, ele entra no módulo correspondente abaixo.
// ------------------------------------------------------------------

val coreModule = module {
    single<NetworkMonitorContract> { NetworkMonitor(get()) }
}

val databaseModule = module {
    single {
        Room.databaseBuilder(get(), AppDatabase::class.java, AppDatabase.DATABASE_NAME).build()
    }
    single { get<AppDatabase>().userDao() }
    single { get<AppDatabase>().preferredTypeDao() }
    single { get<AppDatabase>().listDao() }
    single { get<AppDatabase>().categoryDao() }
    single { get<AppDatabase>().itemDao() }
}

val networkModule = module {
    single { HttpClientFactory.create() }
    single { ProductApi(get()) }
    single { ProductRemoteDataSource(get()) }
    single { ProductSearchRepositoryImpl(get()) } bind ProductSearchRepository::class
}

val authModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseAuthDataSource(get()) }
    single { AuthRepositoryImpl(get()) } bind AuthRepository::class
}

val repositoryModule = module {
    single { ProfileRepositoryImpl(get(), get()) } bind ProfileRepository::class
    single { ListRepositoryImpl(get()) } bind ListRepository::class
    single { CategoryRepositoryImpl(get()) } bind CategoryRepository::class
    single { ItemRepositoryImpl(get()) } bind ItemRepository::class
}

val useCaseModule = module {
    factory { RegisterWithEmailUseCase(get(), get()) }
    factory { SignInWithEmailUseCase(get()) }
    factory { SignInWithGoogleUseCase(get(), get()) }
    factory { SignOutUseCase(get()) }
    factory { ObserveCurrentUidUseCase(get()) }
    factory { SaveInterestTypesUseCase(get()) }
    factory { UpdateProfileUseCase(get()) }
    factory { CreateListUseCase(get(), get()) }
    factory { CreateCategoryUseCase(get()) }
    factory { CountItemsInCategoryUseCase(get()) }
    factory { DeleteCategoryUseCase(get()) }
    factory { AddItemUseCase(get()) }
    factory { ObserveGroupedItemsUseCase(get(), get()) }
    factory { SearchProductsUseCase(get()) }
}

val viewModelModule = module {
    viewModel { SplashViewModel(get(), get()) }
    viewModel { AuthViewModel(get(), get(), get()) }
    viewModel { OnboardingViewModel(get(), get(), get()) }
    viewModel { ListsViewModel(get(), get()) }
    viewModel { ListFormViewModel(get(), get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get(), get()) }
    // listId (e typeId) chegam pela navegação (Fase 13) via parametersOf.
    viewModel { (listId: Long) -> CategoriesViewModel(listId, get(), get(), get(), get(), get()) }
    viewModel { (listId: Long, typeId: String) ->
        ItemsViewModel(listId, typeId, get(), get(), get(), get(), get(), get(), get())
    }
}

val allModules = listOf(
    coreModule, databaseModule, networkModule, authModule,
    repositoryModule, useCaseModule, viewModelModule
)
