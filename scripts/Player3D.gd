[gd_scene load_steps=7 format=3]

[ext_resource type="Script" path="res://scripts/VoxelTerrain3D.gd" id="1_terrain"]
[ext_resource type="Script" path="res://scripts/Player3D.gd" id="2_player"]
[ext_resource type="Script" path="res://scripts/MobileControls3D.gd" id="3_controls"]
[ext_resource type="Script" path="res://scripts/Main3D.gd" id="4_main"]
[ext_resource type="Script" path="res://scripts/Enemy3D.gd" id="5_enemy"]

[sub_resource type="Environment" id="Environment_world"]
background_mode = 1
background_color = Color(0.4, 0.7, 1, 1)
ambient_light_source = 3
ambient_light_color = Color(1, 1, 1, 1)

[node name="BlockWorld3D" type="Node3D"]
script = ExtResource("4_main")

[node name="WorldEnvironment" type="WorldEnvironment" parent="."]
environment = SubResource("Environment_world")

[node name="DirectionalLight3D" type="DirectionalLight3D" parent="."]
rotation_degrees = Vector3(-55, -30, 0)
shadow_enabled = true

[node name="VoxelTerrain" type="Node3D" parent="."]
script = ExtResource("1_terrain")

[node name="Player" type="CharacterBody3D" parent="."]
position = Vector3(0, 8, 0)
script = ExtResource("2_player")

[node name="Enemy" type="CharacterBody3D" parent="."]
position = Vector3(5, 8, 5)
script = ExtResource("5_enemy")

[node name="MobileControls3D" type="CanvasLayer" parent="."]
script = ExtResource("3_controls")
