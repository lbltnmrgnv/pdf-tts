package com.misha.pdftts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.misha.pdftts.ui.AppRoot
import com.misha.pdftts.ui.AppViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    setContent {
      val vm: AppViewModel = viewModel()
      MaterialTheme {
        Surface {
          AppRoot(vm)
        }
      }
    }
  }
}
