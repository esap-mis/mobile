package javavlsu.kb.esap.esapmobile.core.util

enum class Platform {
    Android, Desktop, Web
}

expect fun getPlatform(): Platform