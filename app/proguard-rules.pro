# ProGuard/R8 rules for TikDown production build

# --- Keep all application classes (entry points) ---
-keep class com.mas.tikdown.** { *; }

# --- Room: entities, DAOs, database ---
-keep class com.mas.tikdown.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.room.** { *; }

# --- Retrofit 2 + Coroutines suspend functions reflection fix in R8 ---
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep class retrofit2.** { *; }
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# --- Gson / Serialization ---
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.google.gson.** { *; }
-keep class com.mas.tikdown.data.api.** { *; }

# --- OkHttp/Okio ---
-keep class okhttp3.** { *; }
-keep class okio.** { *; }

# --- Play Billing ---
-keep class com.android.billingclient.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# --- Ads / UMP ---
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }

# --- Coroutines / Kotlinx ---
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# --- Coil ---
-keep class coil.** { *; }

# --- Compose / Material ---
-keep class androidx.compose.** { *; }
-keep class androidx.lifecycle.** { *; }
-keep class androidx.navigation.** { *; }
-keep class androidx.activity.** { *; }

# --- JSON / Serialization ---
-keep class org.json.** { *; }