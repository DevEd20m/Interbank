# ============================================================
# ProGuard/R8 Rules for Interbank Banking App
# Only includes rules for libraries actually in the dependency graph
# ============================================================

# ---- Hilt / Dagger ----
# Keep Hilt-generated components and entry points
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
-keep @dagger.hilt.android.HiltAndroidApp class * { *; }
-keep @dagger.hilt.InstallIn class * { *; }
-keep @dagger.Module class * { *; }

# Keep @Inject annotated constructors
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
}

# Keep @HiltViewModel annotated ViewModels
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }

# ---- Kotlinx Serialization ----
# Keep @Serializable classes (used for navigation route arguments)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers @kotlinx.serialization.Serializable class ** {
    *** Companion;
    *** INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}

-keepclasseswithmembers class **$$serializer {
    *** INSTANCE;
}

# ---- Compose / R8 Full Mode ----
# Compose compiler generates classes that R8 should keep
-dontwarn androidx.compose.**

# Keep Compose runtime stability annotations
-keep class androidx.compose.runtime.** { *; }

# ---- General Kotlin ----
-dontwarn kotlin.**
-dontwarn kotlinx.**

# Keep line number information for debugging stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile