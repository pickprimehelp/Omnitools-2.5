# Safe ProGuard / R8 Rules for OmniTools
# Preserves all app classes, resources, Compose/Lifecycle reflection, and AdMob entry points
# while safely obfuscating library internals to satisfy Play Console DEX optimization thresholds.

# Keep all app code and generated R classes completely intact
-keep class com.example.** { *; }
-keep class com.aistudio.omnitools.xkrvp.** { *; }

# Keep Android Manifest & Jetpack Startup entry points
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider
-keep class androidx.core.content.FileProvider { *; }
-keep class * extends androidx.startup.Initializer { *; }

# Keep AdMob / UMP / Play Services entry points intact
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }

# Keep Compose, Activity, Lifecycle & SavedState reflection bridges intact
-keep class androidx.compose.ui.platform.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class androidx.activity.** { *; }
-keep class androidx.savedstate.** { *; }

-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable


