package com.example.gitreposmvvm.data.repository

import com.example.gitreposmvvm.data.remote.ApiService
import com.example.gitreposmvvm.domain.model.Repository
import com.example.gitreposmvvm.domain.repository.GithubRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class GithubRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : GithubRepository {

    override suspend fun getRepositories(page: Int): List<Repository> {
        // Calculer la date il y a 30 jours
        val thirtyDaysAgo = LocalDate.now().minusDays(30)
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        val dateQuery = thirtyDaysAgo.format(formatter) // ex: "2026-01-24"

        // Appel API avec filtres
        val response = apiService.getRepositories(
            query = "created:>$dateQuery",
            sort = "stars",
            order = "desc",
            page = page,
            perPage = 30
        )

        // Convertir API model → Domain model
        return response.items.map { it.toDomain() }
    }
}