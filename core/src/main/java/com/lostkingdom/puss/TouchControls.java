package com.lostkingdom.puss;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * Controles: botones tactiles en pantalla (multitouch, se pueden combinar) y teclado.
 * Se consulta por "polling" una vez por fotograma con update().
 */
public class TouchControls {
    private static final int MAX_POINTERS = 5;

    public boolean left, right, jumpHeld;
    public boolean jumpPressed, attackPressed, pausePressed;
    /** Primer toque nuevo en este fotograma (coordenadas del HUD). */
    public boolean hasTap;
    public float tapX, tapY;

    public final Rectangle btnLeft = new Rectangle();
    public final Rectangle btnRight = new Rectangle();
    public final Rectangle btnJump = new Rectangle();
    public final Rectangle btnAttack = new Rectangle();
    public final Rectangle btnPause = new Rectangle();

    private final boolean[] prevTouched = new boolean[MAX_POINTERS];
    private boolean prevJump, prevAttack;
    private boolean pressLeft, pressRight, pressJump, pressAttack;
    private final Vector2 tmp = new Vector2();

    public void layout(float w, float h) {
        float s = 100f;
        btnLeft.set(22f, 24f, s, s);
        btnRight.set(22f + s + 16f, 24f, s, s);
        btnAttack.set(w - s - 22f, 24f, s, s);
        btnJump.set(w - 2f * s - 38f, 24f, s, s);
        btnPause.set(w - 62f, h - 62f, 48f, 48f);
    }

    private static boolean hit(Rectangle r, float x, float y) {
        final float m = 18f; // zona tactil algo mayor que el dibujo
        return x >= r.x - m && x <= r.x + r.width + m && y >= r.y - m && y <= r.y + r.height + m;
    }

    public void update(Viewport hud) {
        layout(hud.getWorldWidth(), hud.getWorldHeight());
        pressLeft = pressRight = pressJump = pressAttack = false;
        hasTap = false;
        boolean pauseTap = false;

        for (int i = 0; i < MAX_POINTERS; i++) {
            boolean touched = Gdx.input.isTouched(i);
            if (touched) {
                tmp.set(Gdx.input.getX(i), Gdx.input.getY(i));
                hud.unproject(tmp);
                if (hit(btnLeft, tmp.x, tmp.y)) pressLeft = true;
                if (hit(btnRight, tmp.x, tmp.y)) pressRight = true;
                if (hit(btnJump, tmp.x, tmp.y)) pressJump = true;
                if (hit(btnAttack, tmp.x, tmp.y)) pressAttack = true;
                if (!prevTouched[i] && !hasTap) {
                    hasTap = true;
                    tapX = tmp.x;
                    tapY = tmp.y;
                    if (hit(btnPause, tmp.x, tmp.y)) pauseTap = true;
                }
            }
            prevTouched[i] = touched;
        }

        Input in = Gdx.input;
        left = pressLeft || in.isKeyPressed(Input.Keys.A) || in.isKeyPressed(Input.Keys.LEFT);
        right = pressRight || in.isKeyPressed(Input.Keys.D) || in.isKeyPressed(Input.Keys.RIGHT);
        jumpHeld = pressJump || in.isKeyPressed(Input.Keys.SPACE) || in.isKeyPressed(Input.Keys.W)
                || in.isKeyPressed(Input.Keys.UP);
        boolean attackHeld = pressAttack || in.isKeyPressed(Input.Keys.J);

        jumpPressed = jumpHeld && !prevJump;
        attackPressed = attackHeld && !prevAttack;
        prevJump = jumpHeld;
        prevAttack = attackHeld;

        pausePressed = pauseTap || in.isKeyJustPressed(Input.Keys.P) || in.isKeyJustPressed(Input.Keys.ESCAPE)
                || in.isKeyJustPressed(Input.Keys.BACK);
    }

    /** Evita que un toque de "reanudar" cuente como salto/ataque al volver. */
    public void resetEdges() {
        prevJump = jumpHeld;
        prevAttack = false;
        jumpPressed = false;
        attackPressed = false;
    }

    public void render(SpriteBatch batch, Assets assets) {
        drawBtn(batch, assets, "btn_left.png", btnLeft, left);
        drawBtn(batch, assets, "btn_right.png", btnRight, right);
        drawBtn(batch, assets, "btn_jump.png", btnJump, pressJump || jumpHeld);
        drawBtn(batch, assets, "btn_attack.png", btnAttack, pressAttack);
        drawBtn(batch, assets, "btn_pause.png", btnPause, false);
    }

    private void drawBtn(SpriteBatch b, Assets a, String tex, Rectangle r, boolean on) {
        b.setColor(1f, 1f, 1f, on ? 0.95f : 0.62f);
        float grow = on ? 4f : 0f;
        b.draw(a.tex(tex), r.x - grow, r.y - grow, r.width + 2 * grow, r.height + 2 * grow);
        b.setColor(1f, 1f, 1f, 1f);
    }
}
