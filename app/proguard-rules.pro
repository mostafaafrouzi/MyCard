# Keep Room / crypto / SQLCipher
-keep class * extends androidx.room.RoomDatabase
-dontwarn org.bouncycastle.**
-dontwarn net.zetetic.**
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }
-keepclassmembers class * {
    @androidx.room.* <methods>;
}
-keep class com.afrouzi.mycard.reminders.ExpiryCheckWorker { *; }
-dontwarn javax.annotation.Nullable
-dontwarn javax.annotation.concurrent.GuardedBy
