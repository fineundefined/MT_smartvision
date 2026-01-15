plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // ⬇️ Добавляем поддержку Hilt на уровне проекта:
    id("com.google.dagger.hilt.android") version "2.52" apply false
}
