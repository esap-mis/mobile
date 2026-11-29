package javavlsu.kb.esap.esapmobile

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import javavlsu.kb.esap.esapmobile.core.di.appModules
import kotlinx.browser.document
import org.koin.core.context.startKoin

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    startKoin {
        modules(appModules)
    }

    ComposeViewport(document.body!!) {
        App()
    }
}
