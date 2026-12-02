extends CharacterBody2D
class_name NightCreeperAI

@export var max_hp: int = 70
@export var move_speed: float = 112.0
@export var attack_damage: int = 16

var hp: int = max_hp
var cooldown: float = 0.0

func _ready() -> void:
	add_to_group("enemies")
	hp = max_hp

func _physics_process(delta: float) -> void:
	cooldown = max(0.0, cooldown - delta)
	var player := get_tree().get_first_node_in_group("player") as Node2D
	if not player:
		return
	var dist := global_position.distance_to(player.global_position)
	if dist < 380.0:
		velocity = (player.global_position - global_position).normalized() * move_speed
		if dist < 50.0 and cooldown <= 0.0:
			cooldown = 1.2
			if player.has_method("take_damage"):
				player.take_damage(attack_damage)
		move_and_slide()

func take_damage(amount: int) -> void:
	hp -= amount
	if hp <= 0:
		queue_free()
