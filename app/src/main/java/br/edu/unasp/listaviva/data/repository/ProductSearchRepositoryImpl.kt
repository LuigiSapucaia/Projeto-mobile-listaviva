package br.edu.unasp.listaviva.data.repository

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.core.map
import br.edu.unasp.listaviva.data.mapper.toProductSuggestions
import br.edu.unasp.listaviva.data.remote.datasource.ProductRemoteDataSource
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.repository.ProductSearchRepository

class ProductSearchRepositoryImpl(
    private val remoteDataSource: ProductRemoteDataSource
) : ProductSearchRepository {

    override suspend fun search(query: String): AppResult<List<ProductSuggestion>> =
        remoteDataSource.search(query).map { it.toProductSuggestions() }
}
