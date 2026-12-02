extends Node
class_name SurvivalInventory

var counts: Dictionary = {
	"grass": 0,
	"dirt": 0,
	"stone": 0,
	"wood": 0,
	"emerald_gems": 0
}

signal inventory_changed(counts: Dictionary)

func add_block(block_type: int) -> void:
	match block_type:
		0: counts["grass"] += 1
		1: counts["dirt"] += 1
		2: counts["stone"] += 1
		3: counts["wood"] += 1
		5: counts["emerald_gems"] += 1
	emit_signal("inventory_changed", counts)
