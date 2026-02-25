package com.example.gitreposmvvm.presentation.viewmodel



import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gitreposmvvm.domain.model.Repository
import com.example.gitreposmvvm.domain.usecase.GetRepositoriesUseCase
import com.example.gitreposmvvm.presentation.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.gitreposmvvm.domain.repository.GithubRepository

@HiltViewModel
class MainViewModel @Inject constructor(
    private val githubRepository: GithubRepository
) : ViewModel() {

    private val _state =
        MutableStateFlow<UiState<List<Repository>>>(UiState.Loading)
    val state: StateFlow<UiState<List<Repository>>> = _state

    private var currentPage = 1
    private var isLoading = false

    fun loadRepositories() {

        if (isLoading) return
        isLoading = true

        viewModelScope.launch {
            try {
                val repos = githubRepository.getRepositories(currentPage)
                _state.value = UiState.Success(repos)
                currentPage++
                isLoading = false
            } catch (e: Exception) {
                _state.value = UiState.Error(e.message ?: "Erreur")
                isLoading = false
            }
        }
    }
}