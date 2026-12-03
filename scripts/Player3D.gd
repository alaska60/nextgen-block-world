extends CharacterBody3D
class_name BlockSurvivorPlayer3D

@export var move_speed: float = 5.0
@export var run_speed: float = 8.0
@export var jump_velocity: float = 5.5
@export var mouse_sensitivity: float = 0.003
@export var reach_distance: float = 6.0

var touch_move: Vector2 = Vector2.ZERO
var gravity: float = 15.0
var camera_pitch: float = 0.0
var action_cooldown: float = 0.0
var health: int = 100

var camera_pivot: Node3D
var camera: Camera3D

func _ready() -> void:
	_create_player()
	_create_camera()

func _create_player() -> void:
	var collision := CollisionShape3D.new()
	var shape := CapsuleShape3D.new()
	shape.radius = 0.4
	shape.height = 1.8
	collision.shape = shape
	collision.position.y = 0.9
	add_child(collision)

	var body := MeshInstance3D.new()
	var capsule := CapsuleMesh.new()
	capsule.radius = 0.4
	capsule.height = 1.8
	body.mesh = capsule
	body.position.y = 0.9

	var material := StandardMaterial3D.new()
	material.albedo_color = Color("#2878D0")
	body.material_override = material
	add_child(body)

func _create_camera() -> void:
	camera_pivot = Node3D.new()
	camera_pivot.position.y = 1.5
	add_child(camera_pivot)

	camera = Camera3D.new()
	camera.position = Vector3(0, 1.2, 4.5)
	camera_pivot.add_child(camera)
	camera.look_at(Vector3(0, 1.2, 0))
	camera.current = true

func _physics_process(delta: float) -> void:
	action_cooldown = maxf(0.0, action_cooldown - delta)

	if not is_on_floor():
		velocity.y -= gravity * delta

	var direction := touch_move

	if direction.length() < 0.05:
		direction = Input.get_vector(
			"ui_left", "ui_right", "ui_up", "ui_down"
		)

	var forward := -camera_pivot.global_basis.z
	var right := camera_pivot.global_basis.x
	forward.y = 0.0
	right.y = 0.0
	forward = forward.normalized()
	right = right.normalized()

	var movement := right * direction.x - forward * direction.y
	var speed := move_speed

	if Input.is_key_pressed(KEY_SHIFT):
		speed = run_speed

	velocity.x = movement.x * speed
	velocity.z = movement.z * speed

	if movement.length() > 0.1:
		rotation.y = lerp_angle(
			rotation.y,
			atan2(-movement.x, -movement.z),
			delta * 10.0
		)

	move_and_slide()

func set_touch_move(value: Vector2) -> void:
	touch_move = value

func jump() -> void:
	if is_on_floor():
		velocity.y = jump_velocity

func get_terrain() -> VoxelTerrain3D:
	return get_parent().get_node_or_null("VoxelTerrain") as VoxelTerrain3D

func get_block_hit() -> Dictionary:
	if camera == null:
		return {}

	var origin := camera.global_position
	var target := origin - camera.global_basis.z * reach_distance

	var query := PhysicsRayQueryParameters3D.create(origin, target)
	query.exclude = [self]

	return get_world_3d().direct_space_state.intersect_ray(query)

func attack() -> void:
	if action_cooldown > 0.0:
		return

	action_cooldown = 0.4
	print("Attack action")

func break_block() -> void:
	if action_cooldown > 0.0:
		return

	var hit := get_block_hit()
	if hit.is_empty():
		return

	var terrain := get_terrain()
	if terrain == null:
		return

	var block := hit["collider"] as Node3D
	var cell := Vector3i(
		roundi(block.position.x / terrain.block_size),
		roundi(block.position.y / terrain.block_size),
		roundi(block.position.z / terrain.block_size)
	)

	if terrain.mine_block(cell):
		action_cooldown = 0.25

func place_block() -> void:
	var hit := get_block_hit()
	if hit.is_empty():
		return

	var terrain := get_terrain()
	if terrain == null:
		return

	var normal: Vector3 = hit["normal"]
	var block := hit["collider"] as Node3D

	var target_position := block.position + normal * terrain.block_size

	var cell := Vector3i(
		roundi(target_position.x / terrain.block_size),
		roundi(target_position.y / terrain.block_size),
		roundi(target_position.z / terrain.block_size)
	)

	terrain.place_block(cell, "grass")

func rotate_camera(relative: Vector2) -> void:
	camera_pivot.rotate_y(-relative.x * mouse_sensitivity)

	camera_pitch = clampf(
		camera_pitch - relative.y * mouse_sensitivity,
		-1.0,
		1.0
	)

	camera_pivot.rotation.x = camera_pitch
