extends Node3D
class_name Wildlife3D

@export var animal_count: int = 12
@export var spawn_radius: float = 10.0
@export var egg_hatch_seconds: float = 60.0
@export var baby_growth_speed: float = 2.0
@export var animal_speed: float = 1.2

var animals: Array[Node3D] = []
var eggs: Array[Dictionary] = []

var animal_types: Array[String] = [
"deer", "rabbit", "fox", "bear", "wolf",
"sheep", "cow", "pig", "goat", "horse",
"chicken", "duck", "dog", "cat", "butterfly",
"bee", "parrot", "owl", "monkey", "elephant",
"giraffe", "tiger", "dolphin", "turtle", "shark",
"octopus", "fire_dragon", "ice_dragon",
"water_dragon", "lightning_dragon", "unicorn", "phoenix"
]

var animal_colors: Dictionary = {
"deer": Color.SADDLE_BROWN,
"rabbit": Color.LIGHT_GRAY,
"fox": Color.ORANGE_RED,
"bear": Color.SADDLE_BROWN,
"wolf": Color.GRAY,
"sheep": Color.WHITE,
"cow": Color.DARK_GRAY,
"pig": Color.PINK,
"goat": Color.LIGHT_GRAY,
"horse": Color.SADDLE_BROWN,
"chicken": Color.WHITE,
"duck": Color.YELLOW,
"dog": Color.BROWN,
"cat": Color.ORANGE,
"butterfly": Color.HOT_PINK,
"bee": Color.YELLOW,
"parrot": Color.GREEN,
"owl": Color.SADDLE_BROWN,
"monkey": Color.SADDLE_BROWN,
"elephant": Color.GRAY,
"giraffe": Color.YELLOW,
"tiger": Color.ORANGE,
"dolphin": Color.DODGER_BLUE,
"turtle": Color.GREEN,
"shark": Color.SLATE_GRAY,
"octopus": Color.PURPLE,
"fire_dragon": Color.ORANGE_RED,
"ice_dragon": Color.CYAN,
"water_dragon": Color.DODGER_BLUE,
"lightning_dragon": Color.YELLOW,
"unicorn": Color.WHITE,
"phoenix": Color.GOLD
}

func _ready() -> void:
randomize()
spawn_animals()

func spawn_animals() -> void:
for i in range(animal_count):
var kind: String = animal_types.pick_random()
var x: float = randf_range(-spawn_radius, spawn_radius)
var z: float = randf_range(-spawn_radius, spawn_radius)
create_animal(kind, Vector3(x, 1.0, z))

func create_animal(kind: String, location: Vector3) -> Node3D:
var animal := Node3D.new()
animal.name = kind
animal.set_meta("animal_type", kind)
animal.set_meta("is_baby", false)
animal.set_meta("can_breed", true)
animal.set_meta("age", 100.0)
animal.set_meta("ai_state", "wander")
animal.set_meta("ai_timer", randf_range(2.0, 5.0))
animal.set_meta("hunger", 100.0)
animal.set_meta("anim_time", 0.0)
animal.position = location
animal.add_to_group("wildlife")
add_child(animal)

var material := StandardMaterial3D.new()
material.albedo_color = animal_colors.get(kind, Color.WHITE)

var body := MeshInstance3D.new()
var body_mesh := BoxMesh.new()
body_mesh.size = Vector3(0.8, 0.7, 1.1)
body.mesh = body_mesh
body.material_override = material
body.position.y = 0.75
animal.add_child(body)

var head := MeshInstance3D.new()
var head_mesh := BoxMesh.new()
head_mesh.size = Vector3(0.45, 0.45, 0.45)
head.mesh = head_mesh
head.material_override = material
head.position = Vector3(0, 1.05, -0.65)
animal.add_child(head)

var legs: Array[MeshInstance3D] = []

for x in [-0.25, 0.25]:
	for z in [-0.35, 0.35]:
		var leg := MeshInstance3D.new()
		var leg_mesh := BoxMesh.new()
		leg_mesh.size = Vector3(0.18, 0.55, 0.18)
		leg.mesh = leg_mesh
		leg.material_override = material
		leg.position = Vector3(x, 0.3, z)
		animal.add_child(leg)
		legs.append(leg)

var wings: Array[MeshInstance3D] = []

if ["bee", "butterfly", "parrot", "owl", "phoenix"].has(kind):
	for side in [-1, 1]:
		var wing := MeshInstance3D.new()
		var wing_mesh := BoxMesh.new()
		wing_mesh.size = Vector3(0.5, 0.08, 0.35)
		wing.mesh = wing_mesh
		wing.material_override = material
		wing.position = Vector3(side * 0.45, 0.95, 0)
		animal.add_child(wing)
		wings.append(wing)

