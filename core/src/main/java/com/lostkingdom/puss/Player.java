package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

/** El Gato con Botas: movimiento, salto, ataque con espada, vida y animaciones. */
public class Player {
    public enum State { IDLE, WALK, RUN, JUMP, FALL, ATTACK, HURT, DEAD }

    public final Rectangle bounds = new Rectangle();
    public final Vector2 vel = new Vector2();
    public int hp = Constants.PLAYER_MAX_HP;
    public boolean facingRight = true;
    public boolean onGround;
    public State state = State.IDLE;
    /** Se incrementa en cada tajo; sirve para no golpear dos veces al mismo enemigo. */
    public int swingId;

    private float animTime;
    private float moveHold;
    private float invuln;
    private float hurtTimer;
    private float attackTimer;
    private float coyote;
    private float jumpBuffer;
    private boolean dead;
    private final Rectangle attackBounds = new Rectangle();

    public Player(float x, float y) {
        bounds.set(x, y, Constants.PLAYER_W, Constants.PLAYER_H);
    }

    public boolean isDead() { return dead; }
    public float centerX() { return bounds.x + bounds.width / 2f; }
    public float centerY() { return bounds.y + bounds.height / 2f; }
    public boolean isInvulnerable() { return invuln > 0f; }

    public void update(float dt, TouchControls in, Level level, Effects fx, Assets assets) {
        if (dead) {
            vel.y = Math.max(vel.y + Constants.GRAVITY * dt, Constants.MAX_FALL);
            bounds.y += vel.y * dt;
            animTime += dt;
            return;
        }
        invuln = Math.max(0f, invuln - dt);
        hurtTimer = Math.max(0f, hurtTimer - dt);
        attackTimer = Math.max(0f, attackTimer - dt);
        coyote -= dt;
        jumpBuffer -= dt;

        int dir = (in.right ? 1 : 0) - (in.left ? 1 : 0);
        boolean attacking = attackTimer > 0f;

        if (hurtTimer <= 0f) {
            if (dir != 0) {
                if (!attacking) facingRight = dir > 0;
                moveHold += dt;
            } else {
                moveHold = 0f;
            }
            float target = dir == 0 ? 0f : (moveHold >= Constants.RUN_DELAY ? Constants.RUN_SPEED : Constants.WALK_SPEED);
            if (attacking) target *= 0.6f;
            float accel = (dir == 0 ? 1800f : 1500f) * dt;
            vel.x = approach(vel.x, dir * target, accel);

            if (in.attackPressed && !attacking) {
                attackTimer = Constants.ATTACK_TIME;
                swingId++;
                animTime = 0f;
                fx.slash(centerX() + (facingRight ? 6f : -6f), centerY(), facingRight);
                assets.play("attack", 0.7f);
            }
            if (in.jumpPressed) jumpBuffer = Constants.JUMP_BUFFER;
            if (jumpBuffer > 0f && coyote > 0f) {
                vel.y = Constants.JUMP_VELOCITY;
                coyote = 0f;
                jumpBuffer = 0f;
                onGround = false;
                fx.dust(centerX(), bounds.y);
                assets.play("jump", 0.6f);
            }
            if (!in.jumpHeld && vel.y > 250f) vel.y = 250f; // salto corto si se suelta el boton
        } else {
            vel.x = approach(vel.x, 0f, 300f * dt);
        }

        vel.y = Math.max(vel.y + Constants.GRAVITY * dt, Constants.MAX_FALL);
        boolean wasOnGround = onGround;
        int flags = Physics.move(bounds, vel, dt, level.platforms);
        onGround = (flags & Physics.GROUND) != 0;
        if (onGround) {
            coyote = Constants.COYOTE_TIME;
            if (!wasOnGround) fx.dust(centerX(), bounds.y);
        }
        if (bounds.x < 0f) { bounds.x = 0f; vel.x = 0f; }
        if (bounds.x + bounds.width > level.width) { bounds.x = level.width - bounds.width; vel.x = 0f; }
        if (bounds.y < -120f) { hp = 0; die(); return; }

        updateState(dt);
    }

    private void updateState(float dt) {
        State s;
        if (hurtTimer > 0f) s = State.HURT;
        else if (attackTimer > 0f) s = State.ATTACK;
        else if (!onGround) s = vel.y > 0f ? State.JUMP : State.FALL;
        else if (Math.abs(vel.x) > 10f) s = moveHold >= Constants.RUN_DELAY ? State.RUN : State.WALK;
        else s = State.IDLE;
        if (s != state && s != State.ATTACK) animTime = 0f;
        state = s;
        animTime += dt;
    }

    private static float approach(float v, float target, float delta) {
        if (v < target) return Math.min(v + delta, target);
        return Math.max(v - delta, target);
    }

    /** Devuelve true si el dano se aplico (no estaba en invulnerabilidad). */
    public boolean takeDamage(int dmg, float sourceX) {
        if (dead || invuln > 0f) return false;
        hp = Math.max(0, hp - dmg);
        invuln = Constants.INVULN_TIME;
        hurtTimer = Constants.HURT_TIME;
        attackTimer = 0f;
        vel.x = (centerX() < sourceX ? -1f : 1f) * 240f;
        vel.y = 300f;
        onGround = false;
        if (hp <= 0) die();
        return true;
    }

    public void die() {
        dead = true;
        state = State.DEAD;
        vel.set(0f, 420f);
        animTime = 0f;
    }

    public void heal(int n) { hp = Math.min(Constants.PLAYER_MAX_HP, hp + n); }

    /** La espada solo hace dano durante la parte central de la animacion de ataque. */
    public boolean attackActive() {
        return !dead && attackTimer > 0f
                && attackTimer < Constants.ATTACK_TIME - 0.08f
                && attackTimer > Constants.ATTACK_TIME - 0.26f;
    }

    public Rectangle getAttackBounds() {
        float reach = Constants.ATTACK_REACH;
        attackBounds.set(facingRight ? bounds.x + bounds.width : bounds.x - reach, bounds.y - 2f, reach, 46f);
        return attackBounds;
    }

    public void render(SpriteBatch batch, Assets a) {
        TextureRegion r;
        switch (state) {
            case WALK: r = a.catWalk.getKeyFrame(animTime, true); break;
            case RUN: r = a.catRun.getKeyFrame(animTime, true); break;
            case JUMP: r = a.catJump; break;
            case FALL: r = a.catFall; break;
            case ATTACK: r = a.catAttack.getKeyFrame(Constants.ATTACK_TIME - attackTimer, false); break;
            case HURT: r = a.catHurt; break;
            case DEAD: r = a.catDead; break;
            default: r = a.catIdle.getKeyFrame(animTime, true); break;
        }
        float alpha = 1f;
        if (invuln > 0f && !dead && ((int) (invuln * 20f)) % 2 == 0) alpha = 0.4f;
        if (hurtTimer > 0f) batch.setColor(1f, 0.55f, 0.55f, alpha);
        else batch.setColor(1f, 1f, 1f, alpha);
        float size = 64f;
        float x = centerX() - size / 2f;
        float y = bounds.y - 2f;
        if (facingRight) batch.draw(r, x, y, size, size);
        else batch.draw(r, x + size, y, -size, size);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    /** Pequeno rebote de pisoton visual; usado por la pantalla al ganar. */
    public void celebrate() {
        if (onGround && !dead) vel.y = 380f + MathUtils.random(0f, 60f);
    }
}
