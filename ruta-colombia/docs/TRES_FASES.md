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

**Implementado en la base inicial:** renderer, materiales, IBL, perfiles, tramo procedural de 3 km, conducción inicial, tres cámaras, multitáctil, pausa, posición guardada, tests de física y CI.

**Pendiente para cerrar esta fase:** validar el APK en teléfono real, medir GPU/RAM/temperatura, integrar suspensión y colisiones completas, streaming/LOD/origen flotante y el pipeline de vehículos glTF. La geometría provisional no es un criterio de fotorealismo final.

**Criterio de cierre:** completar el tramo sin fallos de recursos, mantener controles correctos al minimizar/reanudar, comprobar frenado y colisiones con pruebas repetibles y documentar el rendimiento observado de Ultra y Alto en el dispositivo objetivo.

## Fase 2 — Ruta histórica y mundo de Colombia

**Entrega:** corredor continuo Bogotá–Medellín con topografía, vía, poblaciones y vehículos reconocibles de 2015.

- Usar como referencia histórica el corredor Bogotá → La Vega → Villeta → Guaduas → Honda → La Dorada → Puerto Triunfo/Doradal → El Santuario → Guarne → Medellín.
- Verificar por sector el trazado, las variantes, puentes, peajes, túneles y señales existentes en 2015. No incorporar obras modernas por defecto. Corredor no significa atravesar todos los centros urbanos.
- Definir geometría y elevaciones con datos permitidos, registro de fuente/fecha/licencia y contraste con fotografías de época. La referencia oficial de 2015 es un itinerario, no una malla cartográfica.
- Escala prevista: distancias físicas reales dentro del corredor; el tramo de pruebas no define una compresión del mapa. El alcance es la carretera y su entorno visible, no toda Colombia.
- Sectores de sabana, descenso al Magdalena, valle cálido y ascenso al Oriente antioqueño, con vegetación apropiada y arquitectura regional.
- Superficies PBR detalladas de asfalto, pintura, roca, suelo, metal y agua; modelos originales o con licencia, vegetación y estructuras con LOD.
- Un turismo y un vehículo pesado de referencia, cabinas, instrumentos, luces y físicas parametrizadas; calibrar con especificaciones verificadas.

**Criterio de cierre:** recorrido completo de extremo a extremo, transiciones sin cortes, inventario de referencias históricas por sector y evaluación visual con capturas del juego real.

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