animal.set_meta("legs", legs)
animal.set_meta("wings", wings)
animal.set_meta("body", body)
animal.set_meta("head", head)

animals.append(animal)
return animal

func create_nest(location: Vector3) -> Node3D:
var nest := Node3D.new()
nest.name = "AnimalNest"
nest.position = location
nest.add_to_group("animal_nests")
add_child(nest)

var nest_mesh := MeshInstance3D.new()
var mesh := CylinderMesh.new()
mesh.top_radius = 0.55
mesh.bottom_radius = 0.7
mesh.height = 0.2
nest_mesh.mesh = mesh

var material := StandardMaterial3D.new()
material.albedo_color = Color.SADDLE_BROWN
nest_mesh.material_override = material
nest.add_child(nest_mesh)

return nest

func get_egg_type(kind: String) -> String:
match kind:
"chicken", "duck", "parrot", "owl":
return "bird_egg"
"turtle":
return "turtle_egg"
"fire_dragon", "ice_dragon", "water_dragon", "lightning_dragon":
return "dragon_egg"
"phoenix":
return "golden_egg"
_:
return ""

func lay_egg(nest: Node3D, egg_type: String = "bird_egg", baby_type: String = "chicken") -> Node3D:
if not is_instance_valid(nest):
return null

var egg := MeshInstance3D.new()
egg.name = "AnimalEgg"

var mesh := SphereMesh.new()
mesh.radius = 0.18
mesh.height = 0.3
egg.mesh = mesh

var material := StandardMaterial3D.new()

match egg_type:
	"golden_egg":
		material.albedo_color = Color.GOLD
	"rainbow_egg":
		material.albedo_color = Color.MAGENTA
	"dragon_egg":
		material.albedo_color = Color.ORANGE_RED
	"turtle_egg":
		material.albedo_color = Color.LIGHT_GRAY
	_:
		material.albedo_color = Color.WHITE

egg.material_override = material
egg.position = Vector3(
	randf_range(-0.2, 0.2),
	0.25,
	randf_range(-0.2, 0.2)
)

nest.add_child(egg)

eggs.append({
	"node": egg,
	"baby_type": baby_type,
	"remaining": egg_hatch_seconds
})

return egg

func hatch_egg(egg: Node3D, baby_type: String) -> Node3D:
if not is_instance_valid(egg):
return null

var location: Vector3 = egg.global_position
egg.queue_free()

var baby := create_animal(baby_type, location)
baby.set_meta("is_baby", true)
baby.set_meta("age", 0.0)
baby.scale = Vector3.ONE * 0.5

return baby

func grow_baby(baby: Node3D, amount: float = 1.0) -> void:
if not is_instance_valid(baby):
return

var age: float = float(baby.get_meta("age", 0.0)) + amount
baby.set_meta("age", age)

var growth: float = clampf(0.5 + age / 200.0, 0.5, 1.0)
baby.scale = Vector3.ONE * growth

if age >= 100.0:
	baby.set_meta("is_baby", false)
	baby.set_meta("can_breed", true)

func breed_animals(parent_a: Node3D, parent_b: Node3D) -> Node3D:
if not is_instance_valid(parent_a) or not is_instance_valid(parent_b):
return null

var kind: String = str(parent_a.get_meta("animal_type", ""))
var other_kind: String = str(parent_b.get_meta("animal_type", ""))

if kind != other_kind:
	return null

if parent_a.get_meta("is_baby", false):
	return null

if parent_b.get_meta("is_baby", false):
	return null

if not parent_a.get_meta("can_breed", false):
	return null

if not parent_b.get_meta("can_breed", false):
	return null

parent_a.set_meta("can_breed", false)
parent_b.set_meta("can_breed", false)

var location: Vector3 = (parent_a.position + parent_b.position) / 2.0
var egg_type: String = get_egg_type(kind)

if egg_type != "":
	var nest := create_nest(location + Vector3(0, 0.1, 0))
	lay_egg(nest, egg_type, kind)
	return nest

var baby := create_animal(kind, location)
baby.set_meta("is_baby", true)
baby.set_meta("age", 0.0)
baby.scale = Vector3.ONE * 0.5

return baby

func find_parent_for_baby(baby: Node3D) -> Node3D:
var kind: String = str(baby.get_meta("animal_type", ""))
var closest: Node3D = null
var closest_distance: float = 100000.0

