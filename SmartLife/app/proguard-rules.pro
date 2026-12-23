-keepattributes Signature
-keepattributes *Annotation*

-keep class kotlinx.serialization.** { *; }
-keepclassmembers class ** {
    @kotlinx.serialization.Serializable *;
}

-keep class ua.edu.mobile.smartlife.data.remote.** { *; }