extends Node3D
class_name Wildlife3D

@export var animal_count: int = 12
@export var spawn_radius: float = 10.0
@export var egg_hatch_seconds: float = 60.0
@export var baby_growth_speed: float = 2.0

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
body.position.y = 0.55
animal.add_child(body)

var head := MeshInstance3D.new()
var head_mesh := BoxMesh.new()
head_mesh.size = Vector3(0.45, 0.45, 0.45)
head.mesh = head_mesh
head.material_override = material
head.position = Vector3(0, 0.85, -0.65)
animal.add_child(head)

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

	if randf() < delta * 0.2:
		animal.rotate_y(randf_range(-0.5, 0.5))
		animal.position.x += randf_range(-0.3, 0.3)
		animal.position.z += randf_range(-0.3, 0.3)
