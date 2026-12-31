plugins {
 id("com.android.application") version "8.8.2"
 id("org.jetbrains.kotlin.android") version "2.0.21"
 id("org.jetbrains.kotlin.kapt") version "2.0.21"
 id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
}
android {
 compileOptions { sourceCompatibility=JavaVersion.VERSION_17; targetCompatibility=JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget="17" }
 namespace="io.lunarcaptures"
 compileSdk=35
 buildToolsVersion="35.0.0"
 ndkVersion="29.0.14206865"
 defaultConfig {
  testInstrumentationRunner="androidx.test.runner.AndroidJUnitRunner"
  minSdk=29
  targetSdk=35
  versionCode=4
  versionName="0.3.1"
  ndk { abiFilters.add("arm64-v8a") }
  externalNativeBuild { ndkBuild { arguments("APP_STL=c++_static") } }
 }
 buildTypes { getByName("debug") { ndk { abiFilters.add("x86_64") } } }
 buildFeatures { compose=true }
 externalNativeBuild { ndkBuild { path=file("src/main/cpp/Android.mk") } }
}
dependencies {
 implementation("androidx.room:room-runtime:2.6.1")
 implementation("androidx.room:room-ktx:2.6.1")
 kapt("androidx.room:room-compiler:2.6.1")
 implementation("androidx.datastore:datastore-preferences:1.1.7")
 implementation("androidx.activity:activity-compose:1.9.3")
 implementation("androidx.compose.material3:material3:1.3.1")
 implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
 testImplementation("junit:junit:4.13.2")
 androidTestImplementation("androidx.test.ext:junit:1.3.0")
 androidTestImplementation("androidx.test:runner:1.7.0")
 androidTestImplementation("androidx.compose.ui:ui-test-junit4:1.7.6")
 debugImplementation("androidx.compose.ui:ui-test-manifest:1.7.6")
}

kapt { arguments { arg("room.schemaLocation", "$projectDir/schemas") } }
