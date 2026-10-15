# ProGuard/R8 rules for TikDown production build

# --- Keep all application classes (entry points) ---
-keep class com.mas.tikdown.** { *; }

# --- Room: entities, DAOs, database ---
-keep class com.mas.tikdown.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class androidx.room.** { *; }

# --- Retrofit/Gson: response models, API interfaces ---
-keep class com.mas.tikdown.data.api.** { *; }
-keep class * implements retrofit2.Call { *; }
-keep class * implements retrofit2.http.* { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# --- OkHttp/Okio ---
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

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

# --- Optimize: allow obfuscation of private/internal logic ---
# Data classes with @SerializedName keep field names via annotation
# R8 will automatically keep fields annotated with @SerializedName