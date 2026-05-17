-keepattributes Signature
-keepattributes *Annotation*

# HiveMQ MQTT Client
-keep class com.hivemq.** { *; }
-keep class io.netty.** { *; }
-dontwarn io.netty.**
-dontwarn org.slf4j.**
-dontwarn com.hivemq.**

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
