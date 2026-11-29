package com.example.presentation

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.di.AppModule
import com.example.ui.theme.SystemInfoTheme

class MainActivity : ComponentActivity() {

  private val viewModel: MainViewModel by viewModels {
    AppModule.provideMainViewModelFactory(applicationContext)
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SystemInfoTheme {
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
          viewModel.events.collect { event ->
            when (event) {
              MainUiEvent.ShowRefreshedToast -> {
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.toast_refreshed),
                    Toast.LENGTH_SHORT,
                  )
                  .show()
              }
            }
          }
        }

        SystemInfoScreen(
          uiState = uiState,
          onCategorySelected = viewModel::onCategorySelected,
          onRefreshClick = viewModel::onRefreshClicked,
          onCloseClick = { finishAffinity() },
        )
      }
    }
  }
}
