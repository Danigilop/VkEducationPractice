package com.obpiub.vkeducationpractice.domain

import javax.inject.Inject

class GetAppDetailsUseCase @Inject constructor(
    private val repository: AppsRepository,
) {
    suspend operator fun invoke(id: String): App {
        require(id.isNotBlank()) { "App ID must not be blank" }
        return repository.getApp(id)
    }
}
