package com.lostkingdom.puss;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/** Pantalla de inicio: titulo, boton JUGAR, selector de nivel y mejor puntuacion. */
public class MenuScreen implements Screen {
    private static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    private static final Color GOLD = new Color(1f, 0.85f, 0.25f, 1f);
    private static final Color GREY = new Color(0.7f, 0.7f, 0.75f, 1f);
    private static final float[] NO_TINT = {1f, 1f, 1f};

    private final MainGame game;
    private final Assets assets;
    private final SpriteBatch batch;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ExtendViewport viewport = new ExtendViewport(Constants.VIEW_W, Constants.VIEW_H, camera);
    private final Rectangle playButton = new Rectangle();
    private final Rectangle[] levelButtons = new Rectangle[Constants.LEVEL_COUNT];
    private final Vector2 touch = new Vector2();
    private float time;

    public MenuScreen(MainGame game) {
        this.game = game;
        this.assets = game.assets;
        this.batch = game.batch;
        for (int i = 0; i < levelButtons.length; i++) levelButtons[i] = new Rectangle();
    }

    @Override
    public void show() { assets.startMusic(); }

    private void start(int level) {
        assets.play("click");
        game.switchTo(new GameScreen(game, level));
    }

    @Override
    public void render(float delta) {
        time += Math.min(delta, 0.05f);
        float w = viewport.getWorldWidth();
        float h = viewport.getWorldHeight();
        playButton.set(w / 2f - 130f, 170f, 260f, 66f);
        float lw = 140f, lh = 44f, lg = 10f;
        float lx = w / 2f - (levelButtons.length * lw + (levelButtons.length - 1) * lg) / 2f;
        for (int i = 0; i < levelButtons.length; i++) levelButtons[i].set(lx + i * (lw + lg), 108f, lw, lh);
        int unlocked = game.getUnlocked();

        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) assets.toggleSound();
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            start(0);
            return;
        }
        for (int i = 0; i < Constants.LEVEL_COUNT; i++) {   // teclas 1, 2, 3
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i) && i < unlocked) { start(i); return; }
        }
        if (Gdx.input.justTouched()) {
            touch.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touch);
            if (playButton.contains(touch.x, touch.y)) { start(0); return; }
            for (int i = 0; i < levelButtons.length; i++) {
                if (i < unlocked && levelButtons[i].contains(touch.x, touch.y)) { start(i); return; }
            }
        }

        ScreenUtils.clear(0.1f, 0.05f, 0.2f, 1f);
        camera.position.set(w / 2f, h / 2f, 0f);
        camera.update();
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        Background.draw(batch, assets, 0f, w, h, time, time * 40f, NO_TINT);
        for (float x = 0f; x < w; x += 32f) {
            batch.draw(assets.tex("grass.png"), x, 64f, 33f, 33f);
            batch.draw(assets.tex("dirt.png"), x, 32f, 33f, 33f);
            batch.draw(assets.tex("dirt.png"), x, 0f, 33f, 33f);
        }
        batch.draw(assets.tex("tree.png"), w - 190f, 90f, 144f, 240f);
        float bob = MathUtils.sin(time * 2f) * 3f;
        batch.draw(assets.catIdle.getKeyFrame(time, true), 10f, 94f, 210f, 210f);

        assets.textCentered(batch, assets.bigFont, "PUSS IN BOOTS", w / 2f, h - 52f + bob, GOLD);
        assets.textCentered(batch, assets.bigFont, "THE LOST KINGDOM", w / 2f, h - 112f - bob, WHITE);

        float pulse = 1f + 0.04f * MathUtils.sin(time * 5f);
        float pw = playButton.width * pulse, ph = playButton.height * pulse;
        batch.draw(assets.tex("button.png"), playButton.x + (playButton.width - pw) / 2f,
                playButton.y + (playButton.height - ph) / 2f, pw, ph);
        assets.textCentered(batch, assets.bigFont, "JUGAR", playButton.x + playButton.width / 2f,
                playButton.y + playButton.height / 2f + 4f, WHITE);

        for (int i = 0; i < levelButtons.length; i++) {
            Rectangle r = levelButtons[i];
            boolean open = i < unlocked;
            batch.setColor(open ? 1f : 0.45f, open ? 1f : 0.45f, open ? 1f : 0.5f, 1f);
            batch.draw(assets.tex("button.png"), r.x, r.y, r.width, r.height);
            batch.setColor(1f, 1f, 1f, 1f);
            assets.textCentered(batch, assets.font, open ? "NIVEL " + (i + 1) : "BLOQUEADO",
                    r.x + r.width / 2f, r.y + r.height / 2f + 3f, open ? WHITE : GREY);
        }

        int total = 0;
        for (int i = 0; i < Constants.LEVEL_COUNT; i++) total += game.getBestScore(i);
        assets.textCentered(batch, assets.font, "Mejor puntuacion total: " + total, w / 2f, 262f, GOLD);
        assets.text(batch, assets.font, "A/D mover - ESPACIO saltar - J atacar - P pausa - 1/2/3 nivel", 14f, 26f, WHITE);
        batch.end();
    }

    @Override
    public void resize(int width, int height) { viewport.update(width, height, false); }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {}
}
