# Reglas ProGuard / R8 para TeqRuta (Release APK minificado)

# Conservar atributos de firmas genéricas (Retrofit + Gson)
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations

# Conservar DTOs y modelos serializados con Gson
-keep class com.example.teqruta.data.remote.** { *; }
-keep class com.example.teqruta.model.** { *; }
-keep class com.example.teqruta.data.local.** { *; }

# Retrofit
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.naming.**
