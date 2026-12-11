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

    @Override
    public void create() {

        modelBatch = new ModelBatch();

        camera = new PerspectiveCamera(
            67,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        camera.position.set(27f, 22f, 34f);
        camera.lookAt(0f, 11f, 0f);
        camera.near = 0.1f;
        camera.far = 150f;
        camera.update();

        environment = new Environment();

        environment.set(
            new ColorAttribute(
                ColorAttribute.AmbientLight,
                0.78f, 0.78f, 0.78f, 1f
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

    // PINK PIXEL TEXTURE
    private void createLeafTexture() {

        Pixmap pixmap = new Pixmap(
            16, 16,
            Pixmap.Format.RGBA8888
        );

        Color[] pinks = {
            new Color(0.83f, 0.35f, 0.48f, 1f),
            new Color(0.92f, 0.48f, 0.59f, 1f),
            new Color(0.98f, 0.66f, 0.73f, 1f),
            new Color(1f, 0.81f, 0.85f, 1f),
            new Color(0.77f, 0.29f, 0.42f, 1f)
        };

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {

                int index =
                    Math.abs(x * 7 + y * 11 + x * y) % 5;

                pixmap.setColor(pinks[index]);
                pixmap.drawPixel(x, y);
            }
        }

        leafTexture = new Texture(pixmap);

        leafTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        pixmap.dispose();

        Material material = new Material(
            TextureAttribute.createDiffuse(leafTexture)
        );

        leafModel = builder.createBox(
            0.82f, 0.82f, 0.82f,
            material,
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal |
            VertexAttributes.Usage.TextureCoordinates
        );

        models.add(leafModel);
    }

    private void addLeaf(float x, float y, float z) {

        ModelInstance instance = new ModelInstance(leafModel);

        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // REUSABLE BOX MODELS
    private void addBox(
        float x, float y, float z,
        float width, float height, float depth,
        Color color
    ) {

        String key =
            color.toString() + "_" +
            width + "_" + height + "_" + depth;

        Model model = modelCache.get(key);

        if (model == null) {

            model = builder.createBox(
                width,
                height,
                depth,
                new Material(
                    ColorAttribute.createDiffuse(color)
                ),
                VertexAttributes.Usage.Position |
                VertexAttributes.Usage.Normal
            );

            modelCache.put(key, model);
            models.add(model);
        }

        ModelInstance instance = new ModelInstance(model);

        instance.transform.setToTranslation(x, y, z);

        instances.add(instance);
    }

    // GROUND
    private void createGround() {

        Color grass = new Color(0.30f, 0.45f, 0.21f, 1f);
        Color grass2 = new Color(0.36f, 0.50f, 0.25f, 1f);

        Color dirt = new Color(0.38f, 0.25f, 0.15f, 1f);
        Color dirt2 = new Color(0.29f, 0.19f, 0.12f, 1f);

        for (int x = -15; x <= 15; x++) {
            for (int z = -15; z <= 15; z++) {

                Color top = ((x + z) % 3 == 0)
                    ? grass2 : grass;

                addBox(
                    x, 0f, z,
                    1f, 1f, 1f, top
                );

                addBox(
                    x, -1f, z,
                    1f, 1f, 1f, dirt
                );

                if ((x + z) % 2 == 0) {
                    addBox(
                        x, -2f, z,
                        1f, 1f, 1f, dirt2
                    );
                }
            }
        }
    }

    // TREE ROOTS
    private void createRoots(Color dark, Color light) {

        addBox(-1f, 0.45f, 0f, 2.5f, 0.65f, 1f, dark);
        addBox(1f, 0.45f, 0f, 2.5f, 0.65f, 1f, light);

        addBox(0f, 0.45f, -1f, 1f, 0.65f, 2.5f, dark);
        addBox(0f, 0.45f, 1f, 1f, 0.65f, 2.5f, light);

        addBox(-2f, 0.35f, -1f, 1.5f, 0.45f, 0.8f, dark);
        addBox(2f, 0.35f, 1f, 1.5f, 0.45f, 0.8f, light);

        addBox(-1f, 0.35f, 2f, 0.8f, 0.45f, 1.5f, dark);
        addBox(1f, 0.35f, -2f, 0.8f, 0.45f, 1.5f, light);
    }

    // BRANCHES
    private void createBranches(Color trunk, Color light, Color dark) {

        // LEFT BRANCHES
        for (int i = 1; i <= 8; i++) {

            addBox(
                -i, 7f + i * 0.65f, 0f,
                1.25f, 0.85f, 0.9f,
                i % 2 == 0 ? light : trunk
            );
        }

        // RIGHT BRANCHES
        for (int i = 1; i <= 8; i++) {

            addBox(
                i, 8f + i * 0.55f, 0f,
                1.25f, 0.85f, 0.9f,
                i % 2 == 0 ? trunk : dark
            );
        }

        // FRONT BRANCHES
        for (int i = 1; i <= 7; i++) {

            addBox(
                0f, 8f + i * 0.65f, -i,
                0.9f, 0.85f, 1.25f,
                trunk
            );
        }

        // BACK BRANCHES
        for (int i = 1; i <= 7; i++) {

            addBox(
                0f, 8f + i * 0.65f, i,
                0.9f, 0.85f, 1.25f,
                light
            );
        }

        // SMALL BRANCHES
        addBox(-5f, 14f, -2f, 2f, 0.6f, 0.7f, dark);
        addBox(5f, 14f, 2f, 2f, 0.6f, 0.7f, trunk);

        addBox(-3f, 16f, 3f, 2f, 0.6f, 0.7f, light);
        addBox(3f, 16f, -3f, 2f, 0.6f, 0.7f, dark);
    }

    // ONE CHERRY BLOSSOM FLOWER
    private void createOneFlower(float x, float y, float z) {

        Color[] petals = {
            new Color(1f, 0.73f, 0.80f, 1f),
            new Color(0.98f, 0.61f, 0.72f, 1f),
            new Color(0.94f, 0.48f, 0.62f, 1f)
        };

        Color center =
            new Color(1f, 0.83f, 0.35f, 1f);

        Color petal = petals[random.nextInt(petals.length)];

        // Five individual petals
        addBox(x - 0.15f, y, z,
            0.20f, 0.12f, 0.16f, petal);

        addBox(x + 0.15f, y, z,
            0.20f, 0.12f, 0.16f, petal);

        addBox(x, y + 0.15f, z,
            0.16f, 0.12f, 0.20f, petal);

        addBox(x, y - 0.15f, z,
            0.16f, 0.12f, 0.20f, petal);

        addBox(x, y, z + 0.13f,
            0.16f, 0.12f, 0.16f, petal);

        // Flower center
        addBox(x, y, z + 0.20f,
            0.09f, 0.09f, 0.09f, center);
    }

    // GROUPS OF 1 TO 5 FLOWERS
    private void createFlowerGroup(
        float x, float y, float z,
        int count
    ) {

        for (int i = 0; i < count; i++) {

            float offsetX =
                (random.nextFloat() - 0.5f) * 0.55f;

            float offsetY =
                (random.nextFloat() - 0.5f) * 0.40f;

            float offsetZ =
                (random.nextFloat() - 0.5f) * 0.55f;

            createOneFlower(
                x + offsetX,
                y + offsetY,
                z + offsetZ
            );
        }
    }

    // FLOWERS ON BRANCHES AND CANOPY
    private void createManyFlowers() {

        // Flowers sitting on branches
        for (int i = 0; i < 65; i++) {

            float x = random.nextFloat() * 16f - 8f;
            float z = random.nextFloat() * 14f - 7f;
            float y = 12f + random.nextFloat() * 7f;

            int count = 1 + random.nextInt(5);

            createFlowerGroup(x, y, z, count);
        }

        // Flowers on the front and back
        for (int i = 0; i < 45; i++) {

            float x = random.nextFloat() * 18f - 9f;
            float y = 14f + random.nextFloat() * 8f;

            float z = random.nextBoolean() ? -8.5f : 8.5f;

            createFlowerGroup(
                x, y, z,
                1 + random.nextInt(5)
            );
        }

        // Flowers on the left and right
        for (int i = 0; i < 45; i++) {

            float z = random.nextFloat() * 16f - 8f;
            float y = 14f + random.nextFloat() * 8f;

            float x = random.nextBoolean() ? -9.5f : 9.5f;

            createFlowerGroup(
                x, y, z,
                1 + random.nextInt(5)
            );
        }

        // Extra overlapping flower clusters
        for (int i = 0; i < 45; i++) {

            float x = random.nextFloat() * 18f - 9f;
            float z = random.nextFloat() * 16f - 8f;
            float y = 15f + random.nextFloat() * 7f;

            createFlowerGroup(
                x, y, z,
                2 + random.nextInt(4)
            );
        }
    }

    // CHERRY BLOSSOM TREE
    private void createCherryBlossomTree() {

        Color trunkDark =
            new Color(0.23f, 0.13f, 0.075f, 1f);

        Color trunk =
            new Color(0.34f, 0.21f, 0.12f, 1f);

        Color trunkLight =
            new Color(0.45f, 0.29f, 0.17f, 1f);

        // Tall 14-block trunk
        for (int y = 1; y <= 14; y++) {

            float width = y > 10 ? 0.9f : 1.3f;

            addBox(
                0f, y, 0f,
                width, 1f, width,
                y % 3 == 0 ? trunkLight : trunk
            );
        }

        // Wide roots
        createRoots(trunkDark, trunkLight);

        // Large branches in four directions
        createBranches(trunk, trunkLight, trunkDark);

        // Wide and tall canopy
        for (float y = 14f; y <= 23f; y += 1.1f) {

            for (float x = -10f; x <= 10f; x += 1.25f) {

                for (float z = -9f; z <= 9f; z += 1.25f) {

                    float dx = x / 10f;
                    float dy = (y - 18.5f) / 5.5f;
                    float dz = z / 9f;

                    float distance =
                        dx * dx + dy * dy + dz * dz;

                    if (distance > 1.0f) {
                        continue;
                    }

                    // Small natural openings
                    if (random.nextFloat() < 0.13f) {
                        continue;
                    }

                    // Irregular leaf positions
                    float offsetX =
                        (random.nextFloat() - 0.5f) * 0.25f;

                    float offsetZ =
                        (random.nextFloat() - 0.5f) * 0.25f;

                    addLeaf(
                        x + offsetX,
                        y,
                        z + offsetZ
                    );
                }
            }
        }

        // Additional flowers attached around branches
        createManyFlowers();
    }

    // SMALL HUMAN CHARACTER
    private void createHuman() {

        float px = 7f;
        float pz = 0f;

        Color skin =
            new Color(0.78f, 0.53f, 0.35f, 1f);

        Color hair =
            new Color(0.14f, 0.09f, 0.06f, 1f);

        Color shirt =
            new Color(0.16f, 0.32f, 0.55f, 1f);

        Color pants =
            new Color(0.19f, 0.21f, 0.25f, 1f);

        Color shoes =
            new Color(0.10f, 0.09f, 0.08f, 1f);

        Color eyes =
            new Color(0.04f, 0.03f, 0.02f, 1f);

        // Shoes
        addBox(px - 0.3f, 0.55f, pz,
            0.4f, 0.25f, 0.55f, shoes);

        addBox(px + 0.3f, 0.55f, pz,
            0.4f, 0.25f, 0.55f, shoes);

        // Legs
        addBox(px - 0.3f, 1.15f, pz,
            0.35f, 0.95f, 0.4f, pants);

        addBox(px + 0.3f, 1.15f, pz,
            0.35f, 0.95f, 0.4f, pants);

        // Body
        addBox(px, 2.15f, pz,
            0.85f, 1.05f, 0.5f, shirt);

        // Arms
        addBox(px - 0.62f, 2.15f, pz,
            0.28f, 0.85f, 0.35f, shirt);

        addBox(px + 0.62f, 2.15f, pz,
            0.28f, 0.85f, 0.35f, shirt);

        // Hands
        addBox(px - 0.62f, 1.65f, pz,
            0.25f, 0.25f, 0.3f, skin);

        addBox(px + 0.62f, 1.65f, pz,
            0.25f, 0.25f, 0.3f, skin);

        // Head
        addBox(px, 3.05f, pz,
            0.70f, 0.70f, 0.65f, skin);

        // Hair
        addBox(px, 3.42f, pz,
            0.74f, 0.20f, 0.68f, hair);

        // Eyes
        addBox(px - 0.15f, 3.08f, pz + 0.33f,
            0.08f, 0.09f, 0.05f, eyes);

        addBox(px + 0.15f, 3.08f, pz + 0.33f,
            0.08f, 0.09f, 0.05f, eyes);
    }

    @Override
    public void render() {

        Gdx.gl.glViewport(
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);

        Gdx.gl.glClearColor(
            0.53f, 0.76f, 0.94f, 1f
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

    @Override
    public void resize(int width, int height) {

        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }

    @Override
    public void dispose() {

        modelBatch.dispose();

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
