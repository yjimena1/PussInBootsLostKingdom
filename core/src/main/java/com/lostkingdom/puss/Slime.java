package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/** Limo del bosque: patrulla y persigue al jugador cuando se acerca. */
public class Slime extends Enemy {
    private static final float DETECT = 170f;
    private final float minX, maxX;
    private int dir = -1;

    public Slime(float x, float groundY, float minX, float maxX) {
        bounds.set(x, groundY, 30f, 24f);
        this.minX = minX;
        this.maxX = maxX;
        hp = maxHp = 3;
        scoreValue = Constants.SCORE_SLIME;
    }

    @Override
    public void update(float dt, Player player, Level level) {
        if (!tickCommon(dt)) return;

        boolean near = !player.isDead()
                && Math.abs(player.centerX() - centerX()) < DETECT
                && Math.abs(player.bounds.y - bounds.y) < 70f;

        if (knockTimer <= 0f) {
            float speed = 40f;
            if (near) {
                dir = player.centerX() > centerX() ? 1 : -1;
                speed = 85f;
            } else {
                if (bounds.x <= minX) dir = 1;
                if (bounds.x + bounds.width >= maxX) dir = -1;
            }
            boolean atLimit = (dir < 0 && bounds.x <= minX) || (dir > 0 && bounds.x + bounds.width >= maxX);
            vel.x = atLimit ? 0f : dir * speed;
        } else {
            vel.x *= Math.max(0f, 1f - 5f * dt);
        }

        vel.y = Math.max(vel.y + Constants.GRAVITY * dt, Constants.MAX_FALL);
        int flags = Physics.move(bounds, vel, dt, level.platforms);
        if ((flags & Physics.WALL) != 0 && knockTimer <= 0f) dir = -dir;
        facingRight = dir > 0;
        if (bounds.y < -200f) removed = true;
    }

    @Override
    public void render(SpriteBatch batch, Assets a) {
        applyTint(batch);
        TextureRegion r = a.slimeAnim.getKeyFrame(stateTime, true);
        float w = 48f, h = 48f;
        drawFlipped(batch, r, centerX() - w / 2f, bounds.y - 4f, w, h, !facingRight);
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
