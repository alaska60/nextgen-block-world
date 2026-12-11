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

    @Override
    public void create() {

        modelBatch = new ModelBatch();

        camera = new PerspectiveCamera(
            67,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        camera.position.set(12f, 10f, 18f);
        camera.lookAt(1f, 3.5f, 0f);
        camera.near = 0.1f;
        camera.far = 100f;
        camera.update();

        environment = new Environment();

        environment.set(
            new ColorAttribute(
                ColorAttribute.AmbientLight,
                0.75f, 0.75f, 0.75f, 1f
            )
        );

        environment.add(
            new DirectionalLight().set(
                1f, 0.95f, 0.85f,
                -1f, -0.8f, -0.5f
            )
        );

        createLeafTexture();

        createGround();
        createCherryBlossomTree();
        createHuman();
    }

    // PIXEL-STYLE CHERRY BLOSSOM TEXTURE
    private void createLeafTexture() {

        Pixmap pixmap = new Pixmap(
            16, 16,
            Pixmap.Format.RGBA8888
        );

        Random random = new Random(25);

        Color[] pinks = {
            new Color(0.82f, 0.32f, 0.46f, 1f),
            new Color(0.91f, 0.45f, 0.57f, 1f),
            new Color(0.97f, 0.63f, 0.70f, 1f),
            new Color(1.00f, 0.78f, 0.83f, 1f),
            new Color(0.75f, 0.27f, 0.40f, 1f)
        };

        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {

                int pattern =
                    Math.abs((x / 2) * 7 + (y / 2) * 11) % 5;

                int variation = random.nextInt(3);

                int index = (pattern + variation) % pinks.length;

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

        Material leafMaterial = new Material(
            TextureAttribute.createDiffuse(leafTexture)
        );

        leafModel = builder.createBox(
            0.78f, 0.78f, 0.78f,
            leafMaterial,
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal |
            VertexAttributes.Usage.TextureCoordinates
        );

        models.add(leafModel);
    }

    private void addLeafCube(float x, float y, float z) {

        ModelInstance instance = new ModelInstance(leafModel);

        instance.transform.setToTranslation(
            x, y, z
        );

        instances.add(instance);
    }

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

        instance.transform.setToTranslation(
            x, y, z
        );

        instances.add(instance);
    }

    // GROUND
    private void createGround() {

        Color grass = new Color(0.30f, 0.48f, 0.20f, 1f);
        Color grass2 = new Color(0.38f, 0.53f, 0.25f, 1f);

        Color dirt = new Color(0.38f, 0.25f, 0.14f, 1f);
        Color dirt2 = new Color(0.30f, 0.19f, 0.11f, 1f);

        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {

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

    // CHERRY BLOSSOM TREE
    private void createCherryBlossomTree() {

        Color trunkDark =
            new Color(0.25f, 0.14f, 0.075f, 1f);

        Color trunk =
            new Color(0.36f, 0.22f, 0.12f, 1f);

        Color trunkLight =
            new Color(0.46f, 0.30f, 0.17f, 1f);

        // Main trunk
        for (int y = 1; y <= 6; y++) {

            addBox(
                0f, y, 0f,
                1f, 1f, 1f,
                trunk
            );
        }

        // Roots
        addBox(-1f, 0.5f, 0f, 1f, 1f, 1f, trunkDark);
        addBox(1f, 0.5f, 0f, 1f, 1f, 1f, trunkDark);
        addBox(0f, 0.5f, -1f, 1f, 1f, 1f, trunk);
        addBox(0f, 0.5f, 1f, 1f, 1f, 1f, trunk);

        // Left branches
        addBox(-1f, 3f, 0f, 1f, 1f, 1f, trunkLight);
        addBox(-2f, 4f, 0f, 1f, 1f, 1f, trunk);
        addBox(-3f, 5f, 0f, 1f, 1f, 1f, trunkDark);

        // Right branches
        addBox(1f, 3f, 0f, 1f, 1f, 1f, trunkLight);
        addBox(2f, 4f, 0f, 1f, 1f, 1f, trunk);
        addBox(3f, 5f, 0f, 1f, 1f, 1f, trunkDark);

        // Front and back branches
        addBox(0f, 4f, -1f, 1f, 1f, 1f, trunkLight);
        addBox(0f, 5f, -2f, 1f, 1f, 1f, trunk);

        addBox(0f, 4f, 1f, 1f, 1f, 1f, trunkLight);
        addBox(0f, 5f, 2f, 1f, 1f, 1f, trunk);

        // Upper branches
        addBox(-2f, 6f, -1f, 1f, 1f, 1f, trunkLight);
        addBox(2f, 6f, 1f, 1f, 1f, 1f, trunkLight);
        addBox(0f, 6f, 0f, 1f, 1f, 1f, trunk);

        // Wide irregular canopy
        for (int x = -5; x <= 5; x++) {

            for (int y = 4; y <= 11; y++) {

                for (int z = -5; z <= 5; z++) {

                    float dx = x / 5.2f;
                    float dy = (y - 7.5f) / 3.8f;
                    float dz = z / 5.2f;

                    float distance =
                        dx * dx + dy * dy + dz * dz;

                    if (distance > 1.08f) {
                        continue;
                    }

                    // Small gaps create an irregular outline
                    int pattern =
                        Math.abs(x * 17 + y * 11 + z * 13) % 13;

                    if (distance > 0.78f && pattern == 0) {
                        continue;
                    }

                    // Keep trunk visible
                    if (x == 0 && z == 0 && y <= 6) {
                        continue;
                    }

                    float offsetX =
                        ((x * 7 + z * 3) % 3) * 0.06f;

                    float offsetZ =
                        ((z * 5 + y * 2) % 3) * 0.06f;

                    addLeafCube(
                        x * 0.82f + offsetX,
                        y,
                        z * 0.82f + offsetZ
                    );
                }
            }
        }
    }

    // HUMAN CHARACTER
    private void createHuman() {

        float px = 4f;
        float pz = 0f;

        Color skin = new Color(0.78f, 0.53f, 0.35f, 1f);
        Color hair = new Color(0.16f, 0.10f, 0.07f, 1f);

        Color shirt = new Color(0.16f, 0.32f, 0.55f, 1f);
        Color shirtLight = new Color(0.22f, 0.42f, 0.66f, 1f);

        Color pants = new Color(0.20f, 0.22f, 0.26f, 1f);
        Color shoes = new Color(0.12f, 0.10f, 0.09f, 1f);

        Color eyes = new Color(0.05f, 0.04f, 0.03f, 1f);

        // Shoes
        addBox(px - 0.35f, 0.65f, pz + 0.12f,
            0.55f, 0.30f, 0.75f, shoes);

        addBox(px + 0.35f, 0.65f, pz + 0.12f,
            0.55f, 0.30f, 0.75f, shoes);

        // Legs
        addBox(px - 0.35f, 1.35f, pz,
            0.48f, 1.15f, 0.55f, pants);

        addBox(px + 0.35f, 1.35f, pz,
            0.48f, 1.15f, 0.55f, pants);

        // Body
        addBox(px, 2.65f, pz,
            1.25f, 1.35f, 0.65f, shirt);

        // Shirt detail
        addBox(px, 2.65f, pz + 0.34f,
            0.12f, 1.05f, 0.05f, shirtLight);

        // Arms
        addBox(px - 0.90f, 2.65f, pz,
            0.45f, 1.20f, 0.55f, shirt);

        addBox(px + 0.90f, 2.65f, pz,
            0.45f, 1.20f, 0.55f, shirt);

        // Hands
        addBox(px - 0.90f, 1.95f, pz,
            0.38f, 0.38f, 0.42f, skin);

        addBox(px + 0.90f, 1.95f, pz,
            0.38f, 0.38f, 0.42f, skin);

        // Head
        addBox(px, 3.85f, pz,
            0.95f, 0.95f, 0.85f, skin);

        // Hair
        addBox(px, 4.35f, pz,
            1.00f, 0.30f, 0.90f, hair);

        addBox(px - 0.40f, 4.10f, pz,
            0.18f, 0.40f, 0.85f, hair);

        addBox(px + 0.40f, 4.10f, pz,
            0.18f, 0.40f, 0.85f, hair);

        // Eyes
        addBox(px - 0.20f, 3.95f, pz + 0.44f,
            0.10f, 0.12f, 0.06f, eyes);

        addBox(px + 0.20f, 3.95f, pz + 0.44f,
            0.10f, 0.12f, 0.06f, eyes);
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
