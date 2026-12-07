package com.lostkingdom.puss;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

/** Pantalla principal de juego: bucle, colisiones, camara, estados (jugando/pausa/derrota/victoria). */
public class GameScreen implements Screen {
    public enum State { PLAYING, PAUSED, DEAD, WON }

    private static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    private static final Color GOLD = new Color(1f, 0.85f, 0.25f, 1f);

    private final MainGame game;
    private final Assets assets;
    private final SpriteBatch batch;

    private final OrthographicCamera worldCam = new OrthographicCamera();
    private final ExtendViewport worldViewport = new ExtendViewport(Constants.VIEW_W, Constants.VIEW_H, worldCam);
    private final OrthographicCamera hudCam = new OrthographicCamera();
    private final ExtendViewport hudViewport = new ExtendViewport(Constants.VIEW_W, Constants.VIEW_H, hudCam);

    private final int levelIndex;
    private final Level level;
    private final Player player;
    private final GameHUD hud;
    private final TouchControls controls = new TouchControls();
    private final Effects fx = new Effects();

    private State state = State.PLAYING;
    private float stateTimer;
    private float time;
    private int score;
    private int coins;
    private int finalScore;
    private boolean newBest;
    private float camX;
    private float shake;
    private float flash;
    private float hintCooldown;
    private ShapeRenderer debugRenderer;
    private boolean debug;

    public GameScreen(MainGame game, int levelIndex) {
        this.game = game;
        this.levelIndex = levelIndex;
        this.assets = game.assets;
        this.batch = game.batch;
        this.level = Level.create(levelIndex);
        this.player = new Player(level.playerStart.x, level.playerStart.y);
        this.hud = new GameHUD(assets);
        this.camX = player.centerX();
    }

    // ------------------------------------------------------------------ ciclo de vida
    @Override
    public void show() { assets.startMusic(); }

