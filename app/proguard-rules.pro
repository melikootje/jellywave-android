# Jellyfin SDK
-keep class org.jellyfin.sdk.** { *; }
-keep class org.jellyfin.apiclient.** { *; }

# Kotlinx Serialization
-keepattrs *Annotation*
-keep class kotlinx.serialization.** { *; }
-keep class org.jetbrains.kotlinx.serialization.** { *; }
-keep @kotlinx.serialization.Serializable class **
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable *;
}

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class **
-keepclassmembers @androidx.room.Entity class ** {
    public <init>(...);
}

# Hilt
-keepclasseswithmembernames class * {
    @javax.inject.* <fields>;
    @javax.inject.* <methods>;
}
-keepclasseswithmembers class * {
    @dagger.hilt.* <init>(...);
}

# Media3/ExoPlayer
-keep class androidx.media3.** { *; }

# OkHttp
-keep class okhttp3.** { *; }
-keep class javax.net.ssl.** { *; }
-keep class com.squareup.okhttp3.** { *; }

# Retrofit
-keep class retrofit2.** { *; }
-keep interface retrofit2.** { *; }

# Coil
-keep class coil.** { *; }
-keep class coil3.** { *; }

# Timber
-assumenosideeffects class timber.log.Timber {
    public static *** d(...);
    public static *** v(...);
}
