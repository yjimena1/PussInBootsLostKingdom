package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** Base de todos los enemigos: vida, dano recibido, derrota y retroceso. */
public abstract class Enemy {
    public final Rectangle bounds = new Rectangle();
    public final Vector2 vel = new Vector2();
    public int hp;
    public int maxHp;
    public int contactDamage = 1;
    public int scoreValue;
    public boolean facingRight = true;
    /** true cuando ya puede eliminarse de la lista. */
    public boolean removed;

    protected boolean dying;
    protected float hurtTimer;
    protected float knockTimer;
    protected float deathTimer;
    protected float stateTime;
    private int lastSwingId = -1;

    public boolean isAlive() { return !dying; }
    public boolean canHurtPlayer() { return !dying; }
    public float centerX() { return bounds.x + bounds.width / 2f; }
    public float centerY() { return bounds.y + bounds.height / 2f; }

    public abstract void update(float dt, Player player, Level level);

    public abstract void render(SpriteBatch batch, Assets assets);

    /** Devuelve true si el golpe se aplico. */
    public boolean takeHit(int dmg, float sourceX, int swingId) {
        if (dying || swingId == lastSwingId) return false;
        lastSwingId = swingId;
        hp -= dmg;
        hurtTimer = 0.25f;
        knockTimer = 0.2f;
        vel.x = (centerX() < sourceX ? -1f : 1f) * knockbackSpeed();
        vel.y = knockbackLift();
        if (hp <= 0) {
            hp = 0;
            dying = true;
            deathTimer = 0.5f;
            onDefeated();
        }
        return true;
    }

    protected float knockbackSpeed() { return 220f; }
    protected float knockbackLift() { return 140f; }
    protected void onDefeated() {}

    protected boolean tickCommon(float dt) {
        stateTime += dt;
        hurtTimer = Math.max(0f, hurtTimer - dt);
        knockTimer = Math.max(0f, knockTimer - dt);
        if (dying) {
            deathTimer -= dt;
            if (deathTimer <= 0f) removed = true;
            return false;
        }
        return true;
    }

    /** Aplica tinte rojo al recibir dano y desvanecimiento al morir. */
    protected void applyTint(SpriteBatch batch) {
        float alpha = dying ? Math.max(0f, deathTimer / 0.5f) : 1f;
        if (hurtTimer > 0f) batch.setColor(1f, 0.45f, 0.45f, alpha);
        else batch.setColor(1f, 1f, 1f, alpha);
    }

    protected void drawFlipped(SpriteBatch batch, com.badlogic.gdx.graphics.g2d.TextureRegion r,
                               float x, float y, float w, float h, boolean flip) {
        if (flip) batch.draw(r, x + w, y, -w, h);
        else batch.draw(r, x, y, w, h);
    }
}
