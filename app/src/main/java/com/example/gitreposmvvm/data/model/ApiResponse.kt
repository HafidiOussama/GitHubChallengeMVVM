package com.example.gitreposmvvm.data.model

data class ApiResponse(
    val items: List<RepositoryDto>
)

data class RepoItem(
    val id: Long,
    val name: String,
    val full_name: String,
    val description: String?,
    val owner: Owner,
    val stargazers_count: Int
)

data class Owner(
    val login: String,
    val avatar_url: String
)