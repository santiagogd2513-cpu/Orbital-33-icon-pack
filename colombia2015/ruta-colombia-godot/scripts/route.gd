extends Node3D

const ROAD_WIDTH := 8.6
var road_center := 0.0

func center(s: float) -> float:
	return 42.0 * sin(s / 210.0) + 22.0 * sin(s / 91.0)

func elevation(s: float) -> float:
	return 18.0 * sin(s / 370.0) + 6.0 * sin(s / 140.0) + 8.0 * sin(s / 1100.0)

func terrain(x: float, s: float) -> float:
	var d: float = absf(x - center(s))
	var blend: float = clampf((d - 6.0) / 100.0, 0.0, 1.0)
	var hills := 30.0 + 42.0 * sin(x * .008 + s * .002) + 27.0 * sin(x * .022 - s * .007) + 10.0 * cos(x * .053 + s * .018)
	return elevation(s) - .12 + blend * max(-10.0, hills)

func build(length: float, quality: int) -> void:
	var segments := 720 if quality >= 2 else 360
	var road_vertices := PackedVector3Array()
	var road_indices := PackedInt32Array()
	var terrain_vertices := PackedVector3Array()
	var terrain_indices := PackedInt32Array()
	for i in range(segments + 1):
		var s := float(i) / segments * length
		var c := center(s)
		var y := elevation(s)
		road_vertices.append(Vector3(c - ROAD_WIDTH/2.0, y, -s))
		road_vertices.append(Vector3(c + ROAD_WIDTH/2.0, y, -s))
		terrain_vertices.append(Vector3(c - 95.0, terrain(c - 95.0, s), -s))
		terrain_vertices.append(Vector3(c - ROAD_WIDTH/2.0, y - .02, -s))
		terrain_vertices.append(Vector3(c + ROAD_WIDTH/2.0, y - .02, -s))
		terrain_vertices.append(Vector3(c + 95.0, terrain(c + 95.0, s), -s))
	for i in range(segments):
		var a := i * 2; var b := (i + 1) * 2
		road_indices.append_array(PackedInt32Array([a,b,b+1,a,b+1,a+1]))
		var t := i * 4; var n := (i + 1) * 4
		road_indices.append_array(PackedInt32Array())
		terrain_indices.append_array(PackedInt32Array([t,n,n+1,t,n+1,t+1,t+2,n+2,n+3,t+2,n+3,t+3]))
	_add_mesh("Carretera", road_vertices, road_indices, Color("#202428"), true)
	_add_mesh("Cordillera", terrain_vertices, terrain_indices, Color("#294d2d"), true)
	for i in range(min(150, segments / 4)):
		var s: float = float(i + .4) * length / maxf(1.0, float(min(150, segments / 4)))
		var c := center(s) + (12.0 + (i % 9) * 5.0) * (-1.0 if i % 2 == 0 else 1.0)
		var tree := CSGCylinder3D.new(); tree.name = "Árbol"; tree.radius = .28; tree.height = 4.0; tree.position = Vector3(c, terrain(c,s)+2.0, -s); tree.material = _material(Color("#173b1d")); add_child(tree)

func _add_mesh(label: String, vertices: PackedVector3Array, indices: PackedInt32Array, color: Color, collision: bool) -> void:
	var mesh := ArrayMesh.new()
	var arrays := []
	arrays.resize(Mesh.ARRAY_MAX)
	arrays[Mesh.ARRAY_VERTEX] = vertices
	arrays[Mesh.ARRAY_INDEX] = indices
	mesh.add_surface_from_arrays(Mesh.PRIMITIVE_TRIANGLES, arrays)
	var body := StaticBody3D.new(); body.name = label
	var instance := MeshInstance3D.new(); instance.mesh = mesh; instance.material_override = _material(color); body.add_child(instance)
	if collision:
		var shape := CollisionShape3D.new(); shape.shape = mesh.create_trimesh_shape(); body.add_child(shape)
	add_child(body)

func _material(color: Color) -> StandardMaterial3D:
	var material := StandardMaterial3D.new(); material.albedo_color = color; material.roughness = .82; material.metallic = .0; return material
