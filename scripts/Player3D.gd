
extends CharacterBody3D
class_name BlockSurvivorPlayer3D

@export var move_speed: float = 5.0
@export var run_speed: float = 8.0
@export var jump_velocity: float = 5.5
@export var mouse_sensitivity: float = 0.003

var touch_move: Vector2 = Vector2.ZERO
var gravity: float = 15.0
var camera_pitch: float = 0.0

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
	camera.look_at_from_position(
		camera.position,
		Vector3.ZERO,
		Vector3.UP
	)

func _physics_process(delta: float) -> void:
	if not is_on_floor():
		velocity.y -= gravity * delta

	var direction := Input.get_vector(
		"ui_left", "ui_right", "ui_up", "ui_down"
	)

	if touch_move.length() > 0.05:
		direction = touch_move.normalized()

	var speed := move_speed
	if Input.is_key_pressed(KEY_SHIFT):
		speed = run_speed

	var forward := -camera.global_basis.z
	var right := camera.global_basis.x
	forward.y = 0
	right.y = 0
	forward = forward.normalized()
	right = right.normalized()

	var movement := (right * direction.x) + (forward * -direction.y)

	velocity.x = movement.x * speed
	velocity.z = movement.z * speed

	if movement.length() > 0.1:
		rotation.y = lerp_angle(
			rotation.y,
			atan2(-movement.x, -movement.z),
			delta * 10.0
		)

	if Input.is_action_just_pressed("ui_accept") and is_on_floor():
		velocity.y = jump_velocity

	move_and_slide()

func set_touch_move(value: Vector2) -> void:
	touch_move = value

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventScreenDrag:
		camera_pivot.rotate_y(-event.relative.x * mouse_sensitivity)
		camera_pitch -= event.relative.y * mouse_sensitivity
	elif event is InputEventMouseMotion and Input.is_mouse_button_pressed(MOUSE_BUTTON_RIGHT):
		camera_pivot.rotate_y(-event.relative.x * mouse_sensitivity)
		camera_pitch -= event.relative.y * mouse_sensitivity

	camera_pitch = clamp(camera_pitch, -1.0, 1.0)
	camera_pivot.rotation.x = camera_pitch