    @Override
    public void resize(int width, int height) {
        worldViewport.update(width, height, false);
        hudViewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 1f / 30f);
        update(dt);
        draw();
    }

    @Override
    public void pause() {
        if (state == State.PLAYING) setState(State.PAUSED);
    }

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        if (debugRenderer != null) debugRenderer.dispose();
    }

    // ------------------------------------------------------------------ logica
    private void setState(State s) {
        state = s;
        stateTimer = 0f;
        hud.clearButtons();
    }

    private void update(float dt) {
        controls.update(hudViewport);
        if (Gdx.input.isKeyJustPressed(Input.Keys.M)) assets.toggleSound();
        if (Gdx.input.isKeyJustPressed(Input.Keys.F1)) debug = !debug;
        stateTimer += dt;
        hintCooldown -= dt;
        flash = Math.max(0f, flash - dt);
        shake = Math.max(0f, shake - dt);

        switch (state) {
            case PLAYING:
                if (controls.pausePressed) { setState(State.PAUSED); return; }
                time += dt;
                updateWorld(dt);
                break;
            case PAUSED:
                if (controls.pausePressed) { resumePlay(); break; }
                if (Gdx.input.isKeyJustPressed(Input.Keys.R)) { restart(); break; }
                if (controls.hasTap) handleAction(hud.hit(controls.tapX, controls.tapY));
                break;
            case DEAD:
            case WON:
                updateWorld(dt);
                if (state == State.WON && stateTimer < 3f) player.celebrate();
                if (stateTimer > 1.0f) {
                    if (controls.hasTap) handleAction(hud.hit(controls.tapX, controls.tapY));
                    if (Gdx.input.isKeyJustPressed(Input.Keys.R) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) restart();
                    if (controls.pausePressed) toMenu();
                }
                break;
            default:
                break;
        }
    }

    private void handleAction(GameHUD.Action a) {
        switch (a) {
            case RESUME: resumePlay(); break;
            case RESTART: restart(); break;
            case MENU: toMenu(); break;
            case NEXT: nextLevel(); break;
            default: break;
        }
    }

    private void resumePlay() {
        setState(State.PLAYING);
        controls.resetEdges();
    }

    private void restart() {
        assets.play("click");
        game.switchTo(new GameScreen(game, levelIndex));
    }

    private void nextLevel() {
        if (levelIndex + 1 >= Constants.LEVEL_COUNT) { toMenu(); return; }
        assets.play("click");
        game.switchTo(new GameScreen(game, levelIndex + 1));
    }

    private void toMenu() {
        assets.play("click");
        game.switchTo(new MenuScreen(game));
    }

    private void updateWorld(float dt) {
        boolean playing = state == State.PLAYING;
        if (state == State.WON) {
            // al ganar, el jugador deja de recibir ordenes
            controls.left = controls.right = controls.jumpHeld = false;
            controls.jumpPressed = controls.attackPressed = false;
        } else if (state == State.DEAD) {
            controls.left = controls.right = controls.jumpHeld = false;
            controls.jumpPressed = controls.attackPressed = false;
        }
        player.update(dt, controls, level, fx, assets);

        for (int i = 0; i < level.collectibles.size; i++) level.collectibles.get(i).update(dt);

        for (int i = level.enemies.size - 1; i >= 0; i--) {
            Enemy e = level.enemies.get(i);
            e.update(dt, player, level);
            if (e.removed) level.enemies.removeIndex(i);
        }
        Boss boss = level.boss;
        if (boss.roarEvent) { boss.roarEvent = false; assets.play("boss", 0.8f); shake = Math.max(shake, 0.2f); }
        if (boss.slamEvent) { boss.slamEvent = false; assets.play("hit", 0.9f); shake = Math.max(shake, 0.3f);
            fx.dust(boss.centerX(), boss.bounds.y); }

        for (int i = level.projectiles.size - 1; i >= 0; i--) {
            Projectile p = level.projectiles.get(i);
            p.update(dt, level);
            if (p.dead) level.projectiles.removeIndex(i);
        }
        fx.update(dt);

        if (playing) {
            combat();
            collectItems();
            checkHazards();
            checkGoal();
            if (player.isDead()) {
                assets.play("lose");
                setState(State.DEAD);
            }
        }
        updateCamera(dt);
    }

    private void combat() {
        // ---- espada contra enemigos
        if (player.attackActive()) {
            Rectangle atk = player.getAttackBounds();
            for (int i = 0; i < level.enemies.size; i++) {
                Enemy e = level.enemies.get(i);
                if (!e.isAlive() || !e.bounds.overlaps(atk)) continue;
                if (e == level.boss && !level.boss.activated) continue;
                if (e.takeHit(1, player.centerX(), player.swingId)) {
                    fx.burst(e.centerX(), e.centerY(), 7, 1f, 0.8f, 0.3f, 170f);
                    assets.play("hit", 0.8f);
                    if (e == level.boss) shake = Math.max(shake, 0.12f);
                    if (!e.isAlive()) onEnemyDefeated(e);
                }
            }
        }
        // ---- dano por contacto
        for (int i = 0; i < level.enemies.size; i++) {
            Enemy e = level.enemies.get(i);
            if (!e.canHurtPlayer() || !e.bounds.overlaps(player.bounds)) continue;
            if (e == level.boss && !level.boss.activated) continue;
            if (player.takeDamage(e.contactDamage, e.centerX())) onPlayerHurt();
        }
        for (int i = level.projectiles.size - 1; i >= 0; i--) {
            Projectile p = level.projectiles.get(i);
            if (p.bounds.overlaps(player.bounds)) {
                if (player.takeDamage(1, p.bounds.x)) onPlayerHurt();
                fx.burst(p.bounds.x, p.bounds.y, 8, 1f, 0.5f, 0.1f, 140f);
                level.projectiles.removeIndex(i);
            }
        }
    }

    private void onEnemyDefeated(Enemy e) {
        score += e.scoreValue;
        fx.popup("+" + e.scoreValue, e.centerX(), e.bounds.y + e.bounds.height + 10f, 1f, 0.9f, 0.3f);
        fx.burst(e.centerX(), e.centerY(), 16, 1f, 1f, 1f, 240f);
        shake = Math.max(shake, 0.15f);
        if (e == level.boss) {
            level.goalOpen = true;
            level.projectiles.clear();
            fx.burst(e.centerX(), e.centerY(), 50, 1f, 0.8f, 0.2f, 380f);
            fx.popup("EL PORTAL SE ABRE!", e.centerX(), e.bounds.y + 150f, 0.7f, 0.9f, 1f);
            assets.play("win", 0.6f);
        }
    }

    private void onPlayerHurt() {
        assets.play("hurt");
        shake = Math.max(shake, 0.25f);
        flash = 0.3f;
        fx.burst(player.centerX(), player.centerY(), 10, 1f, 0.3f, 0.3f, 220f);
    }

    private void collectItems() {
        for (int i = 0; i < level.collectibles.size; i++) {
            Collectible c = level.collectibles.get(i);
            if (c.collected || !c.bounds.overlaps(player.bounds)) continue;
            if (c.type == Collectible.Type.COIN) {
                c.collected = true;
                coins++;
                score += Constants.SCORE_COIN;
                fx.sparkle(c.bounds.x + 12f, c.bounds.y + 12f);
                assets.play("coin", 0.7f);
            } else if (player.hp < Constants.PLAYER_MAX_HP) {
                c.collected = true;
                player.heal(1);
                fx.popup("+1 VIDA", c.bounds.x + 12f, c.bounds.y + 30f, 1f, 0.5f, 0.6f);
                fx.sparkle(c.bounds.x + 12f, c.bounds.y + 12f);
                assets.play("heart");
            }
        }
    }

    private void checkHazards() {
        for (int i = 0; i < level.platforms.size; i++) {
            Platform p = level.platforms.get(i);
            if (p.isHazard() && p.bounds.overlaps(player.bounds)) {
                if (player.takeDamage(1, p.bounds.x + p.bounds.width / 2f)) onPlayerHurt();
            }
        }
    }

    private void checkGoal() {
        if (!level.goal.overlaps(player.bounds)) return;
        if (level.goalOpen) {
            finalScore = score + player.hp * 100 + Math.max(0, (int) (180f - time)) * 3;
            newBest = game.submitScore(levelIndex, finalScore);
            game.unlock(levelIndex + 2);
            assets.play("win");
            fx.burst(player.centerX(), player.centerY(), 40, 1f, 0.9f, 0.4f, 300f);
            setState(State.WON);
        } else if (hintCooldown <= 0f) {
            hintCooldown = 2f;
            fx.popup("Derrota al jefe!", level.goal.x, level.goal.y + 120f, 1f, 0.6f, 0.6f);
        }
    }

    private void updateCamera(float dt) {
        float viewW = worldViewport.getWorldWidth();
        float target = player.centerX() + (player.facingRight ? 60f : -60f);
        camX += (target - camX) * Math.min(1f, 5f * dt);
        float half = viewW / 2f;
        if (level.width > viewW) camX = MathUtils.clamp(camX, half, level.width - half);
        else camX = level.width / 2f;
    }

    // ------------------------------------------------------------------ dibujo
    private void draw() {
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        float viewW = worldViewport.getWorldWidth();
        float viewH = worldViewport.getWorldHeight();

        float sx = shake > 0f ? MathUtils.random(-1f, 1f) * shake * 24f : 0f;
        float sy = shake > 0f ? MathUtils.random(-1f, 1f) * shake * 24f : 0f;
        worldCam.position.set(camX + sx, viewH / 2f + sy, 0f);
        worldCam.update();
        worldViewport.apply();
        batch.setProjectionMatrix(worldCam.combined);

        float left = worldCam.position.x - viewW / 2f;
        float right = left + viewW;

        batch.begin();
        Background.draw(batch, assets, left, viewW, viewH, time, left, level.bgTint);
        float[] tt = level.terrainTint;
        batch.setColor(tt[0], tt[1], tt[2], 1f);

        for (int i = 0; i < level.decor.size; i++) {
            Level.Decor d = level.decor.get(i);
            if (d.x > right || d.x + d.w < left) continue;
            batch.draw(assets.tex(d.texture), d.x, d.y, d.w, d.h);
        }
        for (int i = 0; i < level.platforms.size; i++) level.platforms.get(i).render(batch, assets, left, right);
        batch.setColor(1f, 1f, 1f, 1f);

        drawPortal();
        for (int i = 0; i < level.collectibles.size; i++) {
            Collectible c = level.collectibles.get(i);
            if (c.bounds.x > right || c.bounds.x + 24f < left) continue;
            c.render(batch, assets);
        }
        for (int i = 0; i < level.enemies.size; i++) {
            Enemy e = level.enemies.get(i);
            if (e.bounds.x > right + 100f || e.bounds.x + e.bounds.width < left - 100f) continue;
            e.render(batch, assets);
        }
        for (int i = 0; i < level.projectiles.size; i++) level.projectiles.get(i).render(batch, assets);
        player.render(batch, assets);
        fx.render(batch, assets);
        batch.end();

        if (debug) drawDebug();
        drawHud();
    }

    private void drawPortal() {
        Rectangle g = level.goal;
        if (level.goalOpen) {
            batch.setColor(1f, 1f, 1f, 1f);
        } else {
            batch.setColor(0.45f, 0.45f, 0.55f, 0.85f);
        }
        batch.draw(assets.portalAnim.getKeyFrame(time, true), g.x - 8f, g.y, 64f, 96f);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    private void drawHud() {
        hudViewport.apply();
        batch.setProjectionMatrix(hudCam.combined);
        float w = hudViewport.getWorldWidth();
        float h = hudViewport.getWorldHeight();
        batch.begin();
        Boss boss = level.boss;
        hud.drawHud(batch, w, h, player, score, coins, level.totalCoins, player.centerX() / level.width,
                boss.isAlive() ? boss : null, level.name);
        controls.render(batch, assets);

        if (state == State.PLAYING && time < 3f) {
            float a = Math.min(1f, (3f - time));
            Color c = new Color(1f, 1f, 1f, a);
            assets.textCentered(batch, assets.bigFont, "NIVEL " + (levelIndex + 1), w / 2f, h / 2f + 60f, c);
            assets.textCentered(batch, assets.font, "Llega al final, derrota al jefe y entra al portal",
                    w / 2f, h / 2f + 10f, c);
        }
        if (flash > 0f) {
            batch.setColor(1f, 0f, 0f, flash * 0.9f);
            batch.draw(assets.white, 0f, 0f, w, h);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        switch (state) {
            case PAUSED:
                hud.drawPause(batch, w, h);
                break;
            case DEAD:
                if (stateTimer > 1.0f) hud.drawDefeat(batch, w, h, score, coins);
                break;
            case WON:
                if (stateTimer > 1.0f) hud.drawVictory(batch, w, h, finalScore, coins, level.totalCoins, time,
                        game.getBestScore(levelIndex), newBest, levelIndex + 1 < Constants.LEVEL_COUNT);
                break;
            default:
                break;
        }
        batch.end();
    }

    private void drawDebug() {
        if (debugRenderer == null) debugRenderer = new ShapeRenderer();
        debugRenderer.setProjectionMatrix(worldCam.combined);
        debugRenderer.begin(ShapeRenderer.ShapeType.Line);
        debugRenderer.setColor(0f, 1f, 0f, 1f);
        debugRenderer.rect(player.bounds.x, player.bounds.y, player.bounds.width, player.bounds.height);
        debugRenderer.setColor(1f, 0f, 0f, 1f);
        for (int i = 0; i < level.enemies.size; i++) {
            Rectangle r = level.enemies.get(i).bounds;
            debugRenderer.rect(r.x, r.y, r.width, r.height);
        }
        debugRenderer.setColor(1f, 1f, 0f, 1f);
        for (int i = 0; i < level.platforms.size; i++) {
            Rectangle r = level.platforms.get(i).bounds;
            debugRenderer.rect(r.x, r.y, r.width, r.height);
        }
        if (player.attackActive()) {
            Rectangle r = player.getAttackBounds();
            debugRenderer.setColor(0f, 1f, 1f, 1f);
            debugRenderer.rect(r.x, r.y, r.width, r.height);
        }
        debugRenderer.end();
    }
}
