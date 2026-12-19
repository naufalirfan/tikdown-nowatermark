# ProGuard/R8 rules for TikDown production build
# Libraries (Compose, Retrofit, OkHttp, Coil, Room, Billing, AdMob, UMP) supply their own consumer rules.

# --- Room: entities, DAOs, database ---
-keep class com.mas.tikdown.data.db.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }

# --- Retrofit 2 + Coroutines suspend functions reflection ---
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# --- Gson / API Models ---
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.mas.tikdown.data.api.** { *; }

# --- Parcelable ---
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

-dontwarn com.google.android.gms.**
-dontwarn kotlinx.coroutines.**
