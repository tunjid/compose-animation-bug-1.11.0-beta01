// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

val composeVersion by extra("1.11.0-alpha06")
val navigation3Version by extra("1.1.0-rc01")

allprojects {
    configurations.all {
        resolutionStrategy.eachDependency {
            val composeAnimationBug = """
                Shared element seekable transition bug compounded in Nav 3 predictive back
            """.trimIndent()
            when (requested.group) {
                "androidx.navigation3" -> {
                    useVersion(navigation3Version)
                    because(composeAnimationBug)
                }

                "androidx.compose.animation" -> {
                    useVersion(composeVersion)
                    because(composeAnimationBug)
                }

                "androidx.compose.foundation" -> {
                    useVersion(composeVersion)
                    because(composeAnimationBug)
                }

                "androidx.compose.ui" -> {
                    useVersion(composeVersion)
                    because(composeAnimationBug)
                }
            }
        }
    }
}
