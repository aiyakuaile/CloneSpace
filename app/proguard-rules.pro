# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class com.aiyakuaile.clonespace.engine.** {*; }
-keep class com.aiyakuaile.clonespace.engine.jnihook.** {*; }
-keep class mirror.** {*; }
-keep class android.** {*; }
-keep class com.android.** {*; }

-keep class com.aiyakuaile.clonespace.reflection.** {*; }
-keep @com.aiyakuaile.clonespace.reflection.annotation.BClass class * {*;}
-keep @com.aiyakuaile.clonespace.reflection.annotation.BClassName class * {*;}
-keep @com.aiyakuaile.clonespace.reflection.annotation.BClassNameNotProcess class * {*;}
-keepclasseswithmembernames class * {
    @com.aiyakuaile.clonespace.reflection.annotation.BField.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BFieldNotProcess.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BFieldSetNotProcess.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BFieldCheckNotProcess.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BMethod.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BStaticField.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BStaticMethod.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BMethodCheckNotProcess.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BConstructor.* <methods>;
    @com.aiyakuaile.clonespace.reflection.annotation.BConstructorNotProcess.* <methods>;
}