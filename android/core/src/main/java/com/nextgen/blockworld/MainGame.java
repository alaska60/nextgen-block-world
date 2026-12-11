package com.nextgen.blockworld;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;

import java.util.HashMap;
import java.util.Map;

public class MainGame extends ApplicationAdapter {

private PerspectiveCamera camera;
private ModelBatch modelBatch;
private Environment environment;

private final Array<ModelInstance> instances = new Array<>();
private final Array<Model> models = new Array<>();
private final Map<String, Model> modelCache = new HashMap<>();

private final ModelBuilder builder = new ModelBuilder();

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
    camera.lookAt(0, 8, 0);
    camera.near = 0.1f;
    camera.far = 150f;
    camera.update();

    environment = new Environment();

    environment.set(ColorAttribute.createAmbient(
            new Color(0.72f, 0.72f, 0.72f, 1f)
    ));

    environment.add(new DirectionalLight().set(
            0.9f, 0.9f, 0.9f,
            -1f, -0.8f, -0.5f
    ));

    createGround();
    createCherryBlossomTree();
    createHuman();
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

// CHERRY BLOSSOM TREE
private void createCherryBlossomTree() {

    Color trunkDark = new Color(0.28f, 0.14f, 0.07f, 1f);
    Color trunkBrown = new Color(0.40f, 0.22f, 0.11f, 1f);
    Color trunkLight = new Color(0.52f, 0.31f, 0.17f, 1f);

    Color pinkDark = new Color(0.72f, 0.25f, 0.43f, 1f);
    Color pink = new Color(0.91f, 0.43f, 0.60f, 1f);
    Color pinkLight = new Color(1f, 0.68f, 0.76f, 1f);
    Color pinkWhite = new Color(1f, 0.84f, 0.87f, 1f);

    Color flowerYellow = new Color(1f, 0.78f, 0.12f, 1f);

    // Main trunk
    addBox(0, 2.8f, 0, 1.5f, 5.5f, 1.5f, trunkBrown);
    addBox(0, 5.3f, 0, 1.1f, 2.0f, 1.1f, trunkLight);
    addBox(0, 1.0f, 0, 1.8f, 1.0f, 1.8f, trunkDark);

    // Cubic roots
    addBox(-1.3f, 0.55f, 0, 2.8f, 0.55f, 0.65f, trunkBrown);
    addBox(1.3f, 0.55f, 0, 2.8f, 0.55f, 0.65f, trunkBrown);
    addBox(0, 0.55f, -1.3f, 0.65f, 0.55f, 2.8f, trunkDark);
    addBox(0, 0.55f, 1.3f, 0.65f, 0.55f, 2.8f, trunkBrown);

    addBox(-2.1f, 0.55f, 0, 1.5f, 0.4f, 0.45f, trunkLight);
    addBox(2.1f, 0.55f, 0, 1.5f, 0.4f, 0.45f, trunkDark);
    addBox(0, 0.55f, -2.1f, 0.45f, 0.4f, 1.5f, trunkBrown);
    addBox(0, 0.55f, 2.1f, 0.45f, 0.4f, 1.5f, trunkLight);

    // Cubic branches
    addBox(-1.7f, 5.4f, 0, 3.8f, 0.65f, 0.65f, trunkBrown);
    addBox(1.5f, 6.0f, 0, 3.2f, 0.55f, 0.55f, trunkDark);
    addBox(0, 6.0f, -1.6f, 0.55f, 0.55f, 3.5f, trunkLight);
    addBox(0, 6.5f, 1.5f, 0.55f, 0.55f, 3.0f, trunkBrown);

    // Smaller branches
    addBox(-2.5f, 6.2f, 0, 1.7f, 0.35f, 0.35f, trunkLight);
    addBox(2.4f, 6.5f, 0, 1.7f, 0.35f, 0.35f, trunkBrown);
    addBox(0, 6.7f, -2.4f, 0.35f, 0.35f, 1.7f, trunkDark);
    addBox(0, 7.0f, 2.3f, 0.35f, 0.35f, 1.7f, trunkLight);

    // Dense cubic pink canopy
    createLeafCluster(-2.4f, 8.0f, 0, pink, pinkDark, pinkLight);
    createLeafCluster(2.4f, 8.2f, 0, pinkLight, pink, pinkDark);
    createLeafCluster(0, 8.5f, -2.4f, pink, pinkDark, pinkLight);
    createLeafCluster(0, 8.5f, 2.4f, pinkLight, pink, pinkDark);
    createLeafCluster(0, 10.0f, 0, pinkLight, pink, pinkDark);
    createLeafCluster(-1.5f, 9.4f, -1.5f, pink, pinkLight, pinkDark);
    createLeafCluster(1.5f, 9.4f, 1.5f, pinkLight, pink, pinkDark);

    // Separate flowers
    createFlower(-2.5f, 9.0f, 1.0f, pinkWhite, flowerYellow);
    createFlower(2.4f, 9.1f, -1.0f, pinkLight, flowerYellow);
    createFlower(0.5f, 10.8f, 1.5f, pinkWhite, flowerYellow);
    createFlower(-1.5f, 10.5f, -1.5f, pinkLight, flowerYellow);
    createFlower(1.8f, 8.5f, 1.8f, pinkWhite, flowerYellow);
    createFlower(-2.0f, 8.0f, -1.0f, pinkLight, flowerYellow);
}

private void createLeafCluster(
        float centerX,
        float centerY,
        float centerZ,
        Color base,
        Color dark,
        Color light
) {
    float size = 0.85f;

    for (int x = -2; x <= 2; x++) {
        for (int y = -1; y <= 1; y++) {
            for (int z = -2; z <= 2; z++) {

                float distance =
                        x * x + y * y + z * z;

                if (distance > 7) {
                    continue;
                }

                int shade = Math.abs(x * 7 + y * 5 + z * 3) % 3;

                Color selected;

                if (shade == 0) {
                    selected = dark;
                } else if (shade == 1) {
                    selected = light;
                } else {
                    selected = base;
                }

                addBox(
                        centerX + x * 0.78f,
                        centerY + y * 0.78f,
                        centerZ + z * 0.78f,
                        size,
                        size,
                        size,
                        selected
                );
            }
        }
    }
}

// Five-petal voxel flowers with yellow centers
private void createFlower(
        float x,
        float y,
        float z,
        Color petal,
        Color center
) {
    float s = 0.22f;

    addBox(x - 0.24f, y, z, s, s, s, petal);
    addBox(x + 0.24f, y, z, s, s, s, petal);
    addBox(x, y + 0.24f, z, s, s, s, petal);
    addBox(x, y - 0.24f, z, s, s, s, petal);
    addBox(x, y, z + 0.24f, s, s, s, petal);

    addBox(x, y, z, 0.16f, 0.16f, 0.16f, center);
}

private void createHuman() {
    float x = 8f;
    float z = 0f;

    Color skin = new Color(0.75f, 0.49f, 0.32f, 1f);
    Color shirt = new Color(0.22f, 0.38f, 0.66f, 1f);
    Color pants = new Color(0.20f, 0.22f, 0.27f, 1f);
    Color shoes = new Color(0.12f, 0.10f, 0.09f, 1f);
    Color hair = new Color(0.16f, 0.10f, 0.07f, 1f);
    Color eyes = new Color(0.08f, 0.06f, 0.04f, 1f);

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

@Override
public void render() {
    Gdx.gl.glViewport(
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
    );

    Gdx.gl.glClearColor(0.53f, 0.65f, 0.76f, 1f);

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

    instances.clear();
    models.clear();
    modelCache.clear();
}

        }
