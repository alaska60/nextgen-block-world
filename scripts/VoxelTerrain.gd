extends Node2D
class_name VoxelTerrainGenerator

@export var chunk_radius: int = 24
@export var block_size: int = 48

enum BlockType { GRASS, DIRT, STONE, WOOD, WATER, EMERALD_ORE }

var world_blocks: Dictionary = {}
var seed_offset: int = 4096

func _ready() -> void:
	_generate_island()
	queue_redraw()

func _generate_island() -> void:
	var noise := FastNoiseLite.new()
	noise.seed = seed_offset
	noise.frequency = 0.09
	for gx in range(-chunk_radius, chunk_radius + 1):
		for gy in range(-chunk_radius, chunk_radius + 1):
			var n := noise.get_noise_2d(float(gx), float(gy))
			var dist := Vector2(gx, gy).length()
			var btype := BlockType.GRASS
			if dist > float(chunk_radius - 3):
				btype = BlockType.WATER
			elif n > 0.36:
				btype = BlockType.STONE
			elif n > 0.28 and (gx + gy) % 5 == 0:
				btype = BlockType.EMERALD_ORE
			elif n < -0.18:
				btype = BlockType.WOOD
			world_blocks[Vector2i(gx, gy)] = btype

func mine_block_at(world_pos: Vector2) -> int:
	var cell := Vector2i(floori(world_pos.x / block_size), floori(world_pos.y / block_size))
	if not world_blocks.has(cell):
		return -1
	var mined: int = world_blocks[cell]
	if mined != BlockType.WATER:
		world_blocks[cell] = BlockType.DIRT
		queue_redraw()
	return mined

func _draw() -> void:
	for cell in world_blocks.keys():
		var btype: int = world_blocks[cell]
		var col := Color("#226844")
		match btype:
			BlockType.DIRT:
				col = Color("#6B4423")
			BlockType.STONE:
				col = Color("#64748B")
			BlockType.WOOD:
				col = Color("#854D0E")
			BlockType.WATER:
				col = Color("#0284C7")
			BlockType.EMERALD_ORE:
				col = Color("#10B981")
		var rect := Rect2(Vector2(cell.x * block_size, cell.y * block_size), Vector2(block_size - 1, block_size - 1))
		draw_rect(rect, col)
