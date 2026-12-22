# Keep FitFuel data models and SQLite helpers intact under R8
-keep class com.fitfuel.app.data.** { *; }

# Keep readable stack traces for debugging if an error ever occurs
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
