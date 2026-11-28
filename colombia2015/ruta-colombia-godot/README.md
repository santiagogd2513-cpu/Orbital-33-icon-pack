# Ruta Colombia 2015 — Godot Mobile

Migración del simulador a Godot 4.6. La versión Filament y el prototipo Unity se conservan en carpetas separadas.

El proyecto usa el renderizador Mobile con Vulkan, carretera procedural con colisión trimesh, `CharacterBody3D`, `SpringArm3D` para evitar que la cámara atraviese el terreno, iluminación direccional, cielo procedural, niebla y exportación Android sin licencia comercial.

En GitHub Actions se instala Godot y se ejecuta `godot --headless --export-debug Android`, por lo que no depende de un computador personal.
