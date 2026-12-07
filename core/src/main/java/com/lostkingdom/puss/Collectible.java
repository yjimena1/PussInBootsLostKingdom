package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

/** Objeto recogible: moneda o corazon. */
public class Collectible {
    public enum Type { COIN, HEART }

    public final Type type;
    public final Rectangle bounds;
    public boolean collected;
    private final float baseY;
    private float time;

    public Collectible(Type type, float cx, float cy) {
        this.type = type;
        this.bounds = new Rectangle(cx - 12f, cy - 12f, 24f, 24f);
        this.baseY = bounds.y;
        this.time = MathUtils.random(0f, 3f);
    }

    public void update(float dt) {
        time += dt;
        bounds.y = baseY + MathUtils.sin(time * 3.2f) * 4f;
    }

    public void render(SpriteBatch batch, Assets assets) {
        if (collected) return;
        TextureRegion r = type == Type.COIN ? assets.coinAnim.getKeyFrame(time, true) : assets.heartRegion;
        batch.draw(r, bounds.x - 4f, bounds.y - 4f, 32f, 32f);
    }
}
