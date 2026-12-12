package com.nextgen.blockworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.collision.BoundingBox;
import com.badlogic.gdx.math.collision.Ray;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;

public class MainGame extends ApplicationAdapter {

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;

    private ShapeRenderer shapes;
    private SpriteBatch spriteBatch;
    private BitmapFont font;

    private final Array<ModelInstance> instances = new Array<>();
    private final Array<Model> models = new Array<>();

    private final Map<String, Model> modelCache = new HashMap<>();

    private final ModelBuilder builder = new ModelBuilder();

    private final Vector3 rayHit = new Vector3();
    private final Vector3 faceNormal = new Vector3();
    private final Vector3 movement = new Vector3();
    private final BoundingBox bounds = new BoundingBox();

    private float yaw;
    private float pitch;

    private float verticalVelocity;
    private boolean grounded = true;
    private boolean sprinting;

    private float joystickX;
    private float joystickY;

    private int joystickPointer = -1;
    private int lookPointer = -1;
    private int sprintPointer = -1;
    private int breakPointer = -1;

    private float lookLastX;
    private float lookLastY;

    private float breakStartX;
    private float breakStartY;
    private float breakTimer;

    private float joystickCenterX;
    private float joystickCenterY;
    private float joystickRadius = 65f;

    private float baseY;
    private boolean inventoryOpen;

    private int selectedSlot;

    private final String[] hotbarItems = {
            "Grass", "Dirt", "Stone", "Wood", "Flower"
    };

    private final int[] itemCounts = {
            64, 64, 64, 32, 32
    };

    private static final float PLAYER_EYE_HEIGHT = 2.1f;
    private static final float WALK_SPEED = 4f;
    private static final float SPRINT_SPEED = 7f;
    private static final float JUMP_SPEED = 6.5f;
    private static final float GRAVITY = 18f;
    private static final float MAX_REACH = 7f;

    private static final long ATTRIBUTES =
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal;

