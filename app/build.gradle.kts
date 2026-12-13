plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.chiroot.android"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.chiroot.android"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        vectorDrawables { useSupportLibrary = true }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    // Robolectric fetches its ~100 MB android-all jar at test time with plain
    // HttpURLConnection, which has no retry and no cache. Resolve it through Gradle instead
    // (which retries and caches) and hand Robolectric an offline repository directory.
    val robolectricRuntime by configurations.creating

    dependencies {
        robolectricRuntime("org.robolectric:android-all-instrumented:14-robolectric-10818077-i6")
    }

    tasks.register<Sync>("prepareRobolectricRuntime") {
        group = "verification"
        description = "Copies the Robolectric android-all jar into an offline repo directory."
        from(robolectricRuntime)   // Sync keeps original file names by default
        into(layout.buildDirectory.dir("robolectric-offline"))
        doLast {
            val dir = layout.buildDirectory.dir("robolectric-offline").get().asFile
            dir.listFiles()?.forEach { println("robolectric-offline: ${it.name} (${it.length()} bytes)") }
        }
    }

    // Dedicated task for the visual harness so it never gets skipped as "up to date" and
    // never runs as part of the fast unit-test suite.
    tasks.register<Test>("renderSlides") {
        group = "verification"
        description = "Renders the nine recap slides to PNG with Robolectric (visual harness)."
        val debugUnitTest = tasks.named<Test>("testDebugUnitTest")
        dependsOn("assembleDebugUnitTest", "prepareRobolectricRuntime")
        // Robolectric looks for android-all jars in this directory before hitting the network.
        systemProperty(
            "robolectric.offline",
            "true"
        )
        systemProperty(
            "robolectric.dependency.dir",
            layout.buildDirectory.dir("robolectric-offline").get().asFile.absolutePath
        )
        testClassesDirs = files(debugUnitTest.get().testClassesDirs)
        classpath = debugUnitTest.get().classpath
        include("**/SlideRenderTest.class")
        systemProperty("chiroot.renderSlides", "true")
        systemProperty("robolectric.graphicsMode", "NATIVE")
        maxHeapSize = "2g"
        outputs.upToDateWhen { false }
        testLogging {
            showStandardStreams = true
            events("passed", "skipped", "failed")
        }
    }

    testOptions {
        unitTests {
            // Asset/font tests read res/ and src/ from the module directory.
            all { it.workingDir = project.projectDir }
            // Robolectric screenshot tests need merged resources and the manifest.
            isIncludeAndroidResources = true
            all {
                it.systemProperty("robolectric.graphicsMode", "NATIVE")
                it.maxHeapSize = "2g"
                // CI passes -Pchiroot.renderSlides=true; the harness reads it back.
                it.systemProperty(
                    "chiroot.renderSlides",
                    (project.findProperty("chiroot.renderSlides") ?: "false").toString()
                )
                it.testLogging {
                    showStandardStreams = true
                    events("passed", "skipped", "failed")
                }
            }
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.animation)
    implementation(libs.kotlinx.coroutines.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    // Registers ComponentActivity used by the Compose test rule on the debug manifest.
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
}
