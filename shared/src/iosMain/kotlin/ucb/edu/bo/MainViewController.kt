package ucb.edu.bo

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController
import ucb.edu.bo.di.initKoinIos

fun MainViewController(): UIViewController {
    initKoinIos()
    return ComposeUIViewController { App() }
}