    @Override
    public void create() {

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

        modelBatch = new ModelBatch();

        camera = new PerspectiveCamera(
                67,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        camera.position.set(8f, PLAYER_EYE_HEIGHT, 10f);

        Vector3 direction =
                new Vector3(-8f, 6f, -10f).nor();

        yaw = (float) Math.toDegrees(
                Math.atan2(direction.x, -direction.z)
        );

        pitch = (float) Math.toDegrees(
                Math.asin(direction.y)
        );

        camera.near = 0.1f;
        camera.far = 150f;

        updateCameraDirection();
        camera.update();

        environment = new Environment();

        environment.set(ColorAttribute.createAmbient(
                new Color(0.48f, 0.48f, 0.48f, 1f)
        ));

        environment.add(new DirectionalLight().set(
                0.85f, 0.82f, 0.78f,
                -0.5f, -1f, -0.35f
        ));

        shapes = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();

        font.getData().setScale(1.05f);

        createGround();
        createCherryBlossomTree();
        createHuman();

        Gdx.input.setInputProcessor(new InputAdapter() {

            @Override
            public boolean touchDown(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
            ) {

                float x = screenX;
                float y = Gdx.graphics.getHeight() - screenY;

                if (inventoryOpen) {
                    inventoryOpen = false;
                    return true;
                }

                if (insideButton(
                        x, y, inventoryX(), inventoryY(), 38f
                )) {
                    inventoryOpen = true;
                    return true;
                }

                if (insideButton(
                        x, y, jumpX(), jumpY(), 45f
                )) {
                    jump();
                    return true;
                }

                if (insideButton(
                        x, y, sprintX(), sprintY(), 42f
                )) {
                    sprintPointer = pointer;
                    sprinting = true;
                    return true;
                }

                if (insideButton(
                        x, y, placeX(), placeY(), 44f
                )) {
                    placeBlock();
                    return true;
                }

                if (insideHotbar(x, y)) {
                    selectHotbar(x);
                    return true;
                }

                if (x < Gdx.graphics.getWidth() * 0.42f &&
                        distance(
                                x, y,
                                joystickCenterX,
                                joystickCenterY
                        ) < 110f) {

                    joystickPointer = pointer;
                    updateJoystick(x, y);
                    return true;
                }

                if (x >= Gdx.graphics.getWidth() * 0.45f) {

                    lookPointer = pointer;
                    breakPointer = pointer;

                    lookLastX = x;
                    lookLastY = y;

                    breakStartX = x;
                    breakStartY = y;

                    breakTimer = 0f;
                    return true;
                }

                return true;
            }

            @Override
            public boolean touchDragged(
                    int screenX,
                    int screenY,
                    int pointer
            ) {

                float x = screenX;
                float y = Gdx.graphics.getHeight() - screenY;

                if (pointer == joystickPointer) {
                    updateJoystick(x, y);
                    return true;
                }

                if (pointer == lookPointer) {

                    float dx = x - lookLastX;
                    float dy = y - lookLastY;

                    float totalMove = distance(
                            x, y,
                            breakStartX,
                            breakStartY
                    );

                    if (totalMove > 9f) {
                        breakPointer = -1;
                    }

                    yaw += dx * 0.22f;
                    pitch += dy * 0.22f;

                    pitch = MathUtils.clamp(
                            pitch, -80f, 80f
                    );

                    lookLastX = x;
                    lookLastY = y;

                    updateCameraDirection();
                    return true;
                }

                return true;
            }

            @Override
            public boolean touchUp(
                    int screenX,
                    int screenY,
                    int pointer,
                    int button
            ) {

                if (pointer == joystickPointer) {
                    joystickPointer = -1;
                    joystickX = 0f;
                    joystickY = 0f;
                }

                if (pointer == lookPointer) {
                    lookPointer = -1;
                }

                if (pointer == sprintPointer) {
                    sprintPointer = -1;
                    sprinting = false;
                }

                if (pointer == breakPointer) {
                    breakPointer = -1;
                    breakTimer = 0f;
                }

                return true;
            }
        });

        updateLayout();
    }

    private float distance(
            float x1, float y1,
            float x2, float y2
    ) {

        float dx = x1 - x2;
        float dy = y1 - y2;

        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    private boolean insideButton(
            float x, float y,
            float cx, float cy,
            float radius
    ) {
        return distance(x, y, cx, cy) <= radius;
    }

    private void updateLayout() {

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        joystickCenterX = Math.max(90f, width * 0.17f);
        joystickCenterY = Math.max(90f, height * 0.18f);

        baseY = Math.max(95f, height * 0.18f);
    }

    private float jumpX() {
        return Gdx.graphics.getWidth() - 75f;
    }

    private float jumpY() {
        return baseY + 75f;
    }

    private float sprintX() {
        return Gdx.graphics.getWidth() - 165f;
    }

    private float sprintY() {
        return baseY;
    }

    private float placeX() {
        return Gdx.graphics.getWidth() - 75f;
    }

    private float placeY() {
        return Math.max(48f, baseY - 65f);
    }

    private float inventoryX() {
        return Gdx.graphics.getWidth() - 55f;
    }

    private float inventoryY() {
        return Gdx.graphics.getHeight() - 55f;
    }

    private void updateJoystick(float x, float y) {

        float dx = x - joystickCenterX;
        float dy = y - joystickCenterY;

        float length = (float) Math.sqrt(dx * dx + dy * dy);

        if (length > joystickRadius) {
            dx = dx / length * joystickRadius;
            dy = dy / length * joystickRadius;
        }

        joystickX = dx / joystickRadius;
        joystickY = dy / joystickRadius;
    }

    private void jump() {

        if (grounded) {
            verticalVelocity = JUMP_SPEED;
            grounded = false;
        }
    }

    private void updateCameraDirection() {

        float yawRad = MathUtils.degreesToRadians * yaw;
        float pitchRad = MathUtils.degreesToRadians * pitch;

        camera.direction.set(
                (float) Math.sin(yawRad) *
                        (float) Math.cos(pitchRad),

                (float) Math.sin(pitchRad),

                -(float) Math.cos(yawRad) *
                        (float) Math.cos(pitchRad)
        ).nor();

        camera.up.set(Vector3.Y);
    }

    private void updatePlayer(float delta) {

        delta = Math.min(delta, 0.05f);

        float speed = sprinting ? SPRINT_SPEED : WALK_SPEED;

        float forward = joystickY;
        float sideways = joystickX;

        float yawRad = MathUtils.degreesToRadians * yaw;

        movement.set(
                (float) Math.sin(yawRad) * forward +
                        (float) Math.cos(yawRad) * sideways,

                0f,

                -(float) Math.cos(yawRad) * forward +
                        (float) Math.sin(yawRad) * sideways
        );

        if (movement.len2() > 1f) {
            movement.nor();
        }

        camera.position.x += movement.x * speed * delta;
        camera.position.z += movement.z * speed * delta;

        verticalVelocity -= GRAVITY * delta;
        camera.position.y += verticalVelocity * delta;

        if (camera.position.y <= PLAYER_EYE_HEIGHT) {

            camera.position.y = PLAYER_EYE_HEIGHT;
            verticalVelocity = 0f;
            grounded = true;
        }

        updateCameraDirection();
        camera.update();
    }

    // GROUND

    private void createGround() {

        addBox(
                0, 0, 0,
                32, 1, 32,
                new Color(0.30f, 0.42f, 0.23f, 1f)
        );

        addBox(
                0, -1, 0,
                32, 1, 32,
                new Color(0.35f, 0.24f, 0.15f, 1f)
        );

        addBox(
                0, -2, 0,
                32, 1, 32,
                new Color(0.24f, 0.16f, 0.11f, 1f)
        );
    }

    // REUSABLE BLOCK

    private void addBox(
            float x, float y, float z,
            float width, float height, float depth,
            Color color
    ) {

        String key = "box_" + color.toString() + "_" +
                width + "_" + height + "_" + depth;

        Model model = modelCache.get(key);

        if (model == null) {

            Material material = new Material(
                    ColorAttribute.createDiffuse(color)
            );

            model = builder.createBox(
                    width, height, depth,
                    material,
                    ATTRIBUTES
            );

            modelCache.put(key, model);
            models.add(model);
        }

        ModelInstance instance = new ModelInstance(model);
        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // CHERRY BLOSSOM TREE

    private void createCherryBlossomTree() {

        Color trunkColor =
                new Color(0.30f, 0.16f, 0.09f, 1f);

        Color branchColor =
                new Color(0.38f, 0.21f, 0.12f, 1f);

        Color rootColor =
                new Color(0.26f, 0.13f, 0.07f, 1f);

        // MAIN TRUNK

        addCylinderBetween(
                new Vector3(0f, 0f, 0f),
                new Vector3(0f, 3f, 0f),
                0.85f, 0.58f, trunkColor
        );

        addCylinderBetween(
                new Vector3(0f, 3f, 0f),
                new Vector3(0.15f, 5.5f, 0f),
                0.58f, 0.40f, trunkColor
        );

        addCylinderBetween(
                new Vector3(0.15f, 5.5f, 0f),
                new Vector3(0.35f, 7.5f, 0f),
                0.40f, 0.22f, branchColor
        );

        // ROOTS

        addCylinderBetween(
                new Vector3(0f, 0.45f, 0f),
                new Vector3(-2.2f, 0.10f, 0.4f),
                0.32f, 0.10f, rootColor
        );

        addCylinderBetween(
                new Vector3(0f, 0.45f, 0f),
                new Vector3(2.1f, 0.10f, -0.5f),
                0.30f, 0.09f, rootColor
        );

        addCylinderBetween(
                new Vector3(0f, 0.45f, 0f),
                new Vector3(0.5f, 0.10f, 2.2f),
                0.30f, 0.09f, rootColor
        );

        addCylinderBetween(
                new Vector3(0f, 0.45f, 0f),
                new Vector3(-0.5f, 0.10f, -2.1f),
                0.30f, 0.09f, rootColor
        );

        // MAIN BRANCHES

        addCylinderBetween(
                new Vector3(0.10f, 4.8f, 0f),
                new Vector3(-3.5f, 7.5f, 0.5f),
                0.28f, 0.12f, branchColor
        );

        addCylinderBetween(
                new Vector3(0.15f, 5.3f, 0f),
                new Vector3(3.5f, 7.8f, -0.5f),
                0.28f, 0.12f, branchColor
        );

        addCylinderBetween(
                new Vector3(0.20f, 5.5f, 0f),
                new Vector3(0.5f, 8f, -3.3f),
                0.25f, 0.10f, branchColor
        );

        addCylinderBetween(
                new Vector3(-0.20f, 5.5f, 0f),
                new Vector3(-0.5f, 7.8f, 3.3f),
                0.25f, 0.10f, branchColor
        );

        // SMALL BRANCHES

        addCylinderBetween(
                new Vector3(-2f, 6.6f, 0.3f),
                new Vector3(-4.5f, 8.5f, 1f),
                0.14f, 0.045f, branchColor
        );

        addCylinderBetween(
                new Vector3(2f, 7f, -0.3f),
                new Vector3(4.5f, 8.8f, -1f),
                0.14f, 0.045f, branchColor
        );

        addCylinderBetween(
                new Vector3(0.3f, 7f, -2f),
                new Vector3(0.8f, 9f, -4.3f),
                0.13f, 0.04f, branchColor
        );

        addCylinderBetween(
                new Vector3(-0.2f, 7f, 2f),
                new Vector3(-0.8f, 9f, 4.3f),
                0.13f, 0.04f, branchColor
        );

        // DENSE FLOWER CANOPY
        // FLOWERS ONLY - NO LEAVES

        for (int x = -4; x <= 4; x++) {

            for (int y = -2; y <= 2; y++) {

                for (int z = -4; z <= 4; z++) {

                    float nx = x / 4.5f;
                    float ny = y / 2.5f;
                    float nz = z / 4.5f;

                    float shape =
                            nx * nx + ny * ny + nz * nz;

                    if (shape <= 1f) {

                        createFlower(
                                x * 1.0f,
                                9.1f + y * 0.85f,
                                z * 1.0f
                        );
                    }
                }
            }
        }
    }

    // SMOOTH CYLINDER BETWEEN TWO POINTS

    private void addCylinderBetween(
            Vector3 start,
            Vector3 end,
            float startRadius,
            float endRadius,
            Color color
    ) {

        Vector3 direction = new Vector3(end).sub(start);

        float length = direction.len();

        if (length <= 0.001f) {
            return;
        }

        String key = "cylinder_" +
                color.toString() + "_" +
                startRadius + "_" + endRadius + "_" +
                length;

        Material material = new Material(
                ColorAttribute.createDiffuse(color)
        );

        Model model = builder.createCylinder(
                startRadius * 2f,
                length,
                endRadius * 2f,
                16,
                material,
                ATTRIBUTES
        );

        models.add(model);

        ModelInstance instance = new ModelInstance(model);

        Vector3 center = new Vector3(start)
                .add(end)
                .scl(0.5f);

        Quaternion rotation = new Quaternion().setFromCross(
                Vector3.Y,
                direction.nor()
        );

        instance.transform.set(
                center,
                rotation,
                Vector3.One
        );

        instances.add(instance);
    }

    // FLOWER MODELS

    private Model getSmoothSphereModel(
            float width,
            float height,
            float depth,
            Color color
    ) {

        String key = "sphere_" +
                color.toString() + "_" +
                width + "_" + height + "_" + depth;

        Model model = modelCache.get(key);

        if (model == null) {

            Material material = new Material(
                    ColorAttribute.createDiffuse(color)
            );

            model = builder.createSphere(
                    width,
                    height,
                    depth,
                    12,
                    10,
                    material,
                    ATTRIBUTES
            );

            modelCache.put(key, model);
            models.add(model);
        }

        return model;
    }

    private void addSmoothSphere(
            float x, float y, float z,
            float width, float height, float depth,
            Color color
    ) {

        Model model = getSmoothSphereModel(
                width, height, depth, color
        );

        ModelInstance instance = new ModelInstance(model);

        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // FIVE-PETAL FLOWER

    private void createFlower(
            float x, float y, float z
    ) {

        Color pink =
                new Color(0.96f, 0.32f, 0.58f, 1f);

        Color yellow =
                new Color(1f, 0.78f, 0.08f, 1f);

        for (int i = 0; i < 5; i++) {

            float angle = MathUtils.PI2 * i / 5f;

            float px = x +
                    MathUtils.cos(angle) * 0.22f;

            float pz = z +
                    MathUtils.sin(angle) * 0.22f;

            addSmoothSphere(
                    px, y, pz,
                    0.36f, 0.16f, 0.27f,
                    pink
            );
        }

        addSmoothSphere(
                x, y + 0.03f, z,
                0.14f, 0.13f, 0.14f,
                yellow
        );
    }

    // HUMAN

    private void createHuman() {

        float x = 8f;
        float z = 0f;

        Color skin =
                new Color(0.75f, 0.49f, 0.32f, 1f);

        Color shirt =
                new Color(0.18f, 0.34f, 0.58f, 1f);

        Color pants =
                new Color(0.16f, 0.18f, 0.22f, 1f);

        Color shoes =
                new Color(0.10f, 0.08f, 0.07f, 1f);

        Color hair =
                new Color(0.12f, 0.07f, 0.04f, 1f);

        Color eyes =
                new Color(0.04f, 0.03f, 0.02f, 1f);

        addBox(x - 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f, pants);

        addBox(x + 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f, pants);

        addBox(x - 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f, shoes);

        addBox(x + 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f, shoes);

        addBox(x, 2.25f, z,
                0.95f, 1.15f, 0.52f, shirt);

        addBox(x - 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f, shirt);

        addBox(x + 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f, shirt);

        addBox(x - 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f, skin);

        addBox(x + 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f, skin);

        addBox(x, 3.25f, z,
                0.85f, 0.85f, 0.78f, skin);

        addBox(x, 3.72f, z,
                0.90f, 0.24f, 0.84f, hair);

        addBox(x - 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f, eyes);

        addBox(x + 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f, eyes);
    }

    // TARGET PICKING

    private ModelInstance findTarget() {

        Ray ray = camera.getPickRay(
                Gdx.graphics.getWidth() / 2f,
                Gdx.graphics.getHeight() / 2f
        );

        ModelInstance nearest = null;
        float nearestDistance = MAX_REACH;

        for (ModelInstance instance : instances) {

            instance.model.calculateBoundingBox(bounds);
            bounds.mul(instance.transform);

            if (Intersector.intersectRayBounds(
                    ray, bounds, rayHit
            )) {

                float distance =
                        camera.position.dst(rayHit);

                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = instance;
                }
            }
        }

        return nearest;
    }

    // HOLD TO BREAK

    private void updateBreaking(float delta) {

        if (breakPointer == -1) {
            breakTimer = 0f;
            return;
        }

        breakTimer += delta;

        if (breakTimer >= 0.65f) {
            breakTarget();
            breakTimer = 0f;
        }
    }

    private void breakTarget() {

        ModelInstance target = findTarget();

        if (target != null) {
            instances.removeValue(target, true);
        }
    }

    // PLACE BLOCK

    private void placeBlock() {

        if (itemCounts[selectedSlot] <= 0) {
            return;
        }

        Ray ray = camera.getPickRay(
                Gdx.graphics.getWidth() / 2f,
                Gdx.graphics.getHeight() / 2f
        );

        ModelInstance target = findTarget();

        if (target == null) {
            return;
        }

        target.model.calculateBoundingBox(bounds);
        bounds.mul(target.transform);

        if (!Intersector.intersectRayBounds(
                ray, bounds, rayHit
        )) {
            return;
        }

        float left =
                Math.abs(rayHit.x - bounds.min.x);

        float right =
                Math.abs(bounds.max.x - rayHit.x);

        float bottom =
                Math.abs(rayHit.y - bounds.min.y);

        float top =
                Math.abs(bounds.max.y - rayHit.y);

        float back =
                Math.abs(rayHit.z - bounds.min.z);

        float front =
                Math.abs(bounds.max.z - rayHit.z);

        float minimum = Math.min(
                Math.min(left, right),
                Math.min(
                        Math.min(bottom, top),
                        Math.min(back, front)
                )
        );

        faceNormal.setZero();

        if (minimum == left) {
            faceNormal.set(-1, 0, 0);
        } else if (minimum == right) {
            faceNormal.set(1, 0, 0);
        } else if (minimum == bottom) {
            faceNormal.set(0, -1, 0);
        } else if (minimum == top) {
            faceNormal.set(0, 1, 0);
        } else if (minimum == back) {
            faceNormal.set(0, 0, -1);
        } else {
            faceNormal.set(0, 0, 1);
        }

        Vector3 position =
                new Vector3(rayHit).mulAdd(faceNormal, 0.45f);

        position.x =
                Math.round(position.x * 2f) / 2f;

        position.y =
                Math.round(position.y * 2f) / 2f;

        position.z =
                Math.round(position.z * 2f) / 2f;

        Color blockColor = getSelectedBlockColor();

        addBox(
                position.x,
                position.y,
                position.z,
                0.85f, 0.85f, 0.85f,
                blockColor
        );

        itemCounts[selectedSlot]--;
    }

    private Color getSelectedBlockColor() {

        switch (selectedSlot) {

            case 0:
                return new Color(
                        0.30f, 0.42f, 0.23f, 1f
                );

            case 1:
                return new Color(
                        0.35f, 0.24f, 0.15f, 1f
                );

            case 2:
                return new Color(
                        0.45f, 0.45f, 0.45f, 1f
                );

            case 3:
                return new Color(
                        0.36f, 0.19f, 0.09f, 1f
                );

            default:
                return new Color(
                        0.96f, 0.32f, 0.58f, 1f
                );
        }
    }

    // HOTBAR

    private boolean insideHotbar(float x, float y) {

        float width = Gdx.graphics.getWidth();
        float startX = width / 2f - 150f;

        return y < 85f &&
                x >= startX &&
                x <= startX + 300f;
    }

    private void selectHotbar(float x) {

        float startX =
                Gdx.graphics.getWidth() / 2f - 150f;

        int slot = (int) ((x - startX) / 60f);

        selectedSlot = MathUtils.clamp(slot, 0, 4);
    }

    // MOBILE HUD

    private void drawControls() {

        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();

        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glEnable(GL20.GL_BLEND);

        Gdx.gl.glBlendFunc(
                GL20.GL_SRC_ALPHA,
                GL20.GL_ONE_MINUS_SRC_ALPHA
        );

        shapes.setProjectionMatrix(
                new Matrix4().setToOrtho2D(
                        0, 0, width, height
                )
        );

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(
                0.08f, 0.08f, 0.08f, 0.42f
        );

        shapes.circle(
                joystickCenterX,
                joystickCenterY,
                joystickRadius
        );

        shapes.setColor(
                0.65f, 0.65f, 0.65f, 0.65f
        );

        shapes.circle(
                joystickCenterX + joystickX * joystickRadius,
                joystickCenterY + joystickY * joystickRadius,
                27f
        );

        drawButtonCircle(jumpX(), jumpY(), 43f);
        drawButtonCircle(sprintX(), sprintY(), 38f);
        drawButtonCircle(placeX(), placeY(), 40f);
        drawButtonCircle(inventoryX(), inventoryY(), 34f);

        shapes.setColor(
                0.04f, 0.04f, 0.04f, 0.65f
        );

        shapes.rect(
                width / 2f - 150f,
                12f,
                300f,
                58f
        );

        shapes.setColor(
                1f, 1f, 1f, 0.85f
        );

        shapes.rect(
                width / 2f - 150f + selectedSlot * 60f,
                12f,
                60f,
                58f
        );

        if (inventoryOpen) {

            shapes.setColor(
                    0.04f, 0.04f, 0.04f, 0.90f
            );

            shapes.rect(
                    width / 2f - 145f,
                    height / 2f - 115f,
                    290f,
                    230f
            );

            shapes.setColor(
                    0.55f, 0.55f, 0.55f, 0.8f
            );

            for (int i = 0; i < 5; i++) {

                shapes.rect(
                        width / 2f - 130f + i * 53f,
                        height / 2f + 15f,
                        48f,
                        48f
                );
            }
        }

        shapes.end();

        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(
                1f, 1f, 1f, 0.9f
        );

        float centerX = width / 2f;
        float centerY = height / 2f;

        shapes.line(
                centerX - 10, centerY,
                centerX + 10, centerY
        );

        shapes.line(
                centerX, centerY - 10,
                centerX, centerY + 10
        );

        shapes.end();

        spriteBatch.setProjectionMatrix(
                new Matrix4().setToOrtho2D(
                        0, 0, width, height
                )
        );

        spriteBatch.begin();

        font.setColor(Color.WHITE);

        font.draw(
                spriteBatch,
                "JUMP",
                jumpX() - 22f,
                jumpY() + 5f
        );

        font.draw(
                spriteBatch,
                "RUN",
                sprintX() - 16f,
                sprintY() + 5f
        );

        font.draw(
                spriteBatch,
                "PLACE",
                placeX() - 25f,
                placeY() + 5f
        );

        font.draw(
                spriteBatch,
                "BAG",
                inventoryX() - 14f,
                inventoryY() + 5f
        );

        for (int i = 0; i < 5; i++) {

            font.draw(
                    spriteBatch,
                    hotbarItems[i],
                    width / 2f - 148f + i * 60f,
                    48f
            );

            font.draw(
                    spriteBatch,
                    String.valueOf(itemCounts[i]),
                    width / 2f - 145f + i * 60f,
                    25f
            );
        }

        if (inventoryOpen) {

            font.draw(
                    spriteBatch,
                    "INVENTORY",
                    width / 2f - 60f,
                    height / 2f + 95f
            );

            for (int i = 0; i < 5; i++) {

                font.draw(
                        spriteBatch,
                        hotbarItems[i],
                        width / 2f - 128f + i * 53f,
                        height / 2f + 35f
                );

                font.draw(
                        spriteBatch,
                        String.valueOf(itemCounts[i]),
                        width / 2f - 128f + i * 53f,
                        height / 2f - 5f
                );
            }

            font.draw(
                    spriteBatch,
                    "Tap screen to close",
                    width / 2f - 75f,
                    height / 2f - 75f
            );
        }

        spriteBatch.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);
        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
    }

    private void drawButtonCircle(
            float x, float y, float radius
    ) {

        shapes.setColor(
                0.12f, 0.12f, 0.12f, 0.62f
        );

        shapes.circle(x, y, radius);

        shapes.setColor(
                0.65f, 0.65f, 0.65f, 0.30f
        );

        shapes.circle(
                x, y, radius - 4f
        );
    }

    // GAME RENDER

    @Override
    public void render() {

        float delta = Gdx.graphics.getDeltaTime();

        updatePlayer(delta);
        updateBreaking(delta);

        Gdx.gl.glViewport(
                0, 0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        Gdx.gl.glClearColor(
                0.53f, 0.65f, 0.76f, 1f
        );

        Gdx.gl.glClear(
                GL20.GL_COLOR_BUFFER_BIT |
                GL20.GL_DEPTH_BUFFER_BIT
        );

        camera.update();

        modelBatch.begin(camera);
        modelBatch.render(instances, environment);
        modelBatch.end();

        drawControls();
    }

    @Override
    public void resize(int width, int height) {

        if (camera != null) {

            camera.viewportWidth = width;
            camera.viewportHeight = height;
            camera.update();
        }

        updateLayout();
    }

    @Override
    public void dispose() {

        Gdx.input.setInputProcessor(null);

        if (modelBatch != null) {
            modelBatch.dispose();
        }

        if (shapes != null) {
            shapes.dispose();
        }

        if (spriteBatch != null) {
            spriteBatch.dispose();
        }

        if (font != null) {
            font.dispose();
        }

        for (Model model : models) {

            if (model != null) {
                model.dispose();
            }
        }

        instances.clear();
        models.clear();
        modelCache.clear();
    }
}