for animal in animals:
	if not is_instance_valid(animal) or animal == baby:
		continue

	if animal.get_meta("is_baby", false):
		continue

	if str(animal.get_meta("animal_type", "")) != kind:
		continue

	var distance: float = baby.global_position.distance_to(animal.global_position)

	if distance < closest_distance:
		closest_distance = distance
		closest = animal

return closest

func update_animal_ai(animal: Node3D, delta: float) -> void:
var state: String = str(animal.get_meta("ai_state", "wander"))
var timer: float = float(animal.get_meta("ai_timer", 0.0))
timer -= delta
animal.set_meta("ai_timer", timer)

var hunger: float = float(animal.get_meta("hunger", 100.0))
hunger = maxf(0.0, hunger - delta * 0.5)
animal.set_meta("hunger", hunger)

if animal.get_meta("is_baby", false):
	var parent := find_parent_for_baby(animal)

	if is_instance_valid(parent):
		var distance: float = animal.global_position.distance_to(parent.global_position)

		if distance > 2.0:
			var direction: Vector3 = parent.global_position - animal.global_position
			direction.y = 0.0

			if direction.length() > 0.1:
				animal.position += direction.normalized() * animal_speed * 0.7 * delta
				animal.look_at(Vector3(parent.global_position.x, animal.global_position.y, parent.global_position.z))

	return

if timer <= 0.0:
	match state:
		"wander":
			if hunger < 40.0:
				animal.set_meta("ai_state", "eat")
				animal.set_meta("ai_timer", randf_range(3.0, 6.0))
			else:
				animal.set_meta("ai_state", "rest")
				animal.set_meta("ai_timer", randf_range(2.0, 4.0))

		"eat":
			animal.set_meta("hunger", minf(100.0, hunger + 30.0))
			animal.set_meta("ai_state", "wander")
			animal.set_meta("ai_timer", randf_range(3.0, 6.0))

		"rest":
			animal.set_meta("ai_state", "wander")
			animal.set_meta("ai_timer", randf_range(3.0, 6.0))

if str(animal.get_meta("ai_state", "wander")) == "wander":
	var direction := Vector3(
		randf_range(-1.0, 1.0),
		0.0,
		randf_range(-1.0, 1.0)
	).normalized()

	if direction.length() > 0.1:
		animal.position += direction * animal_speed * delta
		animal.look_at(animal.global_position + direction)

func animate_animal(animal: Node3D, delta: float) -> void:
var time: float = float(animal.get_meta("anim_time", 0.0)) + delta
animal.set_meta("anim_time", time)

var state: String = str(animal.get_meta("ai_state", "wander"))
var is_moving: bool = state == "wander"

var legs: Array = animal.get_meta("legs", [])
for i in range(legs.size()):
	var leg: MeshInstance3D = legs[i]
	if is_instance_valid(leg):
		if is_moving:
			leg.rotation.x = sin(time * 8.0 + float(i % 2) * PI) * 0.45
		else:
			leg.rotation.x = lerpf(leg.rotation.x, 0.0, delta * 5.0)

var wings: Array = animal.get_meta("wings", [])
for i in range(wings.size()):
	var wing: MeshInstance3D = wings[i]
	if is_instance_valid(wing):
		var side: float = -1.0 if i == 0 else 1.0
		wing.rotation.z = sin(time * 16.0) * 0.65 * side

var head: MeshInstance3D = animal.get_meta("head")
if is_instance_valid(head):
	if state == "eat":
		head.rotation.x = lerpf(head.rotation.x, 0.5, delta * 3.0)
	else:
		head.rotation.x = lerpf(head.rotation.x, 0.0, delta * 3.0)

var body: MeshInstance3D = animal.get_meta("body")
if is_instance_valid(body):
	body.position.y = 0.75 + sin(time * 5.0) * 0.025

func _process(delta: float) -> void:
for i in range(eggs.size() - 1, -1, -1):
var record: Dictionary = eggs[i]
var egg: Node3D = record["node"]

	if not is_instance_valid(egg):
		eggs.remove_at(i)
		continue

	record["remaining"] = float(record["remaining"]) - delta
	eggs[i] = record

	if float(record["remaining"]) <= 0.0:
		hatch_egg(egg, str(record["baby_type"]))
		eggs.remove_at(i)

for i in range(animals.size() - 1, -1, -1):
	var animal: Node3D = animals[i]

	if not is_instance_valid(animal):
		animals.remove_at(i)
		continue

	if animal.get_meta("is_baby", false):
		grow_baby(animal, delta * baby_growth_speed)

	update_animal_ai(animal, delta)
	animate_animal(animal, delta)
