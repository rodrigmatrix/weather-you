# Glance finds the widgets on the home screen by class name, and remembers that name between app updates.
# Without this R8 merges the small widgets into one class, and refreshing one draws it over all the others.
-keep class * extends androidx.glance.appwidget.GlanceAppWidget
