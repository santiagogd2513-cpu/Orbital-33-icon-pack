# Ruta Colombia 2015 — Bogotá a Medellín

Simulador Android en desarrollo con **Google Filament 1.81.0**. Proyecto independiente en `ruta-colombia/`, dentro de la rama `codex/nuevo-proyecto-20261127-bdyh7f` del repositorio Orbital-33-icon-pack.

**Estado: fase 1 cerrada técnicamente y fase 2 integrada en una primera entrega jugable.** Incluye un corredor condensado de 24 km con seis sectores históricos, coche con cabina interior, audio procedural, saltos con gravedad y aterrizaje, cámaras, controles multitáctiles, pausa, guardado de posición y perfiles Ultra/Alto. La geometría sigue siendo procedural y debe sustituirse por activos georreferenciados licenciados para alcanzar el fotorealismo final. El plan tiene exactamente [tres fases grandes](docs/TRES_FASES.md).

## Ejecutar y compilar

Android 8.0 o superior, OpenGL ES 3.0, ARM64 (teléfonos) o x86_64 (emuladores). Nombre de paquete de pruebas: `co.rutacolombia.sim.preview`. Se registra como juego y se abre en horizontal a pantalla completa.

En Linux, con JDK 21 y Android SDK 37:

```sh
cd ruta-colombia
./tools/build_assets.sh
python3 tools/verify_project.py
./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug
```

Los recursos gráficos se generan desde las fuentes incluidas antes de compilar. `build_assets.sh` produce los binarios locales y Actions ejecuta ese mismo script. `matc`, `cmgen` y las bibliotecas Android usan **la misma versión**. El script comprueba el SHA-256 de la distribución oficial. Gradle Wrapper 9.4.1 también fija su SHA-256. AGP 9.2.0.

GitHub Actions ejecuta la regeneración, verificaciones, tests de física y Android Lint antes de publicar. Cada push que afecte este proyecto en su rama genera un APK en Artifacts y un **APK directo en una prerelease** con etiqueta `ruta-colombia-ci-N`. Los ZIP de código fuente que GitHub añade a las Releases no son el juego. Instalar el archivo `.apk`. Las prereleases son compilaciones de depuración, no paquetes de producción.

## Controles

- `CONDUCIR`: iniciar o continuar; `PAUSA`: detener la simulación.
- Flechas izquierda/derecha: dirección progresiva; se pueden mantener junto con GAS/FRENO.
- `D → R`: seleccionar marcha atrás, solo estando prácticamente detenido.
- `CÁMARA`: persecución cercana, lejana y cámara delantera.
- `ULTRA / ALTO`: calidad de renderizado; Ultra es el valor inicial.
- `SECO / MOJADO`: cambia el agarre y el acabado del asfalto para comprobar frenadas. No simula lluvia todavía.
- `REINICIAR`: recuperar el coche y volver al inicio del tramo.

El frenado, la dirección y las pendientes usan metros, segundos y kilogramos, con actualización fija a 120 Hz. El modelo actual es de bicicleta, con fuerza motriz, caja automática, resistencia aerodinámica, rodadura y límite de adherencia. **No incluye aún suspensión por rueda, deformación ni colisiones con la decoración.** El coche sigue la altura del terreno: no hay dinámica vertical completa.

## Renderizado y audio implementados

Filament OpenGL, materiales lit PBR con metallic/roughness/clear coat, entorno HDR original con IBL especular y difusa, sol blanco de 150 000 lux al mediodía, exposición física fija, tone mapping ACES, contraste y saturación reforzados, SSAO, bloom, niebla y sombras en cascada. Ultra activa SSR, TAA, SSAO completo y sombras de 4096 con cuatro cascadas; Alto reduce esos costes. El perfil solar queda preparado para variar de blanco al mediodía a cálido por la mañana/tarde y naranja al amanecer/atardecer. Se renderiza a resolución de pantalla, sin declarar 4K cuando no lo es. SSR solo refleja información visible en pantalla; IBL no equivale a iluminación global dinámica. No se promete una tasa de FPS antes de medir teléfonos reales.

El audio se sintetiza en tiempo real con `AudioTrack`: armónicos de motor ligados a RPM, viento ligado a velocidad y rodadura de neumáticos. No depende de música ni muestras descargadas y se detiene al pausar la actividad.

El escenario procedural sirve para validar estos sistemas. Montañas, vegetación, casas y vehículo tienen formas provisionales. El coche ahora abandona el contacto con el terreno al superar una cresta a velocidad alta, aplica gravedad y vuelve a aterrizar. El fotorealismo exige sustituirlos por modelos y superficies detalladas, trabajo de la fase 2 y del acabado de la fase 3.

## Referencias y derechos

[Fuentes y procedencia](docs/FUENTES.md). Cielo y geometría de esta base generados por código propio. No contiene mapas, fotos, marcas, vehículos ni música extraídos de otros juegos. Filament se distribuye bajo Apache-2.0; Gradle y las dependencias conservan sus respectivas licencias.
