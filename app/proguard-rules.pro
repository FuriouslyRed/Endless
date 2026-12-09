# The Xposed entry point and every class reachable from it are looked up by name
# at runtime, so nothing in this module may be renamed or removed.
-keep class io.github.furiouslyred.endelium.EndeliumModule { *; }
-keep class io.github.furiouslyred.endelium.core.** { *; }
-keep class io.github.furiouslyred.endelium.hooks.** { *; }
-keep class io.github.furiouslyred.endelium.ui.** { *; }

-dontwarn io.github.libxposed.**
-keepattributes SourceFile,LineNumberTable
