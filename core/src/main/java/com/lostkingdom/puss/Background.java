package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Fondo de fantasia con parallax: cielo, montanas con castillo, bosque y nubes. */
public final class Background {
    private Background() {}

    /**
     * @param left   borde izquierdo visible en coordenadas de mundo
     * @param scroll posicion usada para el parallax (en el juego es igual a left)
     */
    public static void draw(SpriteBatch b, Assets a, float left, float viewW, float viewH, float time, float scroll,
                            float[] tint) {
        b.setColor(tint[0], tint[1], tint[2], 1f);
        b.draw(a.tex("bg_sky.png"), left, 0f, viewW, Math.max(viewH, Constants.VIEW_H));
        // nubes lentas
        Texture cloud = a.tex("cloud.png");
        for (int i = 0; i < 6; i++) {
            float span = viewW + 400f;
            float x = left + ((i * 310f - time * 6f - scroll * 0.05f) % span + span) % span - 200f;
            float y = 300f + (i % 3) * 52f;
            b.setColor(1f, 1f, 1f, 0.55f);
            b.draw(cloud, x, y, 128f, 64f);
        }
        b.setColor(tint[0], tint[1], tint[2], 1f);
        layer(b, a.tex("bg_far.png"), left, scroll, viewW, 0.2f, 0f);
        layer(b, a.tex("bg_mid.png"), left, scroll, viewW, 0.5f, -10f);
        b.setColor(1f, 1f, 1f, 1f);
    }

    private static void layer(SpriteBatch b, Texture t, float left, float scroll, float viewW, float factor, float y) {
        float w = t.getWidth();
        float offset = (scroll * factor) % w;
        if (offset < 0f) offset += w;
        for (float x = left - offset; x < left + viewW; x += w) {
            b.draw(t, x, y, w, t.getHeight());
        }
    }
}
