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
    private Animation<TextureRegion> currentAnim; // La que se está mostrando ahora

    private Texture layer1, layer2, layer3; // Atrás, Medio, Frente
    private float x1 = 0, x2 = 0, x3 = 0;   // Posiciones individuales
    private float vx = 0;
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
        idleAnim = crearAnimacion(tmp[0], 4, 0.15f); // Asumimos idle en fila 0
        walkAnim = crearAnimacion(tmp[1], 6, 0.1f);
        runAnim = crearAnimacion(tmp[2], 8, 0.08f);
        attackAnim = crearAnimacion(tmp[3], 10, 0.07f);

        currentAnim = idleAnim;
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        stateTime += delta;

        // 1. LÓGICA DE MOVIMIENTO Y TECLADO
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
            vx = mirandoDerecha ? SPEED * 2 : -SPEED * 2; // Corre más rápido
        } else {
            currentAnim = idleAnim;
        }

        // 2. ACTUALIZAR FONDOS (Parallax)
        x1 += vx * 0.1f * delta;
        x2 += vx * 0.4f * delta;
        x3 += vx * 0.9f * delta;

        // 3. DIBUJAR TODO
        ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();

        dibujarFondo(layer1, x1);
        dibujarFondo(layer2, x2);
        dibujarFondo(layer3, x3);

        TextureRegion frame = currentAnim.getKeyFrame(stateTime, true);

        // Lógica para girar el personaje
        if (mirandoDerecha) {
            batch.draw(frame, 200, 100, 96, 96);
        } else {
            // Dibujamos con escalaX = -3 para invertirlo (el original es 32px, 32*-3 = -96)
            batch.draw(frame, 200, 100, 0, 0, 32, 32, -3, 3, 0);
        }

        batch.end();
    }

    private void dibujarFondo(Texture tex, float posX) {
        // Calculamos cuánto de la textura necesitamos ver para que llene la pantalla
        // manteniendo la proporción original de la imagen.
        float worldWidth = Gdx.graphics.getWidth();
        float worldHeight = Gdx.graphics.getHeight();

        batch.draw(tex,
            0, 0,                      // Posición en pantalla
            worldWidth, worldHeight,   // Tamaño en pantalla (estirar a toda la ventana)
            (int)posX, 0,              // Inicio del recorte en la textura (X variable para el scroll)
            tex.getWidth(), tex.getHeight(), // Tamaño del recorte (usamos el tamaño REAL de la imagen)
            false, false               // No invertir
        );
    }

    private Animation<TextureRegion> crearAnimacion(TextureRegion[] fila, int frames, float velocidad) {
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
