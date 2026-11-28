# Ruta Colombia 2015 — Unity URP Ultra

Migración experimental del simulador a Unity 6 con Universal Render Pipeline. La versión Filament se conserva en `../ruta-colombia/` como respaldo.

## Perfil gráfico

El proyecto usa URP porque está pensado para funcionar desde Android hasta equipos de gama alta. El perfil Ultra activa sombras suaves, color HDR, postprocesado ACES, bloom sutil, anisotropía y una ruta de geometría densa cerca del vehículo con simplificación a distancia.

## Controles de prueba

`W/S` aceleran y frenan; `A/D` giran. En Android se sustituirán por controles táctiles en la siguiente iteración. La cámara usa SphereCast para no atravesar el terreno y el coche usa Rigidbody con colisión física real.

## Compilación

La acción `ruta-colombia-unity.yml` utiliza Unity 6000.0.60f1 y Android Build Support. GitHub requiere configurar `UNITY_EMAIL`, `UNITY_PASSWORD` y `UNITY_LICENSE` como secretos del repositorio; sin una licencia válida Unity no puede compilar en Actions.
