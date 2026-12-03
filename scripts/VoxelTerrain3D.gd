extends Node3D
class_name VoxelTerrain3D

@export var world_size: int = 12
@export var block_size: float = 1.0

var blocks: Dictionary = {}
var materials: Dictionary = {}
var noise := FastNoiseLite.new()
var mountain_noise := FastNoiseLite.new()

func _ready() -> void:
_create_materials()

noise.seed = 2468
noise.frequency = 0.08

mountain_noise.seed = 8642
mountain_noise.frequency = 0.035

_generate_world()
_create_river()
_create_waterfall()
_create_castle()

func _create_materials() -> void:
materials["grass"] = _make_material(Color("#45A832"))
materials["dirt"] = _make_material(Color("#80502D"))
materials["stone"] = _make_material(Color("#858585"))
materials["wood"] = _make_material(Color("#75401F"))
materials["leaves"] = _make_material(Color("#237A32"))
materials["pink_leaves"] = _make_material(Color("#F47AB5"))
materials["pink_flower"] = _make_material(Color("#FF75B7"))
materials["white_flower"] = _make_material(Color.WHITE)
materials["flower_center"] = _make_material(Color("#FFD84D"))
materials["snow"] = _make_material(Color("#F0F7FF"))
materials["castle"] = _make_material(Color("#B9B8AC"))
materials["castle_roof"] = _make_material(Color("#8E3939"))
materials["gold"] = _make_material(Color("#FFD34E"))

var water := StandardMaterial3D.new()
water.albedo_color = Color(0.12, 0.55, 0.92, 0.72)
water.transparency = BaseMaterial3D.TRANSPARENCY_ALPHA
water.roughness = 0.15
water.metallic = 0.15
materials["water"] = water

func _make_material(color: Color) -> StandardMaterial3D:
var mat := StandardMaterial3D.new()
mat.albedo_color = color
return mat

func _surface_height(x: int, z: int) -> int:
var hills := noise.get_noise_2d(x, z) * 3.0
var mountains := maxf(0.0, mountain_noise.get_noise_2d(x, z) - 0.05) * 22.0
return int(round(hills + mountains)) + 2

func _generate_world() -> void:
for x in range(-world_size, world_size + 1):
for z in range(-world_size, world_size + 1):
var surface_y := _surface_height(x, z)

		# River channel
		var river_distance := abs(x + 5)
		var is_river := river_distance <= 1

		for y in range(-4, surface_y + 1):
			if is_river and y >= 1:
				continue

			var kind := "stone"

			if y == surface_y:
				kind = "grass"
			elif y >= surface_y - 3:
				kind = "dirt"

			if surface_y > 15 and y == surface_y:
				kind = "snow"

			_add_block(Vector3i(x, y, z), kind)

		if not is_river and surface_y <= 7:
			if _should_grow_tree(x, z):
				var pink_tree := abs(x * 11 + z * 7) % 3 == 0
				_create_tree(x, surface_y, z, pink_tree)
			elif _should_grow_flower(x, z):
				var white_flower := abs(x * 5 + z * 9) % 2 == 0
				_create_flower(x, surface_y, z, white_flower)

func _should_grow_tree(x: int, z: int) -> bool:
return abs(x * 7 + z * 13) % 17 == 0

func _should_grow_flower(x: int, z: int) -> bool:
return abs(x * 19 + z * 23) % 7 == 0

func _create_tree(x: int, ground_y: int, z: int, pink_tree: bool) -> void:
var leaf_type := "pink_leaves" if pink_tree else "leaves"

for y in range(1, 5):
	_add_block(Vector3i(x, ground_y + y, z), "wood")

for lx in range(-2, 3):
	for lz in range(-2, 3):
		for ly in range(3, 6):
			if abs(lx) + abs(lz) + abs(ly - 4) <= 5:
				var cell := Vector3i(x + lx, ground_y + ly, z + lz)
				_add_block(cell, leaf_type)

func _create_flower(x: int, ground_y: int, z: int, white_flower: bool) -> void:
var flower_type := "white_flower" if white_flower else "pink_flower"
var base := Vector3(x, ground_y + 0.5, z)

