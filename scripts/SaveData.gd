extends Node

var world_settings: Dictionary = {}

var saved_worlds: Array[Dictionary] = []

func save_world_settings(settings: Dictionary) -> void:
	world_settings = settings.duplicate(true)

func get_world_settings() -> Dictionary:
	return world_settings.duplicate(true)

func save_world_to_list() -> void:
	if world_settings.is_empty():
		return

	saved_worlds.append(world_settings.duplicate(true))

func get_saved_worlds() -> Array[Dictionary]:
	return saved_worlds.duplicate(true)

func clear_world_settings() -> void:
	world_settings.clear()
