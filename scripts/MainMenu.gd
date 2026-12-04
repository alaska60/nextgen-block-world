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

var message_label: Label

func _ready() -> void:
	_build_menu()

func _build_menu() -> void:
	# Background
	var background := ColorRect.new()
	background.color = Color("#172E38")
	background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(background)

	# Decorative landscape colors
	var landscape := ColorRect.new()
	landscape.color = Color("#315C43")
	landscape.anchor_top = 0.65
	landscape.anchor_bottom = 1.0
	landscape.anchor_right = 1.0
	add_child(landscape)

	# Game title
	var title := Label.new()
	title.text = "BLOCK WORLD SURVIVAL"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.anchor_left = 0.05
	title.anchor_right = 0.95
	title.anchor_top = 0.08
	title.anchor_bottom = 0.20
	title.add_theme_font_size_override("font_size", 38)
	title.add_theme_color_override("font_color", Color("#FFE58A"))
	add_child(title)

	# Subtitle
	var subtitle := Label.new()
	subtitle.text = "EXPLORE • BUILD • SURVIVE"
	subtitle.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	subtitle.anchor_left = 0.05
	subtitle.anchor_right = 0.95
	subtitle.anchor_top = 0.20
	subtitle.anchor_bottom = 0.26
	subtitle.add_theme_font_size_override("font_size", 18)
	subtitle.add_theme_color_override("font_color", Color.WHITE)
	add_child(subtitle)

	# Menu buttons
	var buttons_box := VBoxContainer.new()
	buttons_box.anchor_left = 0.25
	buttons_box.anchor_right = 0.75
	buttons_box.anchor_top = 0.30
	buttons_box.anchor_bottom = 0.87
	buttons_box.add_theme_constant_override("separation", 9)
	add_child(buttons_box)

	for item in menu_items:
		var button := Button.new()
		button.text = item
		button.custom_minimum_size = Vector2(0, 48)
		button.add_theme_font_size_override("font_size", 19)
		button.pressed.connect(_on_menu_pressed.bind(item))
		buttons_box.add_child(button)

	# Message
	message_label = Label.new()
	message_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	message_label.anchor_left = 0.05
	message_label.anchor_right = 0.95
	message_label.anchor_top = 0.90
	message_label.anchor_bottom = 0.98
	message_label.add_theme_font_size_override("font_size", 15)
	message_label.add_theme_color_override("font_color", Color.WHITE)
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
			message_label.text = "Move: Joystick | Jump: Tap | Break: Hold | Place: Tap"

		"EXIT":
			get_tree().quit()
