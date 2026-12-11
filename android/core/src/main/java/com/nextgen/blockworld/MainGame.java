package com.nextgen.blockworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MainGame extends ApplicationAdapter {

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;

    private Texture leafTexture;
    private Model leafModel;

    private final Array<ModelInstance> instances = new Array<>();
    private final Array<Model> models = new Array<>();

    private final Map<String, Model> modelCache = new HashMap<>();

    private final ModelBuilder builder = new ModelBuilder();
    private final Random random = new Random(2026);

    private static final long ATTRIBUTES =
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal;

    @Override
    public void create() {

        modelBatch = new ModelBatch();

        camera = new PerspectiveCamera(
                67,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        camera.position.set(28, 23, 37);
        camera.lookAt(0, 11, 0);
        camera.near = 0.1f;
        camera.far = 150f;
        camera.update();

        environment = new Environment();

        environment.set(
                ColorAttribute.createAmbient(
                        new Color(0.72f, 0.72f, 0.72f, 1f)
                )
        );

        environment.add(
                new DirectionalLight().set(
                        1f, 0.95f, 0.88f,
                        -1f, -0.8f, -0.5f
                )
        );

        createLeafTexture();

        createGround();
        createCherryBlossomTree();
        createHuman();
    }

    // =====================================
    // PIXEL TEXTURE FOR CHERRY BLOSSOM LEAVES
    // =====================================

    private void createLeafTexture() {

        Pixmap pixmap = new Pixmap(
                16,
                16,
                Pixmap.Format.RGBA8888
        );

        Color[] pink = {
                new Color(0.95f, 0.58f, 0.68f, 1f),
                new Color(1f, 0.72f, 0.78f, 1f),
                new Color(0.91f, 0.48f, 0.61f, 1f),
                new Color(1f, 0.84f, 0.86f, 1f),
                new Color(0.84f, 0.40f, 0.53f, 1f)
        };

        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {

                int pattern = (x * 3 + y * 5) % 11;

                if (pattern < 4) {
                    pixmap.setColor(pink[0]);
                } else if (pattern < 7) {
                    pixmap.setColor(pink[1]);
                } else if (pattern < 9) {
                    pixmap.setColor(pink[2]);
                } else if (pattern == 9) {
                    pixmap.setColor(pink[3]);
                } else {
                    pixmap.setColor(pink[4]);
                }

                pixmap.drawPixel(x, y);
            }
        }

        leafTexture = new Texture(pixmap);

        leafTexture.setFilter(
                Texture.TextureFilter.Nearest,
                Texture.TextureFilter.Nearest
        );

        pixmap.dispose();

        Material leafMaterial = new Material(
                TextureAttribute.createDiffuse(leafTexture)
        );

        leafModel = builder.createBox(
                0.82f,
                0.82f,
                0.82f,
                leafMaterial,
                ATTRIBUTES
        );

        models.add(leafModel);
    }

    private void addLeaf(float x, float y, float z) {

        ModelInstance instance = new ModelInstance(leafModel);

        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // =====================================
    // BOX MODEL SYSTEM
    // =====================================

    private void addBox(
            float x,
            float y,
            float z,
            float width,
            float height,
            float depth,
            Color color
    ) {

        String key =
                color.toString() + "_" +
                width + "_" +
                height + "_" +
                depth;

        Model model = modelCache.get(key);

        if (model == null) {

            Material material = new Material(
                    ColorAttribute.createDiffuse(color)
            );

            model = builder.createBox(
                    width,
                    height,
                    depth,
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

    private void addRotatedBox(
            float x,
            float y,
            float z,
            float width,
            float height,
            float depth,
            float rotation,
            Color color
    ) {

        String key =
                color.toString() + "_" +
                width + "_" +
                height + "_" +
                depth;

        Model model = modelCache.get(key);

        if (model == null) {

            Material material = new Material(
                    ColorAttribute.createDiffuse(color)
            );

            model = builder.createBox(
                    width,
                    height,
                    depth,
                    material,
                    ATTRIBUTES
            );

            modelCache.put(key, model);
            models.add(model);
        }

        ModelInstance instance = new ModelInstance(model);

        instance.transform.setToTranslation(x, y, z);
        instance.transform.rotate(Vector3.Y, rotation);

        instances.add(instance);
    }

    // =====================================
    // GROUND
    // =====================================

    private void createGround() {

        Color grass = new Color(
                0.30f, 0.43f, 0.22f, 1f
        );

        Color soil = new Color(
                0.35f, 0.24f, 0.15f, 1f
        );

        Color deepSoil = new Color(
                0.25f, 0.17f, 0.11f, 1f
        );

        addBox(
                0, 0, 0,
                32, 1, 32,
                grass
        );

        addBox(
                0, -1, 0,
                32, 1, 32,
                soil
        );

        addBox(
                0, -2, 0,
                32, 1, 32,
                deepSoil
        );

        // Small grass details
        Color grassLight = new Color(
                0.39f, 0.51f, 0.27f, 1f
        );

        for (int i = 0; i < 35; i++) {

            float x = random.nextFloat() * 28f - 14f;
            float z = random.nextFloat() * 28f - 14f;

            addBox(
                    x,
                    0.52f,
                    z,
                    0.25f,
                    0.08f,
                    0.25f,
                    grassLight
            );
        }
    }

    // =====================================
    // TREE ROOTS
    // =====================================

    private void createRoots() {

        Color rootDark = new Color(
                0.31f, 0.19f, 0.11f, 1f
        );

        Color rootBrown = new Color(
                0.42f, 0.27f, 0.16f, 1f
        );

        // Main roots spreading in eight directions
        for (int direction = 0; direction < 8; direction++) {

            double angle =
                    Math.PI * 2.0 * direction / 8.0;

            float dx = (float) Math.cos(angle);
            float dz = (float) Math.sin(angle);

            for (int step = 1; step <= 4; step++) {

                float distance = step * 0.75f;

                float x = dx * distance;
                float z = dz * distance;

                float size = step == 1 ? 1.0f : 0.72f;

                Color rootColor =
                        step % 2 == 0 ? rootDark : rootBrown;

                addBox(
                        x,
                        0.43f,
                        z,
                        size,
                        0.48f,
                        size,
                        rootColor
                );
            }
        }

        // Smaller root branches
        for (int i = 0; i < 12; i++) {

            double angle =
                    Math.PI * 2.0 * i / 12.0;

            float x = (float) Math.cos(angle) * 2.1f;
            float z = (float) Math.sin(angle) * 2.1f;

            addBox(
                    x,
                    0.42f,
                    z,
                    0.65f,
                    0.38f,
                    0.65f,
                    rootBrown
            );
        }
    }

    // =====================================
    // TREE TRUNK
    // =====================================

    private void createTrunk() {

        Color trunkDark = new Color(
                0.29f, 0.17f, 0.10f, 1f
        );

        Color trunkBrown = new Color(
                0.40f, 0.25f, 0.15f, 1f
        );

        Color trunkLight = new Color(
                0.47f, 0.30f, 0.18f, 1f
        );

        for (int y = 0; y < 14; y++) {

            Color color;

            if (y % 4 == 0) {
                color = trunkLight;
            } else if (y % 3 == 0) {
                color = trunkDark;
            } else {
                color = trunkBrown;
            }

            addBox(
                    0,
                    y + 1,
                    0,
                    1.4f,
                    1f,
                    1.4f,
                    color
            );
        }
    }

    // =====================================
    // TREE BRANCHES
    // =====================================

    private void createBranches() {

        Color branchBrown = new Color(
                0.35f, 0.22f, 0.13f, 1f
        );

        Color branchLight = new Color(
                0.44f, 0.28f, 0.16f, 1f
        );

        for (int direction = 0; direction < 8; direction++) {

            double angle =
                    Math.PI * 2.0 * direction / 8.0;

            float dx = (float) Math.cos(angle);
            float dz = (float) Math.sin(angle);

            for (int step = 1; step <= 7; step++) {

                float distance = step * 0.85f;

                float x = dx * distance;
                float z = dz * distance;

                float y = 9f + step * 0.55f;

                addBox(
                        x,
                        y,
                        z,
                        0.85f,
                        0.75f,
                        0.85f,
                        step % 2 == 0
                                ? branchBrown
                                : branchLight
                );
            }
        }
    }

    // =====================================
    // CHERRY BLOSSOM FLOWER MODEL
    // FIVE PETALS + YELLOW CENTER
    // =====================================

    private void createOneFlower(
            float x,
            float y,
            float z,
            float scale,
            int variant
    ) {

        Color petalColor;

        if (variant == 0) {

            petalColor = new Color(
                    1f, 0.70f, 0.79f, 1f
            );

        } else if (variant == 1) {

            petalColor = new Color(
                    1f, 0.88f, 0.90f, 1f
            );

        } else {

            petalColor = new Color(
                    0.91f, 0.48f, 0.62f, 1f
            );
        }

        Color petalLight = new Color(
                1f, 0.91f, 0.92f, 1f
        );

        Color yellowCenter = new Color(
                1f, 0.76f, 0.18f, 1f
        );

        float radius = 0.23f * scale;

        float petalWidth = 0.34f * scale;
        float petalHeight = 0.13f * scale;
        float petalDepth = 0.24f * scale;

        // Five petals arranged around the center
        for (int i = 0; i < 5; i++) {

            float angle =
                    (float) (Math.PI * 2.0 * i / 5.0);

            float px =
                    x + (float) Math.cos(angle) * radius;

            float pz =
                    z + (float) Math.sin(angle) * radius;

            float py = y;

            if (i == 1 || i == 3) {
                py += 0.025f * scale;
            }

            addRotatedBox(
                    px,
                    py,
                    pz,
                    petalWidth,
                    petalHeight,
                    petalDepth,
                    -angle * 57.2958f,
                    i == 2 ? petalLight : petalColor
            );
        }

        // Yellow flower center
        addBox(
                x,
                y + 0.10f * scale,
                z,
                0.19f * scale,
                0.16f * scale,
                0.19f * scale,
                yellowCenter
        );
    }

    // =====================================
    // FLOWER GROUPS
    // =====================================

    private void createFlowerGroup(
            float x,
            float y,
            float z,
            int count
    ) {

        for (int i = 0; i < count; i++) {

            float offsetX =
                    (random.nextFloat() - 0.5f) * 0.65f;

            float offsetZ =
                    (random.nextFloat() - 0.5f) * 0.65f;

            float scale =
                    0.75f + random.nextFloat() * 0.45f;

            int variant = random.nextInt(3);

            createOneFlower(
                    x + offsetX,
                    y + random.nextFloat() * 0.08f,
                    z + offsetZ,
                    scale,
                    variant
            );
        }
    }

    // =====================================
    // FLOWERS ON TREE
    // =====================================

    private void createManyFlowers() {

        // Flowers on top of the canopy
        for (int i = 0; i < 35; i++) {

            float angle =
                    random.nextFloat() * 6.28318f;

            float radius =
                    2f + random.nextFloat() * 7f;

            float x =
                    (float) Math.cos(angle) * radius;

            float z =
                    (float) Math.sin(angle) * radius;

            float y =
                    18f + random.nextFloat() * 4f;

            createFlowerGroup(
                    x,
                    y,
                    z,
                    1 + random.nextInt(3)
            );
        }

        // Flowers on the sides
        for (int i = 0; i < 22; i++) {

            float angle =
                    random.nextFloat() * 6.28318f;

            float radius =
                    7f + random.nextFloat() * 2f;

            float x =
                    (float) Math.cos(angle) * radius;

            float z =
                    (float) Math.sin(angle) * radius;

            float y =
                    15f + random.nextFloat() * 6f;

            createFlowerGroup(
                    x,
                    y,
                    z,
                    1 + random.nextInt(2)
            );
        }

        // Smaller flowers among the leaves
        for (int i = 0; i < 15; i++) {

            float angle =
                    random.nextFloat() * 6.28318f;

            float radius =
                    random.nextFloat() * 6f;

            float x =
                    (float) Math.cos(angle) * radius;

            float z =
                    (float) Math.sin(angle) * radius;

            float y =
                    15f + random.nextFloat() * 6f;

            createFlowerGroup(
                    x,
                    y,
                    z,
                    1
            );
        }
    }

    // =====================================
    // CHERRY BLOSSOM TREE
    // =====================================

    private void createCherryBlossomTree() {

        createRoots();
        createTrunk();
        createBranches();

        // Cubic pink canopy
        for (int x = -10; x <= 10; x++) {

            for (int y = 14; y <= 23; y++) {

                for (int z = -9; z <= 9; z++) {

                    float distance =
                            (x * x) / 100f +
                            ((y - 18f) * (y - 18f)) / 30f +
                            (z * z) / 81f;

                    if (distance > 1.15f) {
                        continue;
                    }

                    // Small natural gaps in the canopy
                    if (random.nextFloat() < 0.09f) {
                        continue;
                    }

                    addLeaf(
                            x,
                            y,
                            z
                    );
                }
            }
        }

        createManyFlowers();

        // Flowers on the ground
        for (int i = 0; i < 12; i++) {

            float angle =
                    random.nextFloat() * 6.28318f;

            float radius =
                    5f + random.nextFloat() * 7f;

            float x =
                    (float) Math.cos(angle) * radius;

            float z =
                    (float) Math.sin(angle) * radius;

            createFlowerGroup(
                    x,
                    0.62f,
                    z,
                    1 + random.nextInt(2)
            );
        }
    }

    // =====================================
    // VOXEL HUMAN CHARACTER
    // =====================================

    private void createHuman() {

        float x = 8f;
        float z = 0f;

        Color skin = new Color(
                0.75f, 0.49f, 0.32f, 1f
        );

        Color shirt = new Color(
                0.22f, 0.38f, 0.66f, 1f
        );

        Color pants = new Color(
                0.20f, 0.22f, 0.27f, 1f
        );

        Color shoes = new Color(
                0.12f, 0.10f, 0.09f, 1f
        );

        Color hair = new Color(
                0.16f, 0.10f, 0.07f, 1f
        );

        Color eyes = new Color(
                0.08f, 0.06f, 0.04f, 1f
        );

        // Legs
        addBox(
                x - 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f,
                pants
        );

        addBox(
                x + 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f,
                pants
        );

        // Shoes
        addBox(
                x - 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f,
                shoes
        );

        addBox(
                x + 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f,
                shoes
        );

        // Body
        addBox(
                x, 2.25f, z,
                0.95f, 1.15f, 0.52f,
                shirt
        );

        // Arms
        addBox(
                x - 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f,
                shirt
        );

        addBox(
                x + 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f,
                shirt
        );

        // Hands
        addBox(
                x - 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f,
                skin
        );

        addBox(
                x + 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f,
                skin
        );

        // Head
        addBox(
                x, 3.25f, z,
                0.85f, 0.85f, 0.78f,
                skin
        );

        // Hair
        addBox(
                x, 3.72f, z,
                0.90f, 0.24f, 0.84f,
                hair
        );

        // Eyes
        addBox(
                x - 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f,
                eyes
        );

        addBox(
                x + 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f,
                eyes
        );
    }

    // =====================================
    // RENDER
    // =====================================

    @Override
    public void render() {

        Gdx.gl.glViewport(
                0,
                0,
                Gdx.graphics.getWidth(),
                Gdx.graphics.getHeight()
        );

        Gdx.gl.glClearColor(
                0.53f,
                0.72f,
                0.88f,
                1f
        );

        Gdx.gl.glClear(
                GL20.GL_COLOR_BUFFER_BIT |
                GL20.GL_DEPTH_BUFFER_BIT
        );

        camera.update();

        modelBatch.begin(camera);
        modelBatch.render(instances, environment);
        modelBatch.end();
    }

    // =====================================
    // DISPOSE
    // =====================================

    @Override
    public void dispose() {

        if (modelBatch != null) {
            modelBatch.dispose();
        }

        for (Model model : models) {
            model.dispose();
        }

        if (leafTexture != null) {
            leafTexture.dispose();
        }

        instances.clear();
        models.clear();
        modelCache.clear();
    }
            }
