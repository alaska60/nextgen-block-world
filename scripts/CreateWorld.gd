extends Control

var world_name_input: LineEdit
var mode_option: OptionButton
var difficulty_option: OptionButton
var world_type_option: OptionButton
var message_label: Label

func _ready() -> void:
	_build_screen()

func _build_screen() -> void:
	var background := ColorRect.new()
	background.color = Color("#172E38")
	background.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	add_child(background)

	var title := Label.new()
	title.text = "CREATE YOUR WORLD"
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.anchor_left = 0.1
	title.anchor_right = 0.9
	title.anchor_top = 0.05
	title.anchor_bottom = 0.15
	title.add_theme_font_size_override("font_size", 34)
	title.add_theme_color_override("font_color", Color("#FFE58A"))
	add_child(title)

	var panel := VBoxContainer.new()
	panel.anchor_left = 0.15
	panel.anchor_right = 0.85
	panel.anchor_top = 0.20
	panel.anchor_bottom = 0.85
	panel.add_theme_constant_override("separation", 12)
	add_child(panel)

	_add_label(panel, "WORLD NAME")

	world_name_input = LineEdit.new()
	world_name_input.placeholder_text = "Enter your world name"
	world_name_input.custom_minimum_size.y = 48
	panel.add_child(world_name_input)

	_add_label(panel, "GAME MODE")

	mode_option = OptionButton.new()
	mode_option.add_item("Survival")
	mode_option.add_item("Creative")
	mode_option.add_item("Adventure")
	mode_option.custom_minimum_size.y = 48
	panel.add_child(mode_option)

	_add_label(panel, "DIFFICULTY")

	difficulty_option = OptionButton.new()
	difficulty_option.add_item("Peaceful")
	difficulty_option.add_item("Easy")
	difficulty_option.add_item("Normal")
	difficulty_option.add_item("Hard")
	difficulty_option.select(2)
	difficulty_option.custom_minimum_size.y = 48
	panel.add_child(difficulty_option)

	_add_label(panel, "WORLD TYPE")

	world_type_option = OptionButton.new()
	world_type_option.add_item("Normal World")
	world_type_option.add_item("Superflat")
	world_type_option.add_item("Rainbow World")
	world_type_option.add_item("Sky Kingdom")
	world_type_option.add_item("Underwater World")
	world_type_option.custom_minimum_size.y = 48
	panel.add_child(world_type_option)

	var create_button := Button.new()
	create_button.text = "CREATE WORLD"
	create_button.custom_minimum_size.y = 55
	create_button.pressed.connect(_create_world)
	panel.add_child(create_button)

	var back_button := Button.new()
	back_button.text = "BACK TO MENU"
	back_button.custom_minimum_size.y = 48
	back_button.pressed.connect(_back_to_menu)
	panel.add_child(back_button)

	message_label = Label.new()
	message_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	message_label.add_theme_color_override("font_color", Color.WHITE)
	panel.add_child(message_label)

func _add_label(parent: VBoxContainer, text: String) -> void:
	var label := Label.new()
	label.text = text
	label.add_theme_font_size_override("font_size", 17)
	label.add_theme_color_override("font_color", Color("#FFE58A"))
	parent.add_child(label)

func _create_world() -> void:
	var world_name := world_name_input.text.strip_edges()

	if world_name.is_empty():
		message_label.text = "Please enter a world name."
		return

	var settings := {
		"name": world_name,
		"mode": mode_option.get_item_text(mode_option.selected),
		"difficulty": difficulty_option.get_item_text(difficulty_option.selected),
		"type": world_type_option.get_item_text(world_type_option.selected)
	}

	SaveData.world_settings = settings
	message_label.text = "World settings saved!"

func _back_to_menu() -> void:
	get_tree().change_scene_to_file("res://scenes/MainMenu.tscn")
