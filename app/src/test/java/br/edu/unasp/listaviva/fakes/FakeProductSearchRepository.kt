package br.edu.unasp.listaviva.fakes

import br.edu.unasp.listaviva.core.AppResult
import br.edu.unasp.listaviva.domain.model.ProductSuggestion
import br.edu.unasp.listaviva.domain.repository.ProductSearchRepository

class FakeProductSearchRepository : ProductSearchRepository {
    var callCount = 0
    var nextResult: AppResult<List<ProductSuggestion>> = AppResult.Success(emptyList())

    override suspend fun search(query: String): AppResult<List<ProductSuggestion>> {
        callCount++
        return nextResult
    }
}
