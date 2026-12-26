package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.LedgerDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.LedgerRepository
import com.example.ui.GoonerLedgerApp
import com.example.ui.LedgerViewModel
import com.example.ui.LedgerViewModelFactory

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = LedgerDatabase.getInstance(applicationContext)
        val prefs = PreferencesManager(applicationContext)
        val repository = LedgerRepository(db.ledgerDao(), prefs)
        val factory = LedgerViewModelFactory(application, repository)

        setContent {
            val viewModel: LedgerViewModel = viewModel(factory = factory)
            GoonerLedgerApp(viewModel = viewModel)
        }
    }
}
