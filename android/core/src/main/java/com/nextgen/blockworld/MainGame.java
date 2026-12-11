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

    private Texture[] leafTextures = new Texture[3];
    private Model[] leafModels = new Model[3];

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
                        new Color(0.58f, 0.58f, 0.58f, 1f)
                )
        );

        environment.add(
                new DirectionalLight().set(
                        0.85f, 0.82f, 0.78f,
                        -1f, -0.8f, -0.5f
                )
        );

        createLeafTextures();
        createGround();
        createCherryBlossomTree();
        createHuman();
    }

    // =====================================
    // PIXEL LEAF TEXTURES
    // =====================================

    private void createLeafTextures() {

        Color[][] palettes = {
                {
                        new Color(0.94f, 0.55f, 0.66f, 1f),
                        new Color(1f, 0.75f, 0.81f, 1f),
                        new Color(0.78f, 0.34f, 0.47f, 1f),
                        new Color(0.99f, 0.87f, 0.89f, 1f)
                },
                {
                        new Color(0.77f, 0.36f, 0.48f, 1f),
                        new Color(0.91f, 0.53f, 0.63f, 1f),
                        new Color(0.58f, 0.25f, 0.35f, 1f),
                        new Color(0.84f, 0.65f, 0.68f, 1f)
                },
                {
                        new Color(0.96f, 0.77f, 0.81f, 1f),
                        new Color(1f, 0.89f, 0.91f, 1f),
                        new Color(0.84f, 0.56f, 0.65f, 1f),
                        new Color(0.73f, 0.40f, 0.49f, 1f)
                }
        };

        for (int type = 0; type < 3; type++) {

            Pixmap pixmap = new Pixmap(
                    16, 16,
                    Pixmap.Format.RGBA8888
            );

            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {

                    int pattern = (x * 7 + y * 11 + x * y) % 17;

                    int shade;

                    if (pattern < 5) {
                        shade = 0;
                    } else if (pattern < 11) {
                        shade = 1;
                    } else if (pattern < 15) {
                        shade = 2;
                    } else {
                        shade = 3;
                    }

                    pixmap.setColor(palettes[type][shade]);
                    pixmap.drawPixel(x, y);
                }
            }

            leafTextures[type] = new Texture(pixmap);

            leafTextures[type].setFilter(
                    Texture.TextureFilter.Nearest,
                    Texture.TextureFilter.Nearest
            );

            pixmap.dispose();

            Material material = new Material(
                    TextureAttribute.createDiffuse(leafTextures[type])
            );

            leafModels[type] = builder.createBox(
                    0.82f,
                    0.82f,
                    0.82f,
                    material,
                    ATTRIBUTES
            );

            models.add(leafModels[type]);
        }
    }

    private void addLeaf(float x, float y, float z, int type) {

        ModelInstance instance =
                new ModelInstance(leafModels[type]);

        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // =====================================
    // CUBIC BOX SYSTEM
    // =====================================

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

    private void addRotatedBox(
            float x, float y, float z,
            float width, float height, float depth,
            float rotation, Color color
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
        instance.transform.rotate(Vector3.Y, rotation);

        instances.add(instance);
    }

    // =====================================
    // GROUND
    // =====================================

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

    // =====================================
    // ROOTS
    // =====================================

    private void createRoots() {

        Color darkBrown =
                new Color(0.25f, 0.15f, 0.09f, 1f);

        Color brown =
                new Color(0.39f, 0.24f, 0.14f, 1f);

        for (int direction = 0; direction < 8; direction++) {

            double angle =
                    Math.PI * 2.0 * direction / 8.0;

            float dx = (float) Math.cos(angle);
            float dz = (float) Math.sin(angle);

            for (int step = 1; step <= 4; step++) {

                float distance = step * 0.75f;

                addBox(
                        dx * distance,
                        0.43f,
                        dz * distance,
                        step == 1 ? 1f : 0.72f,
                        0.48f,
                        step == 1 ? 1f : 0.72f,
                        step % 2 == 0 ? darkBrown : brown
                );
            }
        }
    }

    // =====================================
    // TRUNK
    // =====================================

    private void createTrunk() {

        Color[] trunkColors = {
                new Color(0.29f, 0.17f, 0.10f, 1f),
                new Color(0.40f, 0.25f, 0.15f, 1f),
                new Color(0.47f, 0.30f, 0.18f, 1f)
        };

        for (int y = 0; y < 14; y++) {

            addBox(
                    0, y + 1, 0,
                    1.4f, 1f, 1.4f,
                    trunkColors[y % 3]
            );
        }
    }

    // =====================================
    // BRANCHES
    // =====================================

    private void createBranches() {

        Color branch =
                new Color(0.35f, 0.22f, 0.13f, 1f);

        for (int direction = 0; direction < 8; direction++) {

            double angle =
                    Math.PI * 2.0 * direction / 8.0;

            float dx = (float) Math.cos(angle);
            float dz = (float) Math.sin(angle);

            for (int step = 1; step <= 7; step++) {

                float distance = step * 0.85f;

                addBox(
                        dx * distance,
                        9f + step * 0.55f,
                        dz * distance,
                        0.85f, 0.75f, 0.85f,
                        branch
                );
            }
        }
    }

    // =====================================
    // FIVE-PETAL CHERRY BLOSSOM FLOWER
    // =====================================

    private void createOneFlower(
            float x, float y, float z,
            float scale, int variant
    ) {

        Color[] petalColors = {
                new Color(1f, 0.72f, 0.80f, 1f),
                new Color(0.96f, 0.87f, 0.89f, 1f),
                new Color(0.78f, 0.39f, 0.51f, 1f)
        };

        Color petal = petalColors[variant];

        Color center =
                new Color(0.94f, 0.66f, 0.16f, 1f);

        float radius = 0.23f * scale;

        for (int i = 0; i < 5; i++) {

            float angle =
                    (float) (Math.PI * 2 * i / 5);

            float px =
                    x + (float) Math.cos(angle) * radius;

            float pz =
                    z + (float) Math.sin(angle) * radius;

            Color color = petal;

            if (i == 2) {
                color = new Color(
                        1f, 0.89f, 0.91f, 1f
                );
            }

            addRotatedBox(
                    px,
                    y,
                    pz,
                    0.34f * scale,
                    0.13f * scale,
                    0.24f * scale,
                    -angle * 57.2958f,
                    color
            );
        }

        addBox(
                x,
                y + 0.10f * scale,
                z,
                0.19f * scale,
                0.16f * scale,
                0.19f * scale,
                center
        );
    }

    // =====================================
    // FLOWER GROUPS
    // =====================================

    private void createFlowerGroup(
            float x, float y, float z,
            int count
    ) {

        for (int i = 0; i < count; i++) {

            float offsetX =
                    (random.nextFloat() - 0.5f) * 0.5f;

            float offsetZ =
                    (random.nextFloat() - 0.5f) * 0.5f;

            float scale =
                    0.75f + random.nextFloat() * 0.4f;

            createOneFlower(
                    x + offsetX,
                    y + random.nextFloat() * 0.05f,
                    z + offsetZ,
                    scale,
                    random.nextInt(3)
            );
        }
    }

    // =====================================
    // CHERRY BLOSSOM TREE CANOPY
    // =====================================

    private void createCanopy() {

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

                    // Dense foliage with a few natural gaps
                    if (random.nextFloat() < 0.045f) {
                        continue;
                    }

                    int type;

                    // Darker leaves in the lower canopy
                    if (y <= 17) {
                        type = 1;
                    } else {
                        type = random.nextInt(3);
                    }

                    addLeaf(x, y, z, type);
                }
            }
        }
    }

    // =====================================
    // FLOWERS ON TREE AND GROUND
    // =====================================

    private void createTreeFlowers() {

        for (int i = 0; i < 40; i++) {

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
                    x, y, z,
                    1 + random.nextInt(2)
            );
        }

        for (int i = 0; i < 18; i++) {

            float angle =
                    random.nextFloat() * 6.28318f;

            float radius =
                    7f + random.nextFloat() * 2f;

            float x =
                    (float) Math.cos(angle) * radius;

            float z =
                    (float) Math.sin(angle) * radius;

            float y =
                    15f + random.nextFloat() * 5f;

            createFlowerGroup(
                    x, y, z,
                    1 + random.nextInt(2)
            );
        }

        // Flowers scattered around the tree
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
                    x, 0.62f, z, 1
            );
        }
    }

    private void createCherryBlossomTree() {

        createRoots();
        createTrunk();
        createBranches();
        createCanopy();
        createTreeFlowers();
    }

    // =====================================
    // VOXEL HUMAN
    // =====================================

    private void createHuman() {

        float x = 8f;
        float z = 0f;

        Color skin =
                new Color(0.75f, 0.49f, 0.32f, 1f);

        Color shirt =
                new Color(0.22f, 0.38f, 0.66f, 1f);

        Color pants =
                new Color(0.20f, 0.22f, 0.27f, 1f);

        Color shoes =
                new Color(0.12f, 0.10f, 0.09f, 1f);

        Color hair =
                new Color(0.16f, 0.10f, 0.07f, 1f);

        Color eyes =
                new Color(0.08f, 0.06f, 0.04f, 1f);

        // Legs
        addBox(x - 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f, pants);

        addBox(x + 0.24f, 1.15f, z,
                0.38f, 1.2f, 0.42f, pants);

        // Shoes
        addBox(x - 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f, shoes);

        addBox(x + 0.24f, 0.56f, z + 0.06f,
                0.43f, 0.25f, 0.55f, shoes);

        // Body
        addBox(x, 2.25f, z,
                0.95f, 1.15f, 0.52f, shirt);

        // Arms
        addBox(x - 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f, shirt);

        addBox(x + 0.68f, 2.25f, z,
                0.32f, 1.05f, 0.38f, shirt);

        // Hands
        addBox(x - 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f, skin);

        addBox(x + 0.68f, 1.67f, z,
                0.30f, 0.28f, 0.32f, skin);

        // Head
        addBox(x, 3.25f, z,
                0.85f, 0.85f, 0.78f, skin);

        // Hair
        addBox(x, 3.72f, z,
                0.90f, 0.24f, 0.84f, hair);

        // Eyes
        addBox(x - 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f, eyes);

        addBox(x + 0.19f, 3.32f, z + 0.40f,
                0.09f, 0.10f, 0.06f, eyes);
    }

    // =====================================
    // RENDER
    // =====================================

    @Override
    public void render() {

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

        for (Texture texture : leafTextures) {
            if (texture != null) {
                texture.dispose();
            }
        }

        instances.clear();
        models.clear();
        modelCache.clear();
    }
                    }
