extends CharacterBody3D

var steering := 0.0
var airborne := false
var audio: AudioStreamPlayer
var playback: AudioStreamGeneratorPlayback
var audio_phase := 0.0

func _ready() -> void:
	var shape := CollisionShape3D.new(); var box := BoxShape3D.new(); box.size = Vector3(1.9, 1.3, 4.5); shape.shape = box; shape.position.y = .7; add_child(shape)
	var body := MeshInstance3D.new(); var mesh := BoxMesh.new(); mesh.size = Vector3(1.9, .7, 4.5); body.mesh = mesh; body.position.y = .75; body.material_override = _material(Color("#123a62"), .42); add_child(body)
	var spring := SpringArm3D.new(); spring.spring_length = 8.0; spring.margin = .45; spring.collision_mask = 1; spring.position = Vector3(0, 2.3, 0); spring.rotation_degrees.x = -12; add_child(spring)
	var camera := Camera3D.new(); camera.current = true; camera.fov = 62; spring.add_child(camera)
	audio = AudioStreamPlayer.new(); var generator := AudioStreamGenerator.new(); generator.mix_rate = 48000; generator.buffer_length = 0.25; audio.stream = generator; audio.volume_db = 7.0; add_child(audio); audio.play(); playback = audio.get_stream_playback() as AudioStreamGeneratorPlayback

func _physics_process(delta: float) -> void:
	var gas := (1.0 if Input.is_key_pressed(KEY_W) else 0.0) - (1.0 if Input.is_key_pressed(KEY_S) else 0.0)
	var steer_input := (1.0 if Input.is_key_pressed(KEY_D) else 0.0) - (1.0 if Input.is_key_pressed(KEY_A) else 0.0)
	steering = move_toward(steering, steer_input, delta * 3.5)
	var forward := -global_transform.basis.z
	velocity += forward * gas * 25.0 * delta
	velocity.x *= .995; velocity.z *= .995
	if not is_on_floor(): velocity.y -= 9.81 * delta
	else: velocity.y = min(velocity.y, 0.0)
	rotate_y(-steering * clamp(velocity.length() / 35.0, .05, 1.0) * delta)
	move_and_slide()
	if global_position.y < -20: global_position.y = 3.0; velocity.y = 0
	_push_audio(delta)

func _push_audio(delta: float) -> void:
	if playback == null: return
	var frames: int = mini(playback.get_frames_available(), 256)
	var frequency: float = 38.0 + velocity.length() * 2.5
	for i in range(frames):
		audio_phase = fmod(audio_phase + frequency * delta / max(1.0, float(frames)), 1.0)
		var sample: float = (sin(audio_phase * TAU) * .22 + sin(audio_phase * TAU * 2.0) * .09) * (0.45 + minf(1.0, velocity.length() / 30.0))
		playback.push_frame(Vector2(sample, sample))

func off_road() -> bool:
	return abs(global_position.x - (42.0 * sin(-global_position.z / 210.0) + 22.0 * sin(-global_position.z / 91.0))) > 4.8

func _material(color: Color, smooth: float) -> StandardMaterial3D:
	var m := StandardMaterial3D.new(); m.albedo_color = color; m.metallic = .35; m.roughness = smooth; return m
