# El SDK de Brother usa reflexión y código nativo: no se debe ofuscar.
-keep class com.brother.** { *; }
-dontwarn com.brother.**
