extends Control

var menu_items := [
	"PLAY",
	"CREATE WORLD",
	"SERVERS",
	"FRIENDS",
	"SETTINGS",
	"HOW TO PLAY",
	"EXIT"
]

var title_label: Label
var message_label: Label

func _ready() -> void:
	_build_menu()

func _build_menu() -> void:
	var background := ColorRect.new()
	background.color = Color(0.12, 0.28, 0.20)
	background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(background)

	var title := Label.new()
	title.text = "BLOCK WORLD SURVIVAL"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.add_theme_font_size_override("font_size", 38)
	title.anchor_left = 0.05
	title.anchor_right = 0.95
	title.anchor_top = 0.10
	title.anchor_bottom = 0.22
	add_child(title)
	title_label = title

	var buttons_box := VBoxContainer.new()
	buttons_box.anchor_left = 0.25
	buttons_box.anchor_right = 0.75
	buttons_box.anchor_top = 0.30
	buttons_box.anchor_bottom = 0.85
	buttons_box.add_theme_constant_override("separation", 10)
	add_child(buttons_box)

	for item in menu_items:
		var button := Button.new()
		button.text = item
		button.custom_minimum_size = Vector2(0, 52)
		button.add_theme_font_size_override("font_size", 20)
		button.pressed.connect(_on_menu_pressed.bind(item))
		buttons_box.add_child(button)

	message_label = Label.new()
	message_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	message_label.anchor_left = 0.1
	message_label.anchor_right = 0.9
	message_label.anchor_top = 0.88
	message_label.anchor_bottom = 0.98
	message_label.add_theme_font_size_override("font_size", 16)
	add_child(message_label)

func _on_menu_pressed(item: String) -> void:
	match item:
		"PLAY":
			get_tree().change_scene_to_file("res://scenes/Main3D.tscn")
		"CREATE WORLD":
			message_label.text = "CREATE WORLD - Coming Soon"
		"SERVERS":
			message_label.text = "SERVERS - Coming Soon"
		"FRIENDS":
			message_label.text = "FRIENDS - Coming Soon"
		"SETTINGS":
			message_label.text = "SETTINGS - Coming Soon"
		"HOW TO PLAY":
			message_label.text = "Move: Joystick | Jump: Button | Break: Hold"
		"EXIT":
			get_tree().quit()
