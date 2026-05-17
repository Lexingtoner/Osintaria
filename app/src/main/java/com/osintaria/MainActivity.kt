package com.osintaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.osintaria.ml.LlmInferenceHelper
import com.osintaria.ui.theme.OsintariaTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var llmHelper: LlmInferenceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable modern edge-to-edge display
        enableEdgeToEdge()
        
        setContent {
            OsintariaTheme {
                OsintariaApp()
            }
        }

        // Initialize LLM in the background
        initializeLlm()
    }

    private fun initializeLlm() {
        lifecycleScope.launch {
            // Path to Gemma model (usually downloaded to internal storage)
            val modelFile = File(filesDir, "models/gemma-2b-it-gpu.bin")
            if (modelFile.exists()) {
                llmHelper.initialize(modelFile.absolutePath)
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        llmHelper.release()
    }
}
