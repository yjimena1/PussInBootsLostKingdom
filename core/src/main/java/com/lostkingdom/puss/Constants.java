package com.lostkingdom.puss;

/** Valores de ajuste del juego (unidades = pixeles de mundo). */
public final class Constants {
    private Constants() {}

    public static final float VIEW_W = 800f;
    public static final float VIEW_H = 480f;
    public static final float TILE = 32f;

    public static final float GRAVITY = -1500f;
    public static final float MAX_FALL = -900f;

    public static final float PLAYER_W = 26f;
    public static final float PLAYER_H = 40f;
    public static final int PLAYER_MAX_HP = 5;
    public static final float WALK_SPEED = 150f;
    public static final float RUN_SPEED = 250f;
    public static final float RUN_DELAY = 0.45f;
    public static final float JUMP_VELOCITY = 620f;
    public static final float COYOTE_TIME = 0.10f;
    public static final float JUMP_BUFFER = 0.12f;
    public static final float ATTACK_TIME = 0.36f;
    public static final float ATTACK_REACH = 48f;
    public static final float INVULN_TIME = 1.2f;
    public static final float HURT_TIME = 0.35f;

    public static final int SCORE_COIN = 10;
    public static final int SCORE_SLIME = 50;
    public static final int SCORE_BAT = 75;
    public static final int SCORE_BOSS = 1000;

    public static final int LEVEL_COUNT = 3;
    public static final String PREFS = "puss_lost_kingdom";
}
