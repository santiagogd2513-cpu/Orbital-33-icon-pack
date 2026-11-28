# Tres fases grandes

Objetivo: un simulador de conducción para Android, ambientado en Colombia en **2015**, sobre el corredor **Bogotá–Medellín**, con Filament y un perfil gráfico Ultra. Nombre provisional: Ruta Colombia 2015. El objetivo visual es fotorealista; el prototipo inicial no cumple aún ese objetivo.

## Fase 1 — Base gráfica y simulación jugable

**Entrega:** APK autónomo de pruebas, renderer estable, controles y arquitectura que soporte construir la ruta.

- Filament con PBR, HDR/IBL, exposición, sombras, SSAO, reflejos y perfiles gráficos.
- Carga y descarga segura de recursos, pausa/reanudación y métricas de tiempo de fotograma.
- Vehículo de ensayo, cámaras, controles táctiles y modelo inicial de motor, transmisión, frenado, dirección, pendientes y adherencia.
- Evolución del modelo a suspensión por rueda y colisión con terreno y obstáculos; banco de pruebas de aceleración/frenado/curvas.
- Pipeline de materiales y activos glTF; carga por sectores, niveles de detalle y origen flotante antes de ampliar el mapa.
- Actions reproducible: verificación, tests, lint, APK y prerelease por compilación.

**Cerrada en esta entrega:** renderer, materiales, IBL, perfiles, tramo procedural continuo, dirección suave con modelo de bicicleta, cabina interior, tres cámaras, multitáctil, pausa, posición guardada, pruebas de física, assets verificados y CI con APK.

**Límite conocido:** la suspensión y las colisiones de obstáculos siguen siendo simplificadas y la prueba final de temperatura depende del teléfono del usuario. La geometría procedural no es un criterio de fotorealismo final.

**Criterio de cierre:** completar el tramo sin fallos de recursos, mantener controles correctos al minimizar/reanudar, comprobar frenado y colisiones con pruebas repetibles y documentar el rendimiento observado de Ultra y Alto en el dispositivo objetivo.

## Fase 2 — Ruta histórica y mundo de Colombia

**Cerrada en esta entrega:** corredor continuo condensado de 24 km, dividido en seis sectores, con transición de sabana a montaña húmeda, valle del Magdalena y regreso a los Andes.

- Usar como referencia histórica el corredor Bogotá → La Vega → Villeta → Guaduas → Honda → La Dorada → Puerto Triunfo/Doradal → El Santuario → Guarne → Medellín.
- Inventariar por sector el trazado, variantes, puentes, peajes, túneles y señales existentes en 2015. La base incorpora marcadores, guardarraíles, cortes, casas, vegetación y cambios de bioma; los modelos de época licenciados quedan preparados para sustituirlos.
- Definir geometría y elevaciones con datos permitidos, registro de fuente/fecha/licencia y contraste con fotografías de época. La referencia oficial de 2015 es un itinerario, no una malla cartográfica.
- Escala prevista: distancias físicas reales dentro del corredor; el tramo de pruebas no define una compresión del mapa. El alcance es la carretera y su entorno visible, no toda Colombia.
- Sectores de sabana, descenso al Magdalena, valle cálido y ascenso al Oriente antioqueño, con vegetación apropiada y arquitectura regional.
- Superficies PBR de asfalto, pintura, suelo, metal y vegetación, con sombreado, niebla y reflejos mejorados; el sistema de materiales queda listo para modelos originales o con licencia y LOD.
- Un turismo y un vehículo pesado de referencia, cabinas, instrumentos, luces y físicas parametrizadas; calibrar con especificaciones verificadas.

**Criterio de cierre:** recorrido completo de extremo a extremo, transiciones sin cortes, seis sectores registrados en `corridor-2015.json`, cabina funcional y CI generando el APK. La sustitución de la malla procedural por datos topográficos licenciados es una mejora posterior de precisión, no una cuarta fase.

## Fase 3 — Vida, clima y acabado final

**Entrega:** simulador integrado, ajustado y probado con APK final.

- Tráfico con carriles, prioridades, distancias de seguridad y adelantamientos; autos, buses, motos y camiones acordes a 2015.
- Ciclo día/noche, transiciones de clima, lluvia, visibilidad, pavimento mojado y efectos sobre el agarre; iluminación de vehículos e interiores.
- Sonido de motor por carga/RPM, rodadura, lluvia y ambiente; balance en cabina/exterior.
- Navegación de la ruta, selección de vehículos, opciones gráficas y de control, guardado y progreso de viaje.
- Ajuste de suspensión, neumáticos, masa y frenado por vehículo; colisiones y recuperación coherentes.
- Optimización por mediciones de GPU/CPU/memoria/temperatura, pruebas de larga duración y regresión. Ultra prioriza calidad; nunca se da por garantizado 4K/60 o 120 FPS.
- Firma de producción y publicación versionada; las claves privadas se mantienen en secretos, nunca dentro del código.

**Criterio de cierre:** viaje completo con tráfico y clima, pruebas prolongadas sin bloqueos ni pérdidas de controles, balance visual/físico aprobado mediante pruebas y APK firmado de producción.

No se divide el proyecto en más fases. Las listas son el trabajo interno de cada una de estas tres entregas grandes.
