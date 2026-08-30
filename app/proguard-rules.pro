# ==========================================
# MULTI-LAYER SECURITY & CODE OBFUSCATION RULES
# ==========================================

# 1. Strip debug loggings in release builds
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
}

# 2. Obfuscate internal security and data layers
-repackageclasses ''
-allowaccessmodification
-overloadaggressively

# 3. Room & Database Protection
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Dao interface * { *; }
-keep @androidx.room.Entity class * { *; }

# 4. Serialization & Data Models
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers enum * { *; }
