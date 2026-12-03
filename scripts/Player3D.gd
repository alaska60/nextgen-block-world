extends CharacterBody3D
class_name BlockSurvivorPlayer3D

signal health_changed(value: float)

@export var move_speed: float = 5.0
@export var run_speed: float = 8.0
@export var jump_force: float = 5.5
@export var gravity: float = 18.0
@export var reach: float = 6.0

var touch_move := Vector2.ZERO
var health := 100.0
var max_health := 100.0
var camera_pitch := -0.2
var attack_cooldown := 0.0

var camera_pivot: Node3D
var camera: Camera3D
var character_model: Node3D
var body_mesh: MeshInstance3D
var left_leg: MeshInstance3D
var right_leg: MeshInstance3D
var animation_time := 0.0

func _ready() -> void:
	add_to_group("player")
	_create_character()
	_create_camera()
	_create_collision()

func _create_collision() -> void:
	var collision := CollisionShape3D.new()
	var shape := CapsuleShape3D.new()
	shape.radius = 0.35
	shape.height = 1.8
	collision.shape = shape
	collision.position.y = 0.9
	add_child(collision)

func _create_character() -> void:
	character_model = Node3D.new()
	character_model.name = "VoxelHuman"
	add_child(character_model)

	_add_cube("Body", Vector3(0, 1.1, 0),
		Vector3(0.65, 0.8, 0.35), Color("#2879D8"))

	_add_cube("Head", Vector3(0, 1.85, 0),
		Vector3(0.48, 0.48, 0.48), Color("#E8B18A"))

	_add_cube("Hair", Vector3(0, 2.10, 0),
		Vector3(0.5, 0.16, 0.5), Color("#493020"))

	_add_cube("LeftArm", Vector3(-0.48, 1.15, 0),
		Vector3(0.22, 0.65, 0.25), Color("#E8B18A"))

	_add_cube("RightArm", Vector3(0.48, 1.15, 0),
		Vector3(0.22, 0.65, 0.25), Color("#E8B18A"))

	left_leg = _add_cube("LeftLeg",
		Vector3(-0.18, 0.45, 0),
		Vector3(0.25, 0.65, 0.3), Color("#303B55"))

	right_leg = _add_cube("RightLeg",
		Vector3(0.18, 0.45, 0),
		Vector3(0.25, 0.65, 0.3), Color("#303B55"))

func _add_cube(
	part_name: String,
	part_position: Vector3,
	part_size: Vector3,
	color: Color
) -> MeshInstance3D:
	var mesh_instance := MeshInstance3D.new()
	mesh_instance.name = part_name

	var cube := BoxMesh.new()
	cube.size = part_size
	mesh_instance.mesh = cube

	var material := StandardMaterial3D.new()
	material.albedo_color = color
	mesh_instance.material_override = material

	mesh_instance.position = part_position
	character_model.add_child(mesh_instance)

	return mesh_instance

func _create_camera() -> void:
	camera_pivot = Node3D.new()
	camera_pivot.position = Vector3(0, 1.5, 0)
	add_child(camera_pivot)

	camera = Camera3D.new()
	camera.position = Vector3(0, 1.5, 5.5)
	camera.current = true
	camera_pivot.add_child(camera)
	camera.look_at_from_position(
		camera.position,
		Vector3.ZERO,
		Vector3.UP
	)

func set_touch_move(direction: Vector2) -> void:
	touch_move = direction.limit_length(1.0)

func rotate_camera(delta: Vector2) -> void:
	camera_pivot.rotation.y -= delta.x * 0.004
	camera_pitch = clampf(
		camera_pitch - delta.y * 0.004,
		-0.9,
		0.7
	)
	camera_pivot.rotation.x = camera_pitch

func jump() -> void:
	if is_on_floor():
		velocity.y = jump_force

func _physics_process(delta: float) -> void:
	attack_cooldown = maxf(0.0, attack_cooldown - delta)

	if not is_on_floor():
		velocity.y -= gravity * delta

	var direction := Vector3.ZERO
	var input_direction := touch_move

	if input_direction.length() < 0.1:
		input_direction = Input.get_vector(
			"move_left",
			"move_right",
			"move_forward",
			"move_back"
		)

	var forward := -camera_pivot.global_basis.z
	var right := camera_pivot.global_basis.x

	direction = right * input_direction.x
	direction += forward * -input_direction.y
	direction.y = 0
	direction = direction.normalized()

	var speed := move_speed
	if Input.is_action_pressed("sprint"):
		speed = run_speed

	velocity.x = direction.x * speed
	velocity.z = direction.z * speed

	if direction.length() > 0.1:
		character_model.rotation.y = atan2(
			direction.x,
			direction.z
		)

	_update_animation(delta, direction.length() > 0.1)
	move_and_slide()

func _update_animation(delta: float, moving: bool) -> void:
	if moving:
		animation_time += delta * 9.0
		left_leg.rotation.x = sin(animation_time) * 0.5
		right_leg.rotation.x = -sin(animation_time) * 0.5
	else:
		left_leg.rotation.x = 0
		right_leg.rotation.x = 0

func get_terrain() -> Node:
	return get_parent().get_node_or_null("VoxelTerrain")

func get_block_hit() -> Dictionary:
	var from := camera.global_position
	var to := from + (-camera.global_basis.z * reach)

	var query := PhysicsRayQueryParameters3D.create(from, to)
	query.exclude = [self.get_rid()]

	return get_world_3d().direct_space_state.intersect_ray(query)

func break_block() -> void:
	var hit := get_block_hit()
	if hit.is_empty():
		return

	var terrain := get_terrain()
	if terrain == null:
		return

	var local_position: Vector3 = terrain.to_local(hit.position - hit.normal * 0.01)
	var cell := Vector3i(roundi(local_position.x), roundi(local_position.y), roundi(local_position.z))

	terrain.mine_block(cell)

func place_block() -> void:
	var hit := get_block_hit()
	if hit.is_empty():
		return

	var terrain := get_terrain()
	if terrain == null:
		return

	var local_position: Vector3 = terrain.to_local(hit.position + hit.normal * 0.01)
	var cell := Vector3i(roundi(local_position.x), roundi(local_position.y), roundi(local_position.z))

	terrain.place_block(cell, "grass")

func attack() -> void:
	if attack_cooldown > 0:
		return

	attack_cooldown = 0.5

	for enemy in get_tree().get_nodes_in_group("enemies"):
		if enemy is Node3D:
			if global_position.distance_to(enemy.global_position) <= 2.5:
				if enemy.has_method("take_damage"):
					enemy.take_damage(28)

func take_damage(amount: float) -> void:
	health = clampf(health - amount, 0, max_health)
	health_changed.emit(health)
