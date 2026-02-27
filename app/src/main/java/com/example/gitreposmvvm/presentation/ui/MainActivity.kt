package com.example.gitreposmvvm.presentation.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.gitreposmvvm.R
import com.example.gitreposmvvm.databinding.ActivityMainBinding
import com.example.gitreposmvvm.presentation.adapter.RepositoryAdapter
import com.example.gitreposmvvm.presentation.state.UiState
import com.example.gitreposmvvm.presentation.viewmodel.MainViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private val adapter = RepositoryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // RecyclerView
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Dark / Light Mode toggle
        updateThemeIcon()
        binding.buttonTheme.setOnClickListener {
            if (isDarkModeOn()) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            }
            updateThemeIcon()
        }

        // Pagination buttons
        binding.buttonNext.setOnClickListener { viewModel.nextPage() }
        binding.buttonPrevious.setOnClickListener { viewModel.previousPage() }

        // Observer data
        observeData()

        // Load first page
        // Charger la première page au lancement
        viewModel.loadFirstPage()
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is UiState.Loading -> binding.progressBar.visibility = View.VISIBLE

                    is UiState.Success -> {
                        binding.progressBar.visibility = View.GONE
                        adapter.setRepositories(state.data)
                        binding.recyclerView.scrollToPosition(0)
                        binding.textPageNumber.text = "Page ${viewModel.getCurrentPage()}"
                    }

                    is UiState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@MainActivity, state.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Vérifie si Dark Mode est actif
    private fun isDarkModeOn(): Boolean {
        val nightModeFlags = resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    // Met à jour l’icône Dark / Light
    private fun updateThemeIcon() {
        if (isDarkModeOn()) {
            binding.buttonTheme.setImageResource(R.drawable.ic_light_mode)
        } else {
            binding.buttonTheme.setImageResource(R.drawable.ic_dark_mode)
        }
    }
}