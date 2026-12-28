# Keep Kotlinx Serialization generated serializers & companions under R8 fullMode
-keepattributes *Annotation*,InnerClasses,Signature
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keep,includedescriptorclasses class com.northfield.loreturn.domain.model.**$$serializer { *; }
-keepclassmembers class com.northfield.loreturn.domain.model.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.northfield.loreturn.data.remote.**$$serializer { *; }
-keepclassmembers class com.northfield.loreturn.data.remote.** {
    *** Companion;
}

# Keep Room database, entities, DAOs and constructors
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class com.northfield.loreturn.data.local.** { *; }

# Keep Google Play Billing v8 classes
-keep class com.android.billingclient.api.** { *; }

# Keep Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }

# Keep Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Glance widgets & TileService
-keep class com.northfield.loreturn.widget.** { *; }
-keep class com.northfield.loreturn.tile.** { *; }
