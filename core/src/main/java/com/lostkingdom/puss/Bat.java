package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;

/** Murcielago: vuela en el sitio y se lanza en picado cuando el jugador se acerca. */
public class Bat extends Enemy {
    private enum Mode { HOVER, SWOOP, RETURN }

    private static final float DETECT = 230f;
    private final float homeX, homeY;
    private Mode mode = Mode.HOVER;
    private float cooldown = 1f;
    private float swoopTime;
    private float targetX, targetY;

    public Bat(float x, float y) {
        bounds.set(x, y, 30f, 22f);
        homeX = x;
        homeY = y;
        hp = maxHp = 2;
        scoreValue = Constants.SCORE_BAT;
    }

    @Override
    public void update(float dt, Player player, Level level) {
        if (!tickCommon(dt)) {
            bounds.y -= 120f * dt; // cae al ser derrotado
            return;
        }
        cooldown -= dt;

        if (knockTimer > 0f) {
            bounds.x += vel.x * dt;
            bounds.y += vel.y * dt;
            vel.scl(Math.max(0f, 1f - 5f * dt));
            return;
        }

        float dx = player.centerX() - centerX();
        float dy = player.centerY() - centerY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        switch (mode) {
            case HOVER:
                bounds.x = homeX + MathUtils.sin(stateTime * 1.4f) * 40f;
                bounds.y = homeY + MathUtils.sin(stateTime * 3f) * 10f;
                facingRight = dx > 0;
                if (!player.isDead() && dist < DETECT && cooldown <= 0f) {
                    mode = Mode.SWOOP;
                    swoopTime = 0f;
                    targetX = player.centerX();
                    targetY = player.centerY();
                }
                break;
            case SWOOP: {
                swoopTime += dt;
                float tx = targetX - centerX();
                float ty = targetY - centerY();
                float d = (float) Math.sqrt(tx * tx + ty * ty);
                if (d < 14f || swoopTime > 1.1f) {
                    mode = Mode.RETURN;
                    cooldown = 1.4f;
                } else {
                    bounds.x += tx / d * 260f * dt;
                    bounds.y += ty / d * 260f * dt;
                    facingRight = tx > 0;
                }
                break;
            }
            default: {
                float tx = homeX - bounds.x;
                float ty = homeY - bounds.y;
                float d = (float) Math.sqrt(tx * tx + ty * ty);
                if (d < 6f) {
                    mode = Mode.HOVER;
                } else {
                    bounds.x += tx / d * 130f * dt;
                    bounds.y += ty / d * 130f * dt;
                }
                break;
            }
        }
    }

    @Override
    protected float knockbackSpeed() { return 200f; }

    @Override
    protected float knockbackLift() { return 120f; }

    @Override
    public void render(SpriteBatch batch, Assets a) {
        applyTint(batch);
        float w = 48f, h = 48f;
        drawFlipped(batch, a.batAnim.getKeyFrame(stateTime, true), centerX() - w / 2f, centerY() - h / 2f - 2f,
                w, h, !facingRight);
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
