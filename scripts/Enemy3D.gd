extends CharacterBody3D
class_name BlockWorldEnemy3D

@export var move_speed: float = 2.5
@export var max_health: int = 60
@export var attack_damage: int = 10
@export var attack_range: float = 1.5

var health: int = 60
var player: Node3D
var attack_timer: float = 0.0

func _ready() -> void:
health = max_health
add_to_group("enemies")
_create_enemy()

func _create_enemy() -> void:
var collision := CollisionShape3D.new()
var shape := CapsuleShape3D.new()
shape.radius = 0.45
shape.height = 1.8
collision.shape = shape
collision.position.y = 0.9
add_child(collision)

var body := MeshInstance3D.new()
var mesh := CapsuleMesh.new()
mesh.radius = 0.45
mesh.height = 1.8
body.mesh = mesh
body.position.y = 0.9

var material := StandardMaterial3D.new()
material.albedo_color = Color("#8B2929")
body.material_override = material
add_child(body)

func _physics_process(delta: float) -> void:
attack_timer = maxf(0.0, attack_timer - delta)

if player == null:
	player = get_tree().get_first_node_in_group("player") as Node3D

if player == null:
	return

var distance := global_position.distance_to(player.global_position)
var direction := player.global_position - global_position
direction.y = 0.0

if distance > attack_range and distance < 15.0:
	direction = direction.normalized()
	velocity.x = direction.x * move_speed
	velocity.z = direction.z * move_speed
	rotation.y = atan2(-direction.x, -direction.z)
else:
	velocity.x = 0.0
	velocity.z = 0.0

if not is_on_floor():
	velocity.y -= 15.0 * delta

move_and_slide()

if distance <= attack_range and attack_timer <= 0.0:
	if player.has_method("take_damage"):
		player.take_damage(attack_damage)
	attack_timer = 1.5

func take_damage(amount: int) -> void:
health = maxi(0, health - amount)

if health <= 0:
	queue_free()
