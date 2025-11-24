package com.example.slidingpuzzle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.slidingpuzzle.ui.theme.SlidingPuzzleTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SlidingPuzzleTheme {
                val vm: NumbersViewModel = viewModel()
                SlidingNumbersScreen(viewModel = vm)
            }
        }
    }
}
