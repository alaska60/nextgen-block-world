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
import com.badlogic.gdx.graphics.g3d.loader.ObjLoader;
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
                new Color(0.58f, 0.58f, 0.58f, 1f)
        ));
        environment.add(new DirectionalLight().set(
                0.85f, 0.82f, 0.78f,
                -1f, -0.8f, -0.5f
        ));

        createGround();
        createCherryBlossomTree();
        createHuman();
    }

    // Ground
    private void createGround() {
        addBox(0, 0, 0, 32, 1, 32,
                new Color(0.30f, 0.42f, 0.23f, 1f));
        addBox(0, -1, 0, 32, 1, 32,
                new Color(0.35f, 0.24f, 0.15f, 1f));
        addBox(0, -2, 0, 32, 1, 32,
                new Color(0.24f, 0.16f, 0.11f, 1f));
    }

    // Reusable box model cache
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
                    width, height, depth, material, ATTRIBUTES
            );
            modelCache.put(key, model);
            models.add(model);
        }

        ModelInstance instance = new ModelInstance(model);
        instance.transform.setToTranslation(x, y, z);
        instances.add(instance);
    }

    // Load the custom Cherry Blossom Tree OBJ model.
    // Both OBJ and MTL files must be in the Android assets root.
    private void createCherryBlossomTree() {
        String objFile = "cherry_blossom_tree.obj";

        if (!Gdx.files.internal(objFile).exists()) {
            Gdx.app.error(
                    "CherryBlossomTree",
                    "Missing " + objFile +
                    ". Add the OBJ and MTL files to android/app/src/main/assets/."
            );
            return;
        }

        try {
            ObjLoader loader = new ObjLoader();
            Model treeModel = loader.loadModel(
                    Gdx.files.internal(objFile), false
            );

            if (treeModel == null) {
                Gdx.app.error(
                        "CherryBlossomTree",
                        "The OBJ model could not be loaded."
                );
                return;
            }

            models.add(treeModel);

            ModelInstance tree = new ModelInstance(treeModel);

            // The model is about 6 units tall. Enlarge it to fit this scene.
            tree.transform.setToScaling(2.2f, 2.2f, 2.2f);
            tree.transform.setTranslation(0f, 0.5f, 0f);

            instances.add(tree);

            Gdx.app.log(
                    "CherryBlossomTree",
                    "Custom Cherry Blossom Tree model loaded."
            );
        } catch (Exception e) {
            Gdx.app.error(
                    "CherryBlossomTree",
                    "Failed to load the tree OBJ model.",
                    e
            );
        }
    }

    // Simple voxel human kept from the existing game scene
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
