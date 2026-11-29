# Keep Flutter wrapper & StoryPad app entry points
-keep class io.flutter.app.** { *; }
-keep class io.flutter.plugin.** { *; }
-keep class io.flutter.util.** { *; }
-keep class io.flutter.view.** { *; }
-keep class io.flutter.** { *; }
-keep class io.flutter.plugins.** { *; }
-keep class com.tc.writestory.** { *; }

# Keep ObjectBox native bindings & models
-keep class io.objectbox.** { *; }
-dontwarn io.objectbox.**

# Keep AudioService & local notifications classes
-keep class com.ryanheise.audioservice.** { *; }
-keep class com.dexterous.flutterlocalnotifications.** { *; }
-dontwarn com.google.errorprone.annotations.**

# Flutter optional Play Core deferred-component references
-dontwarn com.google.android.play.core.**
