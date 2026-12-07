package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;

/**
 * Rey Troll, jefe final. Comportamiento sencillo en ciclos:
 * camina hacia el jugador -> (embestida con aviso previo) o (dos bolas de fuego) -> descanso.
 * Por debajo de la mitad de vida se enfurece y actua mas rapido.
 */
public class Boss extends Enemy {
    private enum Mode { IDLE, WALK, WINDUP, CHARGE, RECOVER, CAST }

    private final float minX, maxX;
    private Mode mode = Mode.IDLE;
    private float modeTimer;
    private float fireTimer;
    private int shotsLeft;
    private int dir = -1;

    public boolean activated;
    /** Eventos para que la pantalla reproduzca sonido / sacudida de camara (se limpian al leerlos). */
    public boolean roarEvent, slamEvent;

    public final String name;
    private final float tr, tg, tb;

    public Boss(float x, float groundY, float minX, float maxX, int health, String name,
                float tr, float tg, float tb) {
        bounds.set(x, groundY, 70f, 100f);
        this.minX = minX;
        this.maxX = maxX;
        this.name = name;
        this.tr = tr;
        this.tg = tg;
        this.tb = tb;
        hp = maxHp = health;
        scoreValue = Constants.SCORE_BOSS;
        contactDamage = 1;
    }

    private boolean enraged() { return hp <= maxHp / 2; }

    @Override
    protected float knockbackSpeed() { return 0f; }

    @Override
    protected float knockbackLift() { return 0f; }

    @Override
    public void update(float dt, Player player, Level level) {
        if (!tickCommon(dt)) return;

        float dx = player.centerX() - centerX();
        if (!activated) {
            if (!player.isDead() && Math.abs(dx) < 430f) {
                activated = true;
                roarEvent = true;
                mode = Mode.WALK;
                modeTimer = 1.6f;
            }
        }

        float mult = enraged() ? 1.3f : 1f;
        float vx = 0f;

        if (activated) {
            switch (mode) {
                case WALK:
                    dir = dx > 0 ? 1 : -1;
                    facingRight = dir > 0;
                    vx = dir * 70f * mult;
                    modeTimer -= dt;
                    if (modeTimer <= 0f) {
                        if (MathUtils.randomBoolean()) {
                            mode = Mode.WINDUP;
                            modeTimer = enraged() ? 0.55f : 0.75f;
                        } else {
                            mode = Mode.CAST;
                            shotsLeft = enraged() ? 3 : 2;
                            fireTimer = 0.6f;
                        }
                        roarEvent = true;
                    }
                    break;
                case WINDUP:
                    facingRight = dx > 0;
                    modeTimer -= dt;
                    if (modeTimer <= 0f) {
                        mode = Mode.CHARGE;
                        modeTimer = 0.9f;
                        dir = dx > 0 ? 1 : -1;
                        contactDamage = 2;
                    }
                    break;
                case CHARGE:
                    vx = dir * 340f * mult;
                    modeTimer -= dt;
                    if (modeTimer <= 0f) endCharge();
                    break;
                case RECOVER:
                    modeTimer -= dt;
                    if (modeTimer <= 0f) {
                        mode = Mode.WALK;
                        modeTimer = enraged() ? 1.4f : 2.0f;
                    }
                    break;
                case CAST:
                    facingRight = dx > 0;
                    fireTimer -= dt;
                    if (fireTimer <= 0f) {
                        if (shotsLeft > 0) {
                            float d = facingRight ? 1f : -1f;
                            level.projectiles.add(new Projectile(centerX() + d * 44f, bounds.y + 64f, d * 250f * mult));
                            shotsLeft--;
                            fireTimer = 0.5f;
                        } else {
                            mode = Mode.WALK;
                            modeTimer = enraged() ? 1.4f : 2.0f;
                        }
                    }
                    break;
                default:
                    break;
            }
        }

        vel.x = vx;
        vel.y = Math.max(vel.y + Constants.GRAVITY * dt, Constants.MAX_FALL);
        int flags = Physics.move(bounds, vel, dt, level.platforms);
        boolean hitEdge = false;
        if (bounds.x < minX) { bounds.x = minX; hitEdge = true; }
        if (bounds.x + bounds.width > maxX) { bounds.x = maxX - bounds.width; hitEdge = true; }
        if (mode == Mode.CHARGE && (hitEdge || (flags & Physics.WALL) != 0)) endCharge();
    }

    private void endCharge() {
        mode = Mode.RECOVER;
        modeTimer = 0.9f;
        contactDamage = 1;
        slamEvent = true;
    }

    /** Si esta cargando o avisando, se dibuja un tinte para que el jugador lo vea venir. */
    public boolean isWarning() { return mode == Mode.WINDUP || mode == Mode.CAST; }

    @Override
    public void render(SpriteBatch batch, Assets a) {
        applyTint(batch);
        if (hurtTimer <= 0f) batch.setColor(tr, tg, tb, dying ? Math.max(0f, deathTimer / 0.5f) : 1f);
        if (isWarning() && hurtTimer <= 0f && ((int) (stateTime * 14f)) % 2 == 0) {
            batch.setColor(1f, 0.75f, 0.45f, 1f);
        }
        TextureRegion r;
        if (isWarning()) r = a.bossWindup;
        else if (mode == Mode.CHARGE || mode == Mode.WALK) r = a.bossWalk.getKeyFrame(stateTime * (mode == Mode.CHARGE ? 2.5f : 1f), true);
        else r = a.bossWalk.getKeyFrame(0f, true);
        float size = 128f;
        drawFlipped(batch, r, centerX() - size / 2f, bounds.y - 4f, size, size, !facingRight);
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
