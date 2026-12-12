package com.nextgen.blockworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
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
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;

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

        camera.position.set(28, 23, 37);
        camera.lookAt(0, 8, 0);
        camera.near = 0.1f;
        camera.far = 150f;
        camera.update();

        environment = new Environment();

        environment.set(ColorAttribute.createAmbient(
                new Color(0.38f, 0.38f, 0.38f, 1f)
        ));

        environment.add(new DirectionalLight().set(
                1.0f, 0.95f, 0.90f,
                -0.5f, -1.0f, -0.35f
        ));

        createLeafTexture();
        createGround();
        createCherryBlossomTree();
        createHuman();
    }

    // PIXEL-STYLE CHERRY BLOSSOM LEAVES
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

        Material leafMaterial = new Material(
                TextureAttribute.createDiffuse(leafTexture),
                ColorAttribute.createDiffuse(Color.WHITE)
        );

        leafModel = builder.createBox(
                0.85f,
                0.85f,
                0.85f,
                leafMaterial,
                LEAF_ATTRIBUTES
        );

        models.add(leafModel);
    }

    // VOXEL GROUND
    private void createGround() {

        addBox(0, 0, 0, 32, 1, 32,
                new Color(0.30f, 0.42f, 0.23f, 1f));

        addBox(0, -1, 0, 32, 1, 32,
                new Color(0.35f, 0.24f, 0.15f, 1f));

        addBox(0, -2, 0, 32, 1, 32,
                new Color(0.24f, 0.16f, 0.11f, 1f));
    }

    // REUSABLE VOXEL CUBE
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

    // TEXTURED VOXEL LEAF
    private void addLeaf(float x, float y, float z) {

        ModelInstance leaf = new ModelInstance(leafModel);
        leaf.transform.setToTranslation(x, y, z);
        instances.add(leaf);
    }

    // DENSE LEAF CLUSTER
    private void createLeafCluster(
            float centerX,
            float centerY,
            float centerZ
    ) {

        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -2; z <= 2; z++) {

                    float distance =
                            x * x + y * y + z * z;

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

    // CHERRY BLOSSOM VOXEL TREE
    private void createCherryBlossomTree() {

        Color darkBrown =
                new Color(0.22f, 0.10f, 0.05f, 1f);

        Color brown =
                new Color(0.36f, 0.19f, 0.09f, 1f);

        Color lightBrown =
                new Color(0.48f, 0.29f, 0.16f, 1f);

        // Main trunk
        addBox(0, 2.8f, 0,
                1.5f, 5.5f, 1.5f, brown);

        addBox(0, 5.3f, 0,
                1.1f, 2.0f, 1.1f, lightBrown);

        addBox(0, 1.0f, 0,
                1.8f, 1.0f, 1.8f, darkBrown);

        // Cubic spreading roots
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

        // Cubic branches
        addBox(-1.7f, 5.4f, 0,
                3.8f, 0.65f, 0.65f, brown);

        addBox(1.5f, 6.0f, 0,
                3.2f, 0.55f, 0.55f, darkBrown);

        addBox(0, 6.0f, -1.6f,
                0.55f, 0.55f, 3.5f, lightBrown);

        addBox(0, 6.5f, 1.5f,
                0.55f, 0.55f, 3.0f, brown);

        // Smaller visible branches
        addBox(-2.7f, 6.6f, 0,
                0.55f, 0.55f, 1.8f, darkBrown);

        addBox(2.7f, 7.0f, 0,
                0.55f, 0.55f, 1.8f, brown);

        addBox(0, 7.0f, -2.8f,
                1.8f, 0.55f, 0.55f, lightBrown);

        addBox(0, 7.2f, 2.8f,
                1.8f, 0.55f, 0.55f, darkBrown);

        // Pink pixel leaf canopy
        createLeafCluster(-2.4f, 8.0f, 0);
        createLeafCluster(2.4f, 8.2f, 0);
        createLeafCluster(0, 8.5f, -2.4f);
        createLeafCluster(0, 8.5f, 2.4f);
        createLeafCluster(0, 10.0f, 0);
        createLeafCluster(-1.5f, 9.4f, -1.5f);
        createLeafCluster(1.5f, 9.4f, 1.5f);

        // Five-petal flowers with golden centers
        createFlower(-2.5f, 9.0f, 1.0f);
        createFlower(2.4f, 9.1f, -1.0f);
        createFlower(0.5f, 10.8f, 1.5f);
        createFlower(-1.5f, 10.5f, -1.5f);
        createFlower(1.8f, 8.5f, 1.8f);
        createFlower(-2.0f, 8.0f, -1.0f);
    }

    // FIVE PINK PETALS + GOLDEN YELLOW CENTER + POLLEN
    private void createFlower(
            float x, float y, float z
    ) {

        Color pink =
                new Color(0.96f, 0.48f, 0.66f, 1f);

        Color lightPink =
                new Color(1.00f, 0.76f, 0.84f, 1f);

        Color palePink =
                new Color(1.00f, 0.89f, 0.93f, 1f);

        Color gold =
                new Color(1.00f, 0.65f, 0.02f, 1f);

        Color yellow =
                new Color(1.00f, 0.88f, 0.16f, 1f);

        // Five petals arranged around the center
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

        // Large golden-yellow flower center
        addBox(x, y, z + 0.12f,
                0.19f, 0.19f, 0.18f, gold);

        // Bright pollen details
        addBox(x - 0.05f, y + 0.04f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);

        addBox(x + 0.05f, y + 0.04f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);

        addBox(x, y - 0.05f, z + 0.24f,
                0.045f, 0.045f, 0.045f, yellow);
    }

    // VOXEL HUMAN CHARACTER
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

    @Override
    public void dispose() {

        if (modelBatch != null) {
            modelBatch.dispose();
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
