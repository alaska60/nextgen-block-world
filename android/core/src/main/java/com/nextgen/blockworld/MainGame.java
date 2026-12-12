package com.nextgen.blockworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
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

    private Texture leafTexture;
    private Model leafModel;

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
            "Grass", "Dirt", "Stone", "Wood", "Leaves"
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

    private static final long LEAF_ATTRIBUTES =
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal |
            VertexAttributes.Usage.TextureCoordinates;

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

        Vector3 direction = new Vector3(-8f, 6f, -10f).nor();

        yaw = (float) Math.toDegrees(
                Math.atan2(direction.x, -direction.z)
        );

        pitch = (float) Math.toDegrees(
                Math.asin(direction.y)
        );

        updateCameraDirection();

        camera.near = 0.1f;
        camera.far = 150f;
        camera.update();

        environment = new Environment();

        environment.set(ColorAttribute.createAmbient(
                new Color(0.38f, 0.38f, 0.38f, 1f)
        ));

        environment.add(new DirectionalLight().set(
                1f, 0.95f, 0.90f,
                -0.5f, -1f, -0.35f
        ));

        shapes = new ShapeRenderer();
        spriteBatch = new SpriteBatch();
        font = new BitmapFont();

        font.getData().setScale(1.05f);

        createLeafTexture();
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

                    // Correct vertical camera direction.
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
                (float) Math.sin(yawRad) * (float) Math.cos(pitchRad),
                (float) Math.sin(pitchRad),
                -(float) Math.cos(yawRad) * (float) Math.cos(pitchRad)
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

    // PINK PIXEL LEAF TEXTURE - NO YELLOW OR WHITE

    private void createLeafTexture() {

        Pixmap pixmap = new Pixmap(
                16, 16, Pixmap.Format.RGBA8888
        );

        int[][] pixels = {
            {0,1,1,0,2,2,1,1,0,1,2,2,1,0,1,0},
            {1,2,1,1,1,0,1,2,1,1,1,0,1,2,1,1},
            {1,1,0,2,1,1,2,1,1,0,2,1,1,1,0,2},
            {2,1,1,1,0,1,1,1,2,1,1,1,0,1,1,1},
            {1,0,2,1,1,2,1,0,1,1,2,1,1,0,2,1},
            {1,1,1,0,2,1,1,1,1,0,1,2,1,1,1,0},
            {0,2,1,1,1,1,0,2,1,1,1,1,0,2,1,1},
            {1,1,2,1,0,1,1,1,2,1,0,1,1,1,2,1},
            {2,1,1,1,1,0,2,1,1,1,1,0,2,1,1,1},
            {1,0,1,2,1,1,1,0,1,2,1,1,1,0,1,2},
            {1,1,1,1,2,1,0,1,1,1,2,1,0,1,1,1},
            {0,1,2,1,1,0,1,2,1,1,0,1,1,2,1,1},
            {1,2,1,0,1,1,1,1,0,2,1,1,1,1,0,2},
            {1,1,0,1,2,1,1,0,1,1,2,1,1,0,1,1},
            {2,1,1,1,1,2,1,1,1,0,1,1,2,1,1,0},
            {0,1,2,1,0,1,1,2,1,1,1,0,1,2,1,1}
        };

        Color dark = new Color(0.35f, 0.09f, 0.19f, 1f);
        Color medium = new Color(0.72f, 0.23f, 0.40f, 1f);
        Color light = new Color(0.96f, 0.53f, 0.66f, 1f);

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {

                int value = pixels[y][x];

                if (value == 0) {
                    pixmap.setColor(dark);
                } else if (value == 1) {
                    pixmap.setColor(medium);
                } else {
                    pixmap.setColor(light);
                }

                pixmap.drawPixel(x, y);
            }
        }

        leafTexture = new Texture(pixmap);

        leafTexture.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
        );

        leafTexture.setWrap(
                Texture.TextureWrap.Repeat,
                Texture.TextureWrap.Repeat
        );

        pixmap.dispose();

        Material material = new Material(
                TextureAttribute.createDiffuse(leafTexture),
                ColorAttribute.createDiffuse(Color.WHITE)
        );

        leafModel = builder.createBox(
                0.85f, 0.85f, 0.85f,
                material,
                LEAF_ATTRIBUTES
        );

        models.add(leafModel);
    }

    private void createGround() {

        addBox(0, 0, 0, 32, 1, 32,
                new Color(0.30f, 0.42f, 0.23f, 1f));

        addBox(0, -1, 0, 32, 1, 32,
                new Color(0.35f, 0.24f, 0.15f, 1f));

        addBox(0, -2, 0, 32, 1, 32,
                new Color(0.24f, 0.16f, 0.11f, 1f));
    }

    private void addBox(
            float x, float y, float z,
            float width, float height, float depth,
            Color color
    ) {

        String key = color.toString() + "_" +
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

    private void addLeaf(float x, float y, float z) {

        ModelInstance leaf = new ModelInstance(leafModel);
        leaf.transform.setToTranslation(x, y, z);

        instances.add(leaf);
    }

    private void createLeafCluster(
            float centerX,
            float centerY,
            float centerZ
    ) {

        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {

                    float distance = x * x + y * y + z * z;

                    if (distance > 7) {
                        continue;
                    }

                    addLeaf(
                            centerX + x * 0.78f,
                            centerY + y * 0.78f,
                            centerZ + z * 0.78f
                    );
                }
            }
        }
    }

    // ORIGINAL CHERRY BLOSSOM TREE GEOMETRY

    private void createCherryBlossomTree() {

        Color darkBrown =
                new Color(0.22f, 0.10f, 0.05f, 1f);

        Color brown =
                new Color(0.36f, 0.19f, 0.09f, 1f);

        Color lightBrown =
                new Color(0.48f, 0.29f, 0.16f, 1f);

        addBox(0, 2.8f, 0,
                1.5f, 5.5f, 1.5f, brown);

        addBox(0, 5.3f, 0,
                1.1f, 2.0f, 1.1f, lightBrown);

        addBox(0, 1.0f, 0,
                1.8f, 1.0f, 1.8f, darkBrown);

        addBox(-1.3f, 0.55f, 0,
                2.8f, 0.55f, 0.65f, brown);

        addBox(1.3f, 0.55f, 0,
                2.8f, 0.55f, 0.65f, lightBrown);

        addBox(0, 0.55f, -1.3f,
                0.65f, 0.55f, 2.8f, darkBrown);

        addBox(0, 0.55f, 1.3f,
                0.65f, 0.55f, 2.8f, brown);

        addBox(-2.1f, 0.55f, 0,
                1.5f, 0.4f, 0.45f, lightBrown);

        addBox(2.1f, 0.55f, 0,
                1.5f, 0.4f, 0.45f, darkBrown);

        addBox(-1.7f, 5.4f, 0,
                3.8f, 0.65f, 0.65f, brown);

        addBox(1.5f, 6.0f, 0,
                3.2f, 0.55f, 0.55f, darkBrown);

        addBox(0, 6.0f, -1.6f,
                0.55f, 0.55f, 3.5f, lightBrown);

        addBox(0, 6.5f, 1.5f,
                0.55f, 0.55f, 3.0f, brown);

        addBox(-2.7f, 6.6f, 0,
                0.55f, 0.55f, 1.8f, darkBrown);

        addBox(2.7f, 7.0f, 0,
                0.55f, 0.55f, 1.8f, brown);

        addBox(0, 7.0f, -2.8f,
                1.8f, 0.55f, 0.55f, lightBrown);

        addBox(0, 7.2f, 2.8f,
                1.8f, 0.55f, 0.55f, darkBrown);

        createLeafCluster(-2.4f, 8.0f, 0);
        createLeafCluster(2.4f, 8.2f, 0);
        createLeafCluster(0, 8.5f, -2.4f);
        createLeafCluster(0, 8.5f, 2.4f);
        createLeafCluster(0, 10.0f, 0);
        createLeafCluster(-1.5f, 9.4f, -1.5f);
        createLeafCluster(1.5f, 9.4f, 1.5f);

        createFlower(-2.5f, 9.0f, 1.0f);
        createFlower(2.4f, 9.1f, -1.0f);
        createFlower(0.5f, 10.8f, 1.5f);
        createFlower(-1.5f, 10.5f, -1.5f);
        createFlower(1.8f, 8.5f, 1.8f);
        createFlower(-2.0f, 8.0f, -1.0f);
    }

    private void createFlower(float x, float y, float z) {

        Color pink = new Color(0.96f, 0.48f, 0.66f, 1f);
        Color lightPink = new Color(1f, 0.76f, 0.84f, 1f);
        Color palePink = new Color(1f, 0.89f, 0.93f, 1f);

        Color gold = new Color(1f, 0.65f, 0.02f, 1f);
        Color yellow = new Color(1f, 0.88f, 0.16f, 1f);

        addBox(x - 0.24f, y, z,
                0.24f, 0.24f, 0.13f, pink);

        addBox(x + 0.24f, y, z,
                0.24f, 0.24f, 0.13f, lightPink);

        addBox(x, y + 0.24f, z,
                0.24f, 0.24f, 0.13f, palePink);

        addBox(x, y - 0.24f, z,
                0.24f, 0.24f, 0.13f, pink);

        addBox(x, y, z + 0.17f,
                0.22f, 0.22f, 0.13f, lightPink);

        addBox(x, y, z + 0.12f,
                0.19f, 0.19f, 0.18f, gold);

        addBox(x - 0.05f, y + 0.04f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);

        addBox(x + 0.05f, y + 0.04f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);

        addBox(x, y - 0.05f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);
    }

    private void createHuman() {

        float x = 8f;
        float z = 0f;

        Color skin = new Color(0.75f, 0.49f, 0.32f, 1f);
        Color shirt = new Color(0.18f, 0.34f, 0.58f, 1f);
        Color pants = new Color(0.16f, 0.18f, 0.22f, 1f);
        Color shoes = new Color(0.10f, 0.08f, 0.07f, 1f);
        Color hair = new Color(0.12f, 0.07f, 0.04f, 1f);
        Color eyes = new Color(0.04f, 0.03f, 0.02f, 1f);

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

                float distance = camera.position.dst(rayHit);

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

        float left = Math.abs(rayHit.x - bounds.min.x);
        float right = Math.abs(bounds.max.x - rayHit.x);

        float bottom = Math.abs(rayHit.y - bounds.min.y);
        float top = Math.abs(bounds.max.y - rayHit.y);

        float back = Math.abs(rayHit.z - bounds.min.z);
        float front = Math.abs(bounds.max.z - rayHit.z);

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

        Vector3 position = new Vector3(rayHit).mulAdd(
                faceNormal, 0.45f
        );

        position.x = Math.round(position.x * 2f) / 2f;
        position.y = Math.round(position.y * 2f) / 2f;
        position.z = Math.round(position.z * 2f) / 2f;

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
                return new Color(0.30f, 0.42f, 0.23f, 1f);

            case 1:
                return new Color(0.35f, 0.24f, 0.15f, 1f);

            case 2:
                return new Color(0.45f, 0.45f, 0.45f, 1f);

            case 3:
                return new Color(0.36f, 0.19f, 0.09f, 1f);

            default:
                return new Color(0.72f, 0.23f, 0.40f, 1f);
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

        float startX = Gdx.graphics.getWidth() / 2f - 150f;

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
                new Matrix4().setToOrtho2D(0, 0, width, height)
        );

        shapes.begin(ShapeRenderer.ShapeType.Filled);

        shapes.setColor(0.08f, 0.08f, 0.08f, 0.42f);

        shapes.circle(
                joystickCenterX,
                joystickCenterY,
                joystickRadius
        );

        shapes.setColor(0.65f, 0.65f, 0.65f, 0.65f);

        shapes.circle(
                joystickCenterX + joystickX * joystickRadius,
                joystickCenterY + joystickY * joystickRadius,
                27f
        );

        drawButtonCircle(jumpX(), jumpY(), 43f);
        drawButtonCircle(sprintX(), sprintY(), 38f);
        drawButtonCircle(placeX(), placeY(), 40f);
        drawButtonCircle(inventoryX(), inventoryY(), 34f);

        // HOTBAR BACKGROUND
        shapes.setColor(0.04f, 0.04f, 0.04f, 0.65f);

        shapes.rect(width / 2f - 150f, 12f, 300f, 58f);

        // SELECTED HOTBAR SLOT
        shapes.setColor(1f, 1f, 1f, 0.85f);

        shapes.rect(
                width / 2f - 150f + selectedSlot * 60f,
                12f,
                60f,
                58f
        );

        // INVENTORY PANEL
        if (inventoryOpen) {

            shapes.setColor(0.04f, 0.04f, 0.04f, 0.90f);

            shapes.rect(
                    width / 2f - 145f,
                    height / 2f - 115f,
                    290f,
                    230f
            );

            shapes.setColor(0.55f, 0.55f, 0.55f, 0.8f);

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

        // CROSSHAIR
        shapes.begin(ShapeRenderer.ShapeType.Line);

        shapes.setColor(1f, 1f, 1f, 0.9f);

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
                new Matrix4().setToOrtho2D(0, 0, width, height)
        );

        spriteBatch.begin();

        font.setColor(Color.WHITE);

        font.draw(
                spriteBatch, "JUMP",
                jumpX() - 22f, jumpY() + 5f
        );

        font.draw(
                spriteBatch, "RUN",
                sprintX() - 16f, sprintY() + 5f
        );

        font.draw(
                spriteBatch, "PLACE",
                placeX() - 25f, placeY() + 5f
        );

        font.draw(
                spriteBatch, "BAG",
                inventoryX() - 14f, inventoryY() + 5f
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

        shapes.setColor(0.12f, 0.12f, 0.12f, 0.62f);
        shapes.circle(x, y, radius);

        shapes.setColor(0.65f, 0.65f, 0.65f, 0.30f);
        shapes.circle(x, y, radius - 4f);
    }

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

        if (leafTexture != null) {
            leafTexture.dispose();
        }

        instances.clear();
        models.clear();
        modelCache.clear();
    }
    }
