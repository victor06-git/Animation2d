package com.vasensio.animation2d;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private Texture spriteSheet;
    private float stateTime;

    // Definimos las animaciones
    private Animation<TextureRegion> walkAnim;
    private Animation<TextureRegion> idleAnim;
    private Animation<TextureRegion> runAnim;
    private Animation<TextureRegion> attackAnim;
    private Animation<TextureRegion> currentAnim; // CURRENT ANIMATION

    private Texture layer1, layer2, layer3; // BACK / MIDDLE / FRONT
    private float x1 = 0, x2 = 0, x3 = 0;
    private float vx = 0; // VELOCIDAD EN X
    private final float SPEED = 200f;
    private boolean mirandoDerecha = true;

    @Override
    public void create() {
        batch = new SpriteBatch();

        layer1 = new Texture(Gdx.files.internal("background_layer_1.png"));
        layer2 = new Texture(Gdx.files.internal("background_layer_2.png"));
        layer3 = new Texture(Gdx.files.internal("background_layer_3.png"));
        layer1.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        layer2.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        layer3.setWrap(Texture.TextureWrap.Repeat, Texture.TextureWrap.Repeat);
        layer1.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        layer2.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        layer3.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        spriteSheet = new Texture(Gdx.files.internal("animated_beast.png"));
        TextureRegion[][] tmp = TextureRegion.split(spriteSheet, 32, 32);

        // Ajustamos las animaciones (Fila 0: Idle, 1: Walk, 2: Run, 3: Attack)
        idleAnim = createAnimation(tmp[0], 4, 0.15f);
        walkAnim = createAnimation(tmp[1], 6, 0.1f);
        runAnim = createAnimation(tmp[2], 4, 0.08f);
        attackAnim = createAnimation(tmp[3], 7, 0.07f);

        currentAnim = idleAnim;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

        // MOVEMENT
        vx = 0;
        if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.LEFT)) {
            vx = -SPEED;
            mirandoDerecha = false;
            currentAnim = walkAnim;
        } else if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.RIGHT)) {
            vx = SPEED;
            mirandoDerecha = true;
            currentAnim = walkAnim;
        } else if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.A)) {
            currentAnim = attackAnim;
        } else if (Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.R)) {
            currentAnim = runAnim;
            vx = mirandoDerecha ? SPEED * 2 : -SPEED * 2;
        } else {
            currentAnim = idleAnim;
        }

        // UPDATE BACKGROUND (Parallax)
        x1 += vx * 0.1f * delta;
        x2 += vx * 0.4f * delta;
        x3 += vx * 0.9f * delta;

        // DRAW ALL
        ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();

        drawBackground(layer1, x1);
        drawBackground(layer2, x2);
        drawBackground(layer3, x3);

        TextureRegion currentFrame = currentAnim.getKeyFrame(stateTime, true);

        // Calculamos el centro horizontal
        float charWidth = 96; // 32 * 3 (escala)
        float charHeight = 96;
        float posX = (Gdx.graphics.getWidth() - charWidth) / 2f;
        float posY = 50; // Ajusta este valor para que pise el "suelo" de tu textura layer3

        if (mirandoDerecha) {
            batch.draw(currentFrame, posX, posY, charWidth, charHeight);
        } else {
            batch.draw(currentFrame, posX + charWidth, posY, -charWidth, charHeight);
        }

        batch.end();
    }

    private void drawBackground(Texture tex, float posX) {
        float worldWidth = Gdx.graphics.getWidth();
        float viewHeight = Gdx.graphics.getHeight() * 0.8f; // Usar solo el 60% de la altura de la pantalla
        float yOffset = 20; // Un pequeño margen desde el fondo de la pantalla

        batch.draw(tex,
            0, yOffset,                // Empieza un poco arriba del borde inferior
            worldWidth, viewHeight,    // Altura controlada, no toda la pantalla
            (int)posX, 0,
            tex.getWidth(), tex.getHeight(),
            false, false
        );
    }

    private Animation<TextureRegion> createAnimation(TextureRegion[] fila, int frames, float velocidad) {
        TextureRegion[] animFrames = new TextureRegion[frames];
        for (int i = 0; i < frames; i++) animFrames[i] = fila[i];
        return new Animation<>(velocidad, animFrames);
    }

    @Override
    public void dispose() {
        batch.dispose();
        spriteSheet.dispose();
        layer1.dispose(); layer2.dispose(); layer3.dispose();
    }
}
