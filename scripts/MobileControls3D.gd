extends CanvasLayer
class_name MobileControls3D

signal move_changed(direction: Vector2)
signal jump_pressed
signal attack_pressed
signal break_pressed
signal place_pressed

var joystick_active := false
var joystick_center := Vector2.ZERO
var joystick_direction := Vector2.ZERO
var joystick_radius := 65.0

var look_touch_id := -1
var look_sensitivity := 0.004

func _ready() -> void:
	_build_controls()

func _build_controls() -> void:
	var root := Control.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	root.mouse_filter = Control.MOUSE_FILTER_IGNORE
	add_child(root)

	var joystick := _make_button("MOVE", Vector2(115, -125), Vector2(110, 110))
	joystick.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	joystick.gui_input.connect(_on_joystick_input)

	var jump := _make_button("JUMP", Vector2(-105, -105), Vector2(85, 85))
	jump.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	jump.pressed.connect(func(): jump_pressed.emit())

	var attack := _make_button("ATTACK", Vector2(-205, -205), Vector2(85, 85))
	attack.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	attack.pressed.connect(func(): attack_pressed.emit())

	var break_btn := _make_button("BREAK", Vector2(-310, -120), Vector2(85, 85))
	break_btn.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	break_btn.pressed.connect(func(): break_pressed.emit())

	var place_btn := _make_button("PLACE", Vector2(-310, -220), Vector2(85, 85))
	place_btn.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	place_btn.pressed.connect(func(): place_pressed.emit())

func _make_button(label_text: String, offset: Vector2, size: Vector2) -> Button:
	var button := Button.new()
	button.text = label_text
	button.size = size
	button.position = offset
	button.add_theme_font_size_override("font_size", 16)
	add_child(button)
	return button

func _on_joystick_input(event: InputEvent) -> void:
	if event is InputEventScreenTouch:
		joystick_active = event.pressed
		if not joystick_active:
			joystick_direction = Vector2.ZERO
			move_changed.emit(Vector2.ZERO)

	if event is InputEventScreenDrag and joystick_active:
		var center := Vector2(115, get_viewport().get_visible_rect().size.y - 125)
		var delta := event.position - center
		joystick_direction = delta.limit_length(joystick_radius) / joystick_radius
		move_changed.emit(joystick_direction)

func get_move_direction() -> Vector2:
	return joystick_direction
