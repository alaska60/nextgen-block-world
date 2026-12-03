extends Node3D

@onready var player: BlockSurvivorPlayer3D = $Player
@onready var controls: MobileControls3D = $MobileControls3D

func _ready() -> void:
controls.move_changed.connect(player.set_touch_move)
controls.look_changed.connect(player.rotate_camera)
controls.jump_pressed.connect(player.jump)
controls.attack_pressed.connect(player.attack)
controls.break_pressed.connect(player.break_block)
controls.place_pressed.connect(player.place_block)
