package com.lostkingdom.puss;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Punto de entrada comun (Android y escritorio). Posee los recursos compartidos. */
public class MainGame extends Game {
    public SpriteBatch batch;
    public Assets assets;
    private Preferences prefs;

    @Override
    public void create() {
        Gdx.input.setCatchKey(Input.Keys.BACK, true);
        batch = new SpriteBatch();
        assets = new Assets();
        assets.queueAll();
        assets.manager.finishLoading();   // los recursos son pequenos: carga bloqueante breve
        assets.build();
        prefs = Gdx.app.getPreferences(Constants.PREFS);
        setScreen(new MenuScreen(this));
    }

    /** Cambia de pantalla y libera la anterior. */
    public void switchTo(Screen next) {
        Screen old = getScreen();
        setScreen(next);
        if (old != null) old.dispose();
    }

    public int getBestScore(int level) { return prefs.getInteger("best" + level, 0); }

    /** Guarda la puntuacion del nivel si supera el record. Devuelve true si es nuevo record. */
    public boolean submitScore(int level, int score) {
        if (score > getBestScore(level)) {
            prefs.putInteger("best" + level, score);
            prefs.flush();
            return true;
        }
        return false;
    }

    /** Numero de niveles disponibles (el primero siempre lo esta). */
    public int getUnlocked() { return Math.max(1, Math.min(Constants.LEVEL_COUNT, prefs.getInteger("unlocked", 1))); }

    public void unlock(int levelsAvailable) {
        if (levelsAvailable > getUnlocked()) {
            prefs.putInteger("unlocked", Math.min(Constants.LEVEL_COUNT, levelsAvailable));
            prefs.flush();
        }
    }

    @Override
    public void dispose() {
        Screen s = getScreen();
        if (s != null) s.dispose();
        if (batch != null) batch.dispose();
        if (assets != null) assets.dispose();
    }
}
