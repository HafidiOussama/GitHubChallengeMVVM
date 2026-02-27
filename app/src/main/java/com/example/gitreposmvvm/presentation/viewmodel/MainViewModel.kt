package com.example.gitreposmvvm.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gitreposmvvm.domain.model.Repository
import com.example.gitreposmvvm.domain.repository.GithubRepository
import com.example.gitreposmvvm.presentation.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val githubRepository: GithubRepository
) : ViewModel() {

    private val _state = MutableStateFlow<UiState<List<Repository>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Repository>>> = _state

    private var currentPage = 1
    private var isLoading = false

    // Charger une page spécifique
    private fun loadPage(page: Int) {
        if (isLoading) return
        isLoading = true
        _state.value = UiState.Loading

        viewModelScope.launch {
            try {
                // Obtenir uniquement cette page
                val repos = githubRepository.getRepositories(page)

                // Remplacer complètement la liste pour cette page
                _state.value = UiState.Success(repos)

            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Erreur lors du chargement")
            } finally {
                isLoading = false
            }
        }
    }

    // Page suivante
    fun nextPage() {
        currentPage++
        loadPage(currentPage)
    }

    // Page précédente
    fun previousPage() {
        if (currentPage > 1) {
            currentPage--
            loadPage(currentPage)
        }
    }

    // Page initiale
    fun loadFirstPage() {
        currentPage = 1
        loadPage(currentPage)
    }

    fun getCurrentPage(): Int = currentPage
}