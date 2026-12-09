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
import com.badlogic.gdx.utils.Array;

public class MainGame extends ApplicationAdapter {

    private PerspectiveCamera camera;
    private ModelBatch modelBatch;
    private Environment environment;
    private ModelBuilder builder;
    private Array<ModelInstance> world;
    private Array<Model> models;

    @Override
    public void create() {
        modelBatch = new ModelBatch();
        builder = new ModelBuilder();
        world = new Array<>();
        models = new Array<>();

        camera = new PerspectiveCamera(
            67,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        camera.position.set(12f, 10f, 16f);
        camera.lookAt(0f, 2f, 0f);
        camera.near = 0.1f;
        camera.far = 100f;
        camera.update();

        environment = new Environment();
        environment.set(new ColorAttribute(
            ColorAttribute.AmbientLight,
            0.75f, 0.75f, 0.75f, 1f
        ));

        environment.add(new DirectionalLight().set(
            1f, 0.95f, 0.85f,
            -1f, -0.8f, -0.5f
        ));

        createWorld();
    }

    private void addCube(float x, float y, float z, Color color) {
        Model model = builder.createBox(
            1f, 1f, 1f,
            new Material(ColorAttribute.createDiffuse(color)),
            VertexAttributes.Usage.Position |
            VertexAttributes.Usage.Normal
        );

        models.add(model);

        ModelInstance instance = new ModelInstance(model);
        instance.transform.setToTranslation(x, y, z);
        world.add(instance);
    }

    private void createWorld() {
        Color grass = new Color(0.30f, 0.48f, 0.20f, 1f);
        Color dirt = new Color(0.34f, 0.23f, 0.13f, 1f);
        Color wood = new Color(0.36f, 0.22f, 0.12f, 1f);

        Color[] pinkLeaves = {
            new Color(1f, 0.55f, 0.68f, 1f),
            new Color(1f, 0.70f, 0.78f, 1f),
            new Color(0.92f, 0.42f, 0.57f, 1f),
            new Color(1f, 0.82f, 0.86f, 1f)
        };

        // Cubic grass and dirt ground
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                addCube(x, -1, z, dirt);
                addCube(x, 0, z, grass);
            }
        }

        // Cubic tree trunk
        for (int y = 1; y <= 5; y++) {
            addCube(0, y, 0, wood);
        }

        // Cubic branches
        addCube(1, 3, 0, wood);
        addCube(-1, 3, 0, wood);
        addCube(0, 3, 1, wood);
        addCube(0, 3, -1, wood);

        // Dense cubic cherry blossom leaves
        for (int x = -3; x <= 3; x++) {
            for (int y = 3; y <= 7; y++) {
                for (int z = -3; z <= 3; z++) {
                    float distance =
                        Math.abs(x) +
                        Math.abs(z) +
                        Math.abs(y - 5) * 0.7f;

                    if (distance <= 6) {
                        int shade = Math.abs(x + y + z)
                            % pinkLeaves.length;

                        addCube(x, y, z, pinkLeaves[shade]);
                    }
                }
            }
        }
    }

    @Override
    public void render() {
        Gdx.gl.glViewport(
            0, 0,
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight()
        );

        Gdx.gl.glClearColor(0.55f, 0.72f, 0.88f, 1f);

        Gdx.gl.glClear(
            GL20.GL_COLOR_BUFFER_BIT |
            GL20.GL_DEPTH_BUFFER_BIT
        );

        camera.update();

        modelBatch.begin(camera);
        modelBatch.render(world, environment);
        modelBatch.end();
    }

    @Override
    public void dispose() {
        modelBatch.dispose();

        for (Model model : models) {
            model.dispose();
        }
    }
             }
