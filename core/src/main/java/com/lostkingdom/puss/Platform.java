package com.lostkingdom.puss;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/** Elemento estatico del escenario: suelo, plataforma flotante, roca o espinas. */
public class Platform {
    public enum Type { GROUND, FLOATING, ROCK, SPIKES }

    public final Type type;
    public final Rectangle bounds;

    public Platform(Type type, float x, float y, float w, float h) {
        this.type = type;
        this.bounds = new Rectangle(x, y, w, h);
    }

    public float top() { return bounds.y + bounds.height; }
    public boolean isOneWay() { return type == Type.FLOATING; }
    public boolean isHazard() { return type == Type.SPIKES; }
    public boolean isSolid() { return type != Type.SPIKES; }
    public boolean isBlockingSideways() { return type == Type.GROUND || type == Type.ROCK; }

    public void render(SpriteBatch batch, Assets assets, float camLeft, float camRight) {
        if (bounds.x > camRight || bounds.x + bounds.width < camLeft) return;
        final float t = Constants.TILE;
        switch (type) {
            case GROUND:
                for (float x = bounds.x; x < bounds.x + bounds.width - 0.1f; x += t) {
                    if (x > camRight || x + t < camLeft) continue;
                    for (float y = top() - t; y > bounds.y - 0.1f; y -= t) {
                        boolean isTop = y + t >= top() - 0.1f;
                        batch.draw(isTop ? assets.tex("grass.png") : assets.tex("dirt.png"), x, y, t + 1f, t + 1f);
                    }
                }
                break;
            case FLOATING:
                for (float x = bounds.x; x < bounds.x + bounds.width - 0.1f; x += t) {
                    batch.draw(assets.tex("platform.png"), x, bounds.y, t + 1f, bounds.height);
                }
                break;
            case ROCK:
                for (float x = bounds.x; x < bounds.x + bounds.width - 0.1f; x += t) {
                    for (float y = bounds.y; y < top() - 0.1f; y += t) {
                        batch.draw(assets.tex("rock.png"), x, y, t + 1f, t + 1f);
                    }
                }
                break;
            case SPIKES:
                for (float x = bounds.x - 3f; x < bounds.x + bounds.width + 3f - 0.1f; x += t) {
                    batch.draw(assets.tex("spikes.png"), x, bounds.y - 2f, t, t);
                }
                break;
            default:
                break;
        }
    }
}
