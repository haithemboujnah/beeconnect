plugins {
    id("com.android.application")
    id("com.google.gms.google-services")

}

android {
    namespace = "pfe.smarthive"
    compileSdk = 34

    defaultConfig {
        applicationId = "pfe.smarthive"
        minSdk = 24
        targetSdk = 33
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    //implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.firebase:firebase-storage:20.3.0") //Firebase SDK
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5") //Android testing
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1") //UI testing
    implementation("com.squareup.okhttp3:okhttp:4.10.0") //HTTP client
    implementation("com.google.code.gson:gson:2.8.9") //biblio json
    implementation ("com.squareup.picasso:picasso:2.71828") //Image loading library
    implementation ("com.android.volley:volley:1.2.0")
    implementation ("com.google.android.gms:play-services-location:18.0.0")
    implementation ("com.squareup.retrofit2:retrofit:2.9.0");
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation ("androidx.recyclerview:recyclerview:1.3.2")
    implementation ("com.sun.mail:android-mail:1.6.2") // JavaMail API
    implementation ("com.sun.mail:android-activation:1.6.2");// email functionality
    implementation ("com.journeyapps:zxing-android-embedded:4.1.0") //code qr
    implementation ("com.google.android.gms:play-services-vision:20.1.3") // Google Play services
    implementation ("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation ("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.12.0") //glide
    implementation ("androidx.appcompat:appcompat:1.4.1")
    implementation ("com.google.android.gms:play-services-maps:18.0.1") //Google Play services
    implementation ("com.google.android.gms:play-services-auth:20.1.0")
    implementation ("androidx.drawerlayout:drawerlayout:1.1.1")
    implementation ("com.google.firebase:firebase-firestore:24.0.0")
    implementation(platform("com.google.firebase:firebase-bom:32.7.4"))
    implementation("com.google.firebase:firebase-analytics")
    implementation ("com.google.firebase:firebase-messaging:23.3.1")
    implementation ("com.google.firebase:firebase-database:20.0.5")
    implementation ("org.osmdroid:osmdroid-android:6.1.10") // map
    implementation ("com.github.PhilJay:MPAndroidChart:v3.1.0") // graph

}