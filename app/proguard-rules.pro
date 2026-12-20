# Add project specific ProGuard rules here.
# Preserve source file and line numbers for readable crash diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations used by Firestore, Serialization, and Keep
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firestore POJOs and @Keep models (used via toObjects/set reflection)
-keep @androidx.annotation.Keep class * { *; }
-keep class com.example.model.** { *; }

# Credential Manager & Google Identity Services
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Kotlinx Serialization
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
