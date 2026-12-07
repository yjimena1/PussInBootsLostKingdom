package com.lostkingdom.puss;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/** Movimiento AABB con colision contra plataformas (eje X y luego eje Y). */
public final class Physics {
    private Physics() {}

    public static final int GROUND = 1;
    public static final int WALL = 2;
    public static final int CEILING = 4;

    /**
     * Mueve el cuerpo segun su velocidad y resuelve colisiones.
     * @return mascara de bits GROUND / WALL / CEILING
     */
    public static int move(Rectangle body, Vector2 vel, float dt, Array<Platform> platforms) {
        int flags = 0;

        // ---- eje X (las plataformas de un solo sentido no bloquean lateralmente)
        body.x += vel.x * dt;
        for (int i = 0; i < platforms.size; i++) {
            Platform p = platforms.get(i);
            if (!p.isBlockingSideways()) continue;
            if (body.overlaps(p.bounds)) {
                if (vel.x > 0) body.x = p.bounds.x - body.width;
                else if (vel.x < 0) body.x = p.bounds.x + p.bounds.width;
                vel.x = 0;
                flags |= WALL;
            }
        }

        // ---- eje Y
        float prevBottom = body.y;
        body.y += vel.y * dt;
        for (int i = 0; i < platforms.size; i++) {
            Platform p = platforms.get(i);
            if (!p.isSolid()) continue;
            if (!body.overlaps(p.bounds)) continue;
            if (p.isOneWay()) {
                // solo se aterriza viniendo desde arriba
                if (vel.y <= 0 && prevBottom >= p.top() - 0.5f) {
                    body.y = p.top();
                    vel.y = 0;
                    flags |= GROUND;
                }
            } else if (vel.y <= 0) {
                body.y = p.top();
                vel.y = 0;
                flags |= GROUND;
            } else {
                body.y = p.bounds.y - body.height;
                vel.y = 0;
                flags |= CEILING;
            }
        }
        return flags;
    }
}
