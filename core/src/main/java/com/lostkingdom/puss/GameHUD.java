package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/** Interfaz: barra de vida, monedas, puntos, indicador de nivel, barra del jefe y paneles. */
public class GameHUD {
    public enum Action { NONE, RESUME, RESTART, MENU, NEXT }

    private static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    private static final Color GOLD = new Color(1f, 0.85f, 0.25f, 1f);
    private static final Color RED = new Color(1f, 0.45f, 0.45f, 1f);
    private static final Color GREEN = new Color(0.6f, 1f, 0.55f, 1f);

    private final Assets assets;
    private final Rectangle[] buttons = new Rectangle[3];
    private final Action[] actions = new Action[3];
    private final String[] labels = new String[3];
    private int buttonCount;

    public GameHUD(Assets assets) {
        this.assets = assets;
        for (int i = 0; i < buttons.length; i++) buttons[i] = new Rectangle();
    }

    public void drawHud(SpriteBatch b, float w, float h, Player p, int score, int coins, int totalCoins,
                        float progress, Boss boss, String levelName) {
        // ---- barra de vida
        float x = 16f, y = h - 52f;
        b.setColor(0f, 0f, 0f, 0.45f);
        b.draw(assets.white, x - 6f, y - 8f, 262f, 46f);
        b.setColor(1f, 1f, 1f, 1f);
        b.draw(assets.heartRegion, x, y - 2f, 34f, 34f);
        float barX = x + 40f, barW = 190f;
        b.setColor(0.25f, 0.05f, 0.1f, 1f);
        b.draw(assets.white, barX, y + 6f, barW, 18f);
        float frac = p.hp / (float) Constants.PLAYER_MAX_HP;
        b.setColor(0.95f - 0.5f * (1f - frac), 0.25f + 0.55f * frac, 0.3f, 1f);
        b.draw(assets.white, barX + 2f, y + 8f, (barW - 4f) * frac, 14f);
        b.setColor(1f, 1f, 1f, 0.35f);
        b.draw(assets.white, barX + 2f, y + 16f, (barW - 4f) * frac, 6f);
        b.setColor(1f, 1f, 1f, 1f);

        // ---- monedas y puntos
        b.draw(assets.coinAnim.getKeyFrame(0f), 16f, y - 44f, 30f, 30f);
        assets.text(b, assets.font, coins + " / " + totalCoins, 50f, y - 20f, GOLD);
        assets.text(b, assets.font, "PUNTOS " + score, 16f, y - 56f, WHITE);

        // ---- indicador de nivel + progreso
        float cx = w / 2f;
        assets.textCentered(b, assets.font, levelName, cx, h - 24f, WHITE);
        float pw = 220f;
        b.setColor(0f, 0f, 0f, 0.5f);
        b.draw(assets.white, cx - pw / 2f, h - 48f, pw, 8f);
        b.setColor(0.5f, 0.9f, 1f, 1f);
        b.draw(assets.white, cx - pw / 2f, h - 48f, pw * Math.min(1f, Math.max(0f, progress)), 8f);
        b.setColor(1f, 1f, 1f, 1f);

        // ---- barra del jefe
        if (boss != null && boss.activated && boss.hp > 0) {
            float bw = 320f;
            float by = h - 84f;
            assets.textCentered(b, assets.font, boss.name, cx, by + 2f, RED);
            b.setColor(0f, 0f, 0f, 0.6f);
            b.draw(assets.white, cx - bw / 2f, by - 24f, bw, 16f);
            b.setColor(0.8f, 0.15f, 0.9f, 1f);
            b.draw(assets.white, cx - bw / 2f + 2f, by - 22f, (bw - 4f) * boss.hp / (float) boss.maxHp, 12f);
            b.setColor(1f, 1f, 1f, 1f);
        }
    }

    // ------------------------------------------------------------ paneles
    private float panelTop;