_add_flower_cube(base + Vector3(0, 0.12, 0), Vector3(0.12, 0.25, 0.12), materials["leaves"])
_add_flower_cube(base + Vector3(0, 0.32, 0), Vector3(0.20, 0.12, 0.20), materials[flower_type])
_add_flower_cube(base + Vector3(0.10, 0.32, 0), Vector3(0.12, 0.12, 0.12), materials[flower_type])
_add_flower_cube(base + Vector3(-0.10, 0.32, 0), Vector3(0.12, 0.12, 0.12), materials[flower_type])
_add_flower_cube(base + Vector3(0, 0.32, 0.10), Vector3(0.12, 0.12, 0.12), materials[flower_type])
_add_flower_cube(base + Vector3(0, 0.32, -0.10), Vector3(0.12, 0.12, 0.12), materials[flower_type])
_add_flower_cube(base + Vector3(0, 0.40, 0), Vector3(0.09, 0.09, 0.09), materials["flower_center"])

func _add_flower_cube(pos: Vector3, size: Vector3, material: StandardMaterial3D) -> void:
var mesh_instance := MeshInstance3D.new()
var cube := BoxMesh.new()
cube.size = size
mesh_instance.mesh = cube
mesh_instance.material_override = material
mesh_instance.position = pos
add_child(mesh_instance)

func _create_river() -> void:
var river := MeshInstance3D.new()
river.name = "BlueRiver"

var mesh := BoxMesh.new()
mesh.size = Vector3(2.8, 0.12, world_size * 2.0 + 2.0)
river.mesh = mesh
river.material_override = materials["water"]
river.position = Vector3(-5, 2.15, 0)
add_child(river)

func _create_waterfall() -> void:
var waterfall := MeshInstance3D.new()
waterfall.name = "MountainWaterfall"

var mesh := BoxMesh.new()
mesh.size = Vector3(2.0, 9.0, 0.25)
waterfall.mesh = mesh
waterfall.material_override = materials["water"]
waterfall.position = Vector3(-5, 6.5, -world_size + 1)
add_child(waterfall)

func _create_castle() -> void:
var cx := 7
var cz := 6
var ground := _surface_height(cx, cz)

# Castle floor
for x in range(0, 9):
	for z in range(0, 9):
		_add_block(Vector3i(cx + x - 4, ground + 1, cz + z - 4), "castle")

# Castle walls
for x in range(0, 9):
	for y in range(2, 6):
		_add_block(Vector3i(cx + x - 4, ground + y, cz - 4), "castle")
		_add_block(Vector3i(cx + x - 4, ground + y, cz + 4), "castle")

for z in range(0, 9):
	for y in range(2, 6):
		_add_block(Vector3i(cx - 4, ground + y, cz + z - 4), "castle")
		_add_block(Vector3i(cx + 4, ground + y, cz + z - 4), "castle")

# Four castle towers
for tx in [-4, 4]:
	for tz in [-4, 4]:
		for y in range(2, 9):
			_add_block(Vector3i(cx + tx, ground + y, cz + tz), "castle")
		for dx in range(-1, 2):
			for dz in range(-1, 2):
				_add_block(Vector3i(cx + tx + dx, ground + 9, cz + tz + dz), "castle_roof")

# Entrance and golden decoration
_add_block(Vector3i(cx, ground + 2, cz - 4), "wood")
_add_block(Vector3i(cx, ground + 3, cz - 4), "wood")
_add_block(Vector3i(cx, ground + 4, cz - 4), "gold")

func _add_block(cell: Vector3i, kind: String) -> void:
if blocks.has(cell):
return

if not materials.has(kind):
	kind = "grass"

var body := StaticBody3D.new()
body.position = Vector3(cell) * block_size
body.set_meta("block_type", kind)
add_child(body)

var mesh_instance := MeshInstance3D.new()
var cube := BoxMesh.new()
cube.size = Vector3.ONE * block_size
mesh_instance.mesh = cube
mesh_instance.material_override = materials[kind]
body.add_child(mesh_instance)

var collision := CollisionShape3D.new()
var shape := BoxShape3D.new()
shape.size = Vector3.ONE * block_size
collision.shape = shape
body.add_child(collision)

blocks[cell] = body

func mine_block(cell: Vector3i) -> void:
if not blocks.has(cell):
return

var block = blocks[cell]
blocks.erase(cell)
block.queue_free()

func place_block(cell: Vector3i, block_type: String = "grass") -> void:
if blocks.has(cell):
return

_add_block(cell, block_type)
