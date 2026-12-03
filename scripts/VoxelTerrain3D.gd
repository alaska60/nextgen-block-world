extends Node3D
class_name VoxelTerrain3D

@export var world_size: int = 32
@export var block_size: float = 1.0

var blocks: Dictionary = {}

func _ready() -> void:
	generate_world()

func generate_world() -> void:
	var noise := FastNoiseLite.new()
	noise.frequency = 0.08
	noise.seed = 4096

	for x in range(-world_size, world_size):
		for z in range(-world_size, world_size):
			var height := int(noise.get_noise_2d(x, z) * 3.0) + 2

			for y in range(height):
				var block_type := "grass"
				if y < height - 1:
					block_type = "dirt"
				if y < height - 3:
					block_type = "stone"

				create_block(Vector3i(x, y, z), block_type)

func create_block(cell: Vector3i, block_type: String) -> void:
	if blocks.has(cell):
		return

	var block := StaticBody3D.new()
	block.position = Vector3(cell) * block_size
	block.name = block_type

	var mesh := MeshInstance3D.new()
	var box := BoxMesh.new()
	box.size = Vector3.ONE * block_size

	var material := StandardMaterial3D.new()

	match block_type:
		"grass":
			material.albedo_color = Color("#399447")
		"dirt":
			material.albedo_color = Color("#80512D")
		"stone":
			material.albedo_color = Color("#777777")

	box.material = material
	mesh.mesh = box
	block.add_child(mesh)

	var collision := CollisionShape3D.new()
	var shape := BoxShape3D.new()
	shape.size = Vector3.ONE * block_size
	collision.shape = shape
	block.add_child(collision)

	add_child(block)
	blocks[cell] = block
