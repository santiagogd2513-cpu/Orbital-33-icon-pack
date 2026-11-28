# Prueba del APK en Android

1. Abrir el APK de la prerelease `ruta-colombia-ci-N`; confirmar que el título sea Ruta Colombia 2015.
2. Iniciar CONDUCIR. Comprobar cielo, vía, terreno y coche; no basta con que compile.
3. Mantener GAS y una flecha simultáneamente; soltar cada dedo por separado.
4. Frenar desde 80 km/h; comparar distancia en SECO y MOJADO en el mismo punto.
5. Cambiar D/R únicamente al detenerse. Confirmar que frenar no selecciona marcha atrás.
6. Recorrer el tramo y probar las tres cámaras, pausa, reinicio y retorno después de minimizar.
7. Comparar Ultra y Alto en el mismo lugar. Anotar dispositivo, Android, resolución, FPS y temperatura percibida.
8. Reiniciar la app y comprobar la posición guardada, sin acelerador atascado.

Limitaciones actuales: no audio, tráfico ni clima dinámico; geometría provisional; sin colisión con decoración ni suspensión por rueda. El botón MOJADO es un ensayo de superficie. La cámara delantera no es una cabina modelada.

Fallos de arranque: obtener `adb logcat -s RutaColombia AndroidRuntime Filament` y registrar el modelo/GPU. No declarar la fase terminada solo por un build correcto.
