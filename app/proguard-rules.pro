# Kavach — Family Scam Shield ProGuard / R8 Rules
# Preserves Firestore @Keep models, Firebase AI Logic, ML Kit OCR, and Credential Manager classes.

# Keep line numbers for crash diagnostics while hiding original file names
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep Kavach Firestore DTO models annotated with @Keep
-keep @androidx.annotation.Keep class com.example.domain.model.** { *; }
-keepclassmembers @androidx.annotation.Keep class com.example.domain.model.** { *; }

# Keep Google Play Services / ML Kit OCR text recognizers
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**

# Keep AndroidX Credential Manager & Google Identity
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Keep Firebase Firestore & AI Logic reflection targets
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.ai.** { *; }
-dontwarn com.google.firebase.**
