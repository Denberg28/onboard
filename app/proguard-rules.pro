# Build — R8 / ProGuard keep rules
# Preserves Kotlinx Serialization generated serializers for local knowledge base and progress JSON models.

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.denberg28.onboard.model.**$$serializer { *; }
-keepclassmembers class com.denberg28.onboard.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.denberg28.onboard.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
