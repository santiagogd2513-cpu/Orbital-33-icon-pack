extends Node3D

const Vehicle = preload("res://scripts/vehicle.gd")
const Route = preload("res://scripts/route.gd")
var vehicle: CharacterBody3D
var hud: Label

func _ready() -> void:
	RenderingServer.set_default_clear_color(Color("#657d91"))
	var route := Route.new()
	add_child(route)
	route.build(24000.0, 2)
	_create_lighting()
	vehicle = Vehicle.new()
	vehicle.position = Vector3(0, 1.2, -18)
	add_child(vehicle)
	_create_hud()

func _create_lighting() -> void:
	var world := WorldEnvironment.new()
	var env := Environment.new()
	env.background_mode = Environment.BG_SKY
	var sky := Sky.new()
	var sky_mat := ProceduralSkyMaterial.new()
	sky_mat.sky_top_color = Color("#426b9a")
	sky_mat.sky_horizon_color = Color("#b8c6d0")
	sky_mat.ground_bottom_color = Color("#132419")
	sky_mat.ground_horizon_color = Color("#61715d")
	sky_mat.sun_angle_max = 8.0
	sky_mat.sun_curve = 0.12
	sky.sky_material = sky_mat
	env.sky = sky
	env.ambient_light_source = Environment.AMBIENT_SOURCE_SKY
	env.ambient_light_energy = 0.65
	env.tonemap_mode = Environment.TONE_MAPPER_ACES
	env.glow_enabled = true
	env.glow_intensity = 0.55
	env.glow_strength = 0.8
	env.fog_enabled = true
	env.fog_light_color = Color("#9baeb5")
	env.fog_density = 0.0015
	world.environment = env
	add_child(world)
	var sun := DirectionalLight3D.new()
	sun.name = "Sol blanco de mediodía"
	sun.light_color = Color("#fffdf4")
	sun.light_energy = 1.35
	sun.shadow_enabled = true
	sun.directional_shadow_max_distance = 420.0
	sun.directional_shadow_mode = DirectionalLight3D.SHADOW_PARALLEL_4_SPLITS
	sun.rotation_degrees = Vector3(-48, -32, 0)
	add_child(sun)

func _create_hud() -> void:
	hud = Label.new()
	hud.position = Vector2(28, 24)
	hud.add_theme_font_size_override("font_size", 22)
	hud.text = "RUTA COLOMBIA 2015\nBOGOTÁ / MEDELLÍN · GODOT MOBILE"
	add_child(hud)

func _process(_delta: float) -> void:
	if vehicle and hud:
		hud.text = "RUTA COLOMBIA 2015\nBOGOTÁ / MEDELLÍN · GODOT MOBILE\n%03d km/h  ·  %s" % [round(vehicle.velocity.length() * 3.6), "FUERA DEL ASFALTO" if vehicle.off_road() else "ASFALTO"]
