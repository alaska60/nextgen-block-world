extends CanvasLayer
class_name MobileControls3D

signal move_changed(direction: Vector2)
signal look_changed(relative: Vector2)
signal jump_pressed
signal attack_pressed
signal break_pressed
signal place_pressed

var joystick_active := false
var joystick_touch_id := -1
var look_touch_id := -1
var joystick_direction := Vector2.ZERO
var joystick_radius := 65.0

func _ready() -> void:
	_build_controls()

func _build_controls() -> void:
	var root := Control.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	root.mouse_filter = Control.MOUSE_FILTER_IGNORE
	add_child(root)

	var move_label := Label.new()
	move_label.text = "MOVE"
	move_label.position = Vector2(65, -155)
	move_label.set_anchors_preset(Control.PRESET_BOTTOM_LEFT)
	move_label.add_theme_font_size_override("font_size", 20)
	root.add_child(move_label)

	_add_button(root, "JUMP", -105, -105, jump_pressed)
	_add_button(root, "ATTACK", -205, -205, attack_pressed)
	_add_button(root, "BREAK", -310, -120, break_pressed)
	_add_button(root, "PLACE", -310, -220, place_pressed)

func _add_button(
	root: Control,
	label_text: String,
	left_offset: float,
	top_offset: float,
	action_signal: Signal
) -> void:
	var button := Button.new()
	button.text = label_text
	button.set_anchors_preset(Control.PRESET_BOTTOM_RIGHT)
	button.offset_left = left_offset
	button.offset_right = left_offset + 85
	button.offset_top = top_offset
	button.offset_bottom = top_offset + 85
	button.add_theme_font_size_override("font_size", 16)
	root.add_child(button)
	button.pressed.connect(func(): action_signal.emit())

func _input(event: InputEvent) -> void:
	var screen_width := get_viewport().get_visible_rect().size.x

	if event is InputEventScreenTouch:
		if event.pressed:
			if event.position.x < screen_width * 0.4 and joystick_touch_id == -1:
				joystick_touch_id = event.index
				joystick_active = true
				_update_joystick(event.position)
			elif event.position.x > screen_width * 0.45 and look_touch_id == -1:
				look_touch_id = event.index
		else:
			if event.index == joystick_touch_id:
				joystick_touch_id = -1
				joystick_active = false
				joystick_direction = Vector2.ZERO
				move_changed.emit(Vector2.ZERO)

			if event.index == look_touch_id:
				look_touch_id = -1

	elif event is InputEventScreenDrag:
		if event.index == joystick_touch_id:
			_update_joystick(event.position)
		elif event.index == look_touch_id:
			look_changed.emit(event.relative)

func _update_joystick(position: Vector2) -> void:
	var screen_size := get_viewport().get_visible_rect().size
	var center := Vector2(125, screen_size.y - 125)
	var delta := position - center
	joystick_direction = delta.limit_length(joystick_radius) / joystick_radius
	move_changed.emit(joystick_direction)

func get_move_direction() -> Vector2:
	return joystick_direction