    private void panel(SpriteBatch b, float w, float h, String title, Color titleColor, float ph) {
        b.setColor(0f, 0f, 0f, 0.55f);
        b.draw(assets.white, 0f, 0f, w, h);
        b.setColor(1f, 1f, 1f, 1f);
        float pw = 560f;
        panelTop = h / 2f + ph / 2f;
        b.draw(assets.tex("panel.png"), (w - pw) / 2f, h / 2f - ph / 2f, pw, ph);
        assets.textCentered(b, assets.bigFont, title, w / 2f, panelTop - 58f, titleColor);
    }

    /** topY = borde superior del primer boton. */
    private void layoutButtons(float w, float topY, Action[] acts, String[] texts) {
        buttonCount = acts.length;
        float bw = 240f, bh = 50f, gap = 10f;
        for (int i = 0; i < buttonCount; i++) {
            buttons[i].set((w - bw) / 2f, topY - bh - i * (bh + gap), bw, bh);
            actions[i] = acts[i];
            labels[i] = texts[i];
        }
    }

    private void drawButtons(SpriteBatch b) {
        for (int i = 0; i < buttonCount; i++) {
            Rectangle r = buttons[i];
            b.draw(assets.tex("button.png"), r.x, r.y, r.width, r.height);
            assets.textCentered(b, assets.font, labels[i], r.x + r.width / 2f, r.y + r.height / 2f + 3f, WHITE);
        }
    }

    public void drawPause(SpriteBatch b, float w, float h) {
        panel(b, w, h, "PAUSA", WHITE, 340f);
        layoutButtons(w, panelTop - 100f, new Action[]{Action.RESUME, Action.RESTART, Action.MENU},
                new String[]{"CONTINUAR", "REINICIAR", "MENU"});
        drawButtons(b);
    }

    public void drawDefeat(SpriteBatch b, float w, float h, int score, int coins) {
        panel(b, w, h, "DERROTA", RED, 340f);
        assets.textCentered(b, assets.font, "Puntos: " + score + "    Monedas: " + coins, w / 2f, panelTop - 110f, WHITE);
        layoutButtons(w, panelTop - 140f, new Action[]{Action.RESTART, Action.MENU},
                new String[]{"REINTENTAR", "MENU"});
        drawButtons(b);
    }

    public void drawVictory(SpriteBatch b, float w, float h, int score, int coins, int totalCoins, float time,
                            int best, boolean newBest, boolean hasNext) {
        panel(b, w, h, hasNext ? "VICTORIA!" : "JUEGO COMPLETADO!", GREEN, 400f);
        float cx = w / 2f;
        assets.textCentered(b, assets.font, "Monedas " + coins + "/" + totalCoins + "   Tiempo " + (int) time + " s",
                cx, panelTop - 110f, WHITE);
        assets.textCentered(b, assets.font, "PUNTUACION FINAL: " + score, cx, panelTop - 138f, GOLD);
        assets.textCentered(b, assets.font, newBest ? "NUEVO RECORD!" : "Mejor: " + best, cx, panelTop - 166f,
                newBest ? GREEN : WHITE);
        if (hasNext) {
            layoutButtons(w, panelTop - 190f, new Action[]{Action.NEXT, Action.RESTART, Action.MENU},
                    new String[]{"SIGUIENTE NIVEL", "REPETIR NIVEL", "MENU"});
        } else {
            layoutButtons(w, panelTop - 190f, new Action[]{Action.RESTART, Action.MENU},
                    new String[]{"JUGAR DE NUEVO", "MENU"});
        }
        drawButtons(b);
    }

    /** Devuelve la accion del boton del panel pulsado en (x,y) o NONE. */
    public Action hit(float x, float y) {
        for (int i = 0; i < buttonCount; i++) {
            if (buttons[i].contains(x, y)) return actions[i];
        }
        return Action.NONE;
    }

    public void clearButtons() { buttonCount = 0; }
}
