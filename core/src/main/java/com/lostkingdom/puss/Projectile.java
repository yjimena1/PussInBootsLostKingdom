package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/** Bola de fuego lanzada por el jefe. */
public class Projectile {
    public final Rectangle bounds = new Rectangle();
    public float vx;
    public float life = 3.2f;
    public boolean dead;
    private float time;

    public Projectile(float cx, float cy, float vx) {
        this.vx = vx;
        bounds.set(cx - 9f, cy - 9f, 18f, 18f);
    }

    public void update(float dt, Level level) {
        time += dt;
        life -= dt;
        bounds.x += vx * dt;
        bounds.y += MathUtils.sin(time * 12f) * 18f * dt;
        if (life <= 0f) dead = true;
        for (int i = 0; i < level.platforms.size; i++) {
            Platform p = level.platforms.get(i);
            if (p.isBlockingSideways() && bounds.overlaps(p.bounds)) dead = true;
        }
    }

    public void render(SpriteBatch batch, Assets assets) {
        float s = 1f + 0.15f * MathUtils.sin(time * 20f);
        float size = 30f * s;
        batch.draw(assets.tex("fireball.png"), bounds.x + bounds.width / 2f - size / 2f,
                bounds.y + bounds.height / 2f - size / 2f, size, size);
    }
}
