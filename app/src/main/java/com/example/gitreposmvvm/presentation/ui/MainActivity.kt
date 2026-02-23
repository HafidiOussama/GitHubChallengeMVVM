/*package com.example.gitreposmvvm.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.gitreposmvvm.ui.theme.GitReposMVVMTheme


import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.gitreposmvvm.databinding.ActivityMainBinding
import com.example.gitreposmvvm.presentation.state.UiState
import com.example.gitreposmvvm.presentation.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.fetchRepositories("google")

        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is UiState.Loading -> {
                        binding.textView.text = "Loading..."
                    }
                    is UiState.Success -> {
                        val repos = state.data as List<*>
                        binding.textView.text =
                            repos.joinToString("\n\n") { it.toString() }
                    }
                    is UiState.Error -> {
                        binding.textView.text = state.message
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    GitReposMVVMTheme {
        Greeting("Android")
    }
}

 */
package com.example.gitreposmvvm.presentation.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.gitreposmvvm.R
import com.example.gitreposmvvm.databinding.ActivityMainBinding
import com.example.gitreposmvvm.domain.model.Repository
import com.example.gitreposmvvm.presentation.adapter.RepositoryAdapter
import com.example.gitreposmvvm.presentation.state.UiState
import com.example.gitreposmvvm.presentation.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
/*
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Appel API
        viewModel.fetchRepositories(1)

        // Observer le StateFlow
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {

                    is UiState.Loading -> {
                        binding.textView.text = "Loading..."
                    }

                    is UiState.Success -> {
                        val repos: List<Repository> = state.data

                        binding.textView.text =
                            repos.joinToString("\n\n") { repo ->
                                repo.name
                            }
                    }

                    is UiState.Error -> {
                        binding.textView.text = state.message
                    }
                }
            }
        }
    }
}

 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar

    private val adapter = RepositoryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)

        val layoutManager = LinearLayoutManager(this)
        recyclerView.layoutManager = layoutManager
        recyclerView.adapter = adapter

        observeData()

        viewModel.loadRepositories()

        recyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {

            override fun onScrolled(
                recyclerView: RecyclerView,
                dx: Int,
                dy: Int
            ) {
                super.onScrolled(recyclerView, dx, dy)

                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition =
                    layoutManager.findFirstVisibleItemPosition()

                if ((visibleItemCount + firstVisibleItemPosition)
                    >= totalItemCount
                ) {
                    viewModel.loadRepositories()
                }
            }
        })
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {

                    is UiState.Loading -> {
                        progressBar.visibility = View.VISIBLE
                    }

                    is UiState.Success -> {
                        progressBar.visibility = View.GONE
                        adapter.addRepositories(state.data)
                    }

                    is UiState.Error -> {
                        progressBar.visibility = View.GONE
                    }
                }
            }
        }
    }
}