# Reglas por defecto de ProGuard
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Conservar el paquete de la app
-keep class cu.ashlydev.clientes.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# WorkManager
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Kotlin
-keep class kotlin.Metadata { *; }
-dontwarn kotlin.**