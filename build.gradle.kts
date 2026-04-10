// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Thêm 2 dòng này để đồng bộ với file build.gradle của App
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}

// Giữ nguyên đoạn này để ép phiên bản JavaPoet cho toàn bộ project
configurations.all {
    resolutionStrategy {
        force("com.squareup:javapoet:1.13.0")
    }
}