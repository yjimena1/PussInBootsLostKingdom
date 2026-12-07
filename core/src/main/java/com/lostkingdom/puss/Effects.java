package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/** Efectos visuales: polvo, chispas, tajo de espada y textos flotantes. */
public class Effects {
    private static final int CIRCLE = 0, SPARK = 1, SLASH = 2, TEXT = 3;

    private static class Particle {
        float x, y, vx, vy, life, maxLife, size, r, g, b, grav;
        int kind;
        boolean right;
        String text;
    }

    private final Array<Particle> list = new Array<Particle>();
    private final Color tmp = new Color();

    private Particle add(int kind, float x, float y, float life) {
        Particle p = new Particle();
        p.kind = kind;
        p.x = x;
        p.y = y;
        p.life = life;
        p.maxLife = life;
        p.r = p.g = p.b = 1f;
        if (list.size > 500) list.removeIndex(0);
        list.add(p);
        return p;
    }

    public void burst(float x, float y, int n, float r, float g, float b, float speed) {
        for (int i = 0; i < n; i++) {
            Particle p = add(SPARK, x, y, MathUtils.random(0.25f, 0.55f));
            float a = MathUtils.random(0f, MathUtils.PI2);
            float s = MathUtils.random(speed * 0.4f, speed);
            p.vx = MathUtils.cos(a) * s;
            p.vy = MathUtils.sin(a) * s;
            p.size = MathUtils.random(8f, 15f);
            p.r = r; p.g = g; p.b = b;
            p.grav = -300f;
        }
    }

    public void dust(float x, float y) {
        for (int i = 0; i < 6; i++) {
            Particle p = add(CIRCLE, x + MathUtils.random(-8f, 8f), y, MathUtils.random(0.25f, 0.45f));
            p.vx = MathUtils.random(-50f, 50f);
            p.vy = MathUtils.random(10f, 50f);
            p.size = MathUtils.random(5f, 9f);
            p.r = 0.95f; p.g = 0.9f; p.b = 0.8f;
        }
    }

    public void sparkle(float x, float y) {
        burst(x, y, 8, 1f, 0.9f, 0.3f, 120f);
    }

    public void slash(float cx, float cy, boolean right) {
        Particle p = add(SLASH, cx, cy, 0.2f);
        p.right = right;
    }

    public void popup(String text, float x, float y, float r, float g, float b) {
        Particle p = add(TEXT, x, y, 0.9f);
        p.text = text;
        p.vy = 45f;
        p.r = r; p.g = g; p.b = b;
    }

    public void update(float dt) {
        for (int i = list.size - 1; i >= 0; i--) {
            Particle p = list.get(i);
            p.life -= dt;
            if (p.life <= 0f) { list.removeIndex(i); continue; }
            p.vy += p.grav * dt;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
        }
    }

    public void render(SpriteBatch batch, Assets assets) {
        for (int i = 0; i < list.size; i++) {
            Particle p = list.get(i);
            float t = p.life / p.maxLife;
            switch (p.kind) {
                case CIRCLE:
                    batch.setColor(p.r, p.g, p.b, t * 0.8f);
                    batch.draw(assets.white, p.x - p.size / 2f, p.y - p.size / 2f, p.size * (2f - t), p.size * (2f - t));
                    break;
                case SPARK:
                    batch.setColor(p.r, p.g, p.b, t);
                    batch.draw(assets.tex("spark.png"), p.x - p.size / 2f, p.y - p.size / 2f, p.size, p.size);
                    break;
                case SLASH:
                    batch.setColor(1f, 1f, 1f, t);
                    if (p.right) batch.draw(assets.tex("slash.png"), p.x - 8f, p.y - 48f, 96f, 96f);
                    else batch.draw(assets.tex("slash.png"), p.x + 8f, p.y - 48f, -96f, 96f);
                    break;
                default:
                    batch.setColor(1f, 1f, 1f, 1f);
                    tmp.set(p.r, p.g, p.b, Math.min(1f, t * 2f));
                    assets.text(batch, assets.font, p.text, p.x - assets.textWidth(assets.font, p.text) / 2f, p.y, tmp);
                    break;
            }
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
