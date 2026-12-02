extends CharacterBody2D
class_name BlockSurvivorPlayer

@export var move_speed: float = 230.0
@export var max_hp: int = 120
@export var attack_damage: int = 28

var hp: int = max_hp
var touch_move: Vector2 = Vector2.ZERO
var action_cooldown: float = 0.0

signal stats_updated(hp: int, max_hp: int)
signal defeated()

func _ready() -> void:
	hp = max_hp
	emit_signal("stats_updated", hp, max_hp)

func _physics_process(delta: float) -> void:
	action_cooldown = max(0.0, action_cooldown - delta)
	var dir := Input.get_vector("ui_left", "ui_right", "ui_up", "ui_down")
	if touch_move.length() > 0.05:
		dir = touch_move.normalized()
	velocity = dir * move_speed
	move_and_slide()

func set_touch_move(vec: Vector2) -> void:
	touch_move = vec

func strike_or_mine() -> void:
	if action_cooldown > 0.0:
		return
	action_cooldown = 0.3
	for enemy in get_tree().get_nodes_in_group("enemies"):
		if global_position.distance_to(enemy.global_position) <= 92.0 and enemy.has_method("take_damage"):
			enemy.take_damage(attack_damage)
	var terrain := get_parent() as VoxelTerrainGenerator
	if terrain:
		var mined := terrain.mine_block_at(global_position)
		if mined >= 0:
			var inv := get_node_or_null("../InventoryManager")
			if inv and inv.has_method("add_block"):
				inv.add_block(mined)

func take_damage(dmg: int) -> void:
	hp = max(0, hp - dmg)
	emit_signal("stats_updated", hp, max_hp)
	if hp <= 0:
		emit_signal("defeated")
