extends CanvasLayer

@onready var status_label: Label = $StatusLabel

func update_status(hp: int, max_hp: int, gems: int) -> void:
	status_label.text = "Block World Survival | HP: %d/%d | Emerald Gems: %d/10" % [hp, max_hp, gems]
