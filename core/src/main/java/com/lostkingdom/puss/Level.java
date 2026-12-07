package com.lostkingdom.puss;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

/** Nivel 1: Bosque Magico. Se construye por codigo con tiles de 32 px. */
public class Level {
    public static class Decor {
        public final String texture;
        public final float x, y, w, h;
        Decor(String texture, float x, float y, float w, float h) {
            this.texture = texture; this.x = x; this.y = y; this.w = w; this.h = h;
        }
    }

    private static final float T = Constants.TILE;

    public final Array<Platform> platforms = new Array<Platform>();
    public final Array<Collectible> collectibles = new Array<Collectible>();
    public final Array<Enemy> enemies = new Array<Enemy>();
    public final Array<Projectile> projectiles = new Array<Projectile>();
    public final Array<Decor> decor = new Array<Decor>();
    public final Vector2 playerStart = new Vector2();
    public final Rectangle goal = new Rectangle();
    public Boss boss;
    public boolean goalOpen;
    public float width;
    public int totalCoins;
    public int index;
    public String name = "";
    /** Tintes (RGB) de cielo/montanas/bosque y del terreno para dar identidad a cada nivel. */
    public float[] bgTint = {1f, 1f, 1f};
    public float[] terrainTint = {1f, 1f, 1f};

    private final Array<float[]> segments = new Array<float[]>(); // {tx0, tx1, ty}

    public static Level create(int index) {
        Level l = new Level();
        l.index = index;
        switch (index) {
            case 1: l.buildCave(); break;
            case 2: l.buildCastle(); break;
            default: l.buildForest(); break;
        }
        return l;
    }

    // ------------------------------------------------------------ constructores de elementos
    private void ground(int tx0, int tx1, int ty) {
        platforms.add(new Platform(Platform.Type.GROUND, tx0 * T, 0f, (tx1 - tx0) * T, ty * T));
        segments.add(new float[]{tx0, tx1, ty});
    }

    /** Altura de la superficie del suelo en la columna indicada. */
    public float groundTop(float tx) {
        for (int i = 0; i < segments.size; i++) {
            float[] s = segments.get(i);
            if (tx >= s[0] && tx < s[1]) return s[2] * T;
        }
        return 3 * T;
    }

    private void floating(int tx, int tyTop, int len) {
        platforms.add(new Platform(Platform.Type.FLOATING, tx * T, tyTop * T - 16f, len * T, 16f));
    }

    private void rock(int tx, int heightTiles) {
        platforms.add(new Platform(Platform.Type.ROCK, tx * T, groundTop(tx), T, heightTiles * T));
    }

    private void spikes(int tx, int len) {
        platforms.add(new Platform(Platform.Type.SPIKES, tx * T + 4f, groundTop(tx), len * T - 8f, 18f));
    }

    private void coins(float tx, float y, int n) {
        for (int i = 0; i < n; i++) {
            collectibles.add(new Collectible(Collectible.Type.COIN, (tx + i) * T + 16f, y));
            totalCoins++;
        }
    }

    private void coinArc(float tx, int n, float baseY, float height) {
        for (int i = 0; i < n; i++) {
            float u = n == 1 ? 0.5f : i / (float) (n - 1);
            float y = baseY + height * 4f * u * (1f - u);
            collectibles.add(new Collectible(Collectible.Type.COIN, (tx + i) * T + 16f, y));
            totalCoins++;
        }
    }

    private void heart(float tx, float y) {
        collectibles.add(new Collectible(Collectible.Type.HEART, tx * T + 16f, y));
    }

    private void slime(int tx, int min, int max) {
        enemies.add(new Slime(tx * T, groundTop(tx), min * T, max * T));
    }

    private void bat(int tx, int ty) {
        enemies.add(new Bat(tx * T, ty * T));
    }

    private boolean hasGround(int tx) {
        for (int i = 0; i < segments.size; i++) {
            float[] sg = segments.get(i);
            if (tx >= sg[0] && tx < sg[1]) return true;
        }
        return false;
    }

    private void scenery(int[] trees, int[] bushes, int[] mush) {
        for (int tx : trees) if (hasGround(tx)) tree(tx);
        for (int tx : bushes) if (hasGround(tx)) bush(tx);
        for (int tx : mush) if (hasGround(tx)) mushroom(tx);
    }

    private void tree(int tx) {
        decor.add(new Decor("tree.png", tx * T - 32f, groundTop(tx) - 6f, 96f, 160f));
    }

    private void bush(int tx) {
        decor.add(new Decor("bush.png", tx * T, groundTop(tx) - 4f, 48f, 32f));
    }

    private void mushroom(int tx) {
        decor.add(new Decor("mushroom.png", tx * T, groundTop(tx) - 4f, 32f, 32f));
    }

    // ------------------------------------------------------------ definicion del nivel
    private void buildForest() {
        name = "NIVEL 1 - BOSQUE MAGICO";
        width = 170 * T;

        // Terreno (tx inicio, tx fin, altura en tiles)
        ground(0, 28, 3);
        ground(31, 52, 3);
        ground(56, 70, 4);
        ground(74, 100, 3);
        ground(103, 170, 3);

        playerStart.set(3 * T, 3 * T);

        // ---- Zona A: claro del bosque
        coins(8, 128f, 5);
        slime(16, 11, 21);
        rock(22, 1);
        floating(24, 6, 4);
        coins(24, 216f, 4);
        coinArc(27, 4, 140f, 60f);   // sobre el primer foso

        // ---- Zona B: espinas y primer murcielago
        spikes(38, 2);
        coinArc(37, 4, 130f, 70f);
        slime(44, 41, 47);
        floating(42, 6, 3);
        heart(43, 224f);
        bat(46, 8);
        rock(48, 2);
        coinArc(52, 4, 190f, 50f);   // sobre el segundo foso
        floating(53, 4, 2);

        // ---- Zona C: escalera de plataformas
        slime(58, 57, 66);
        floating(60, 7, 3);
        coins(60, 248f, 3);
        floating(65, 9, 3);
        coins(65, 312f, 3);
        bat(62, 10);
        floating(71, 5, 2);
        coins(71, 184f, 2);

        // ---- Zona D: zarzal de espinas
        spikes(80, 2);
        spikes(86, 3);
        floating(79, 6, 4);
        coins(79, 216f, 4);
        floating(85, 6, 5);
        coins(85, 216f, 5);
        slime(77, 75, 79);
        bat(84, 8);
        slime(92, 90, 94);
        rock(96, 1);
        coinArc(97, 5, 130f, 60f);   // sobre el tercer foso

        // ---- Zona E: casa del arbol
        floating(106, 6, 4);
        coins(106, 216f, 4);
        floating(112, 8, 3);
        coins(112, 280f, 3);
        heart(113, 312f);
        floating(117, 6, 3);
        bat(108, 9);
        bat(120, 8);
        slime(118, 114, 123);
        spikes(124, 2);
        rock(127, 2);
        coinArc(122, 5, 128f, 60f);

        // ---- Zona F: arena del jefe
        floating(136, 6, 4);
        floating(158, 6, 4);
        coins(136, 216f, 4);
        coins(158, 216f, 4);
        boss = new Boss(150 * T, 3 * T, 134 * T, 164 * T, 20, "REY TROLL", 1f, 1f, 1f);
        enemies.add(boss);
        goal.set(166 * T, 3 * T, 48f, 96f);

        scenery(new int[]{5, 14, 26, 34, 40, 50, 59, 67, 78, 89, 94, 105, 116, 126, 133, 142, 154, 163},
                new int[]{3, 10, 19, 31, 45, 57, 64, 76, 88, 99, 108, 120, 131, 140, 148, 160},
                new int[]{7, 24, 36, 61, 83, 104, 129, 145, 156});
    }

    // ============================================================ NIVEL 2
    private void buildCave() {
        name = "NIVEL 2 - CUEVA DE CRISTAL";
        width = 150 * T;
        bgTint = new float[]{0.45f, 0.65f, 1f};
        terrainTint = new float[]{0.75f, 0.85f, 1.1f};

        ground(0, 22, 3);
        ground(26, 44, 3);
        ground(48, 60, 4);
        ground(65, 90, 3);
        ground(93, 110, 4);
        ground(114, 150, 3);
        playerStart.set(3 * T, 3 * T);

        coins(6, 128f, 5);
        slime(14, 10, 20);
        bat(18, 8);
        floating(23, 4, 2);
        coinArc(22, 5, 150f, 70f);

        floating(29, 6, 4);
        coins(29, 216f, 4);
        spikes(30, 2);
        spikes(36, 3);
        coinArc(35, 5, 130f, 60f);
        bat(34, 9);
        slime(40, 38, 43);
        floating(45, 5, 2);
        coinArc(44, 4, 190f, 40f);

        floating(51, 7, 3);
        coins(51, 248f, 3);
        floating(56, 9, 3);
        coins(56, 312f, 3);
        heart(57, 344f);
        bat(54, 11);
        slime(50, 49, 58);
        floating(61, 5, 3);
        coinArc(60, 5, 200f, 40f);

        slime(68, 66, 74);
        rock(72, 2);
        spikes(76, 2);
        coinArc(75, 4, 130f, 70f);
        floating(78, 6, 5);
        coins(78, 216f, 5);
        spikes(82, 3);
        bat(80, 8);
        bat(86, 8);
        slime(88, 86, 89);
        coinArc(90, 3, 140f, 40f);

        floating(96, 7, 3);
        coins(96, 248f, 3);
        floating(101, 9, 3);
        coins(101, 312f, 3);
        bat(99, 11);
        slime(105, 103, 109);
        floating(111, 5, 2);
        coinArc(110, 4, 190f, 40f);

        floating(120, 6, 4);
        floating(140, 6, 4);
        coins(120, 216f, 4);
        coins(140, 216f, 4);
        heart(121, 250f);
        boss = new Boss(132 * T, 3 * T, 118 * T, 145 * T, 26, "GUARDIAN DE CRISTAL", 0.55f, 0.85f, 1.2f);
        enemies.add(boss);
        goal.set(147 * T, 3 * T, 48f, 96f);

        scenery(new int[]{4, 18, 30, 42, 55, 70, 83, 100, 124, 144},
                new int[]{2, 9, 16, 38, 50, 66, 74, 88, 107, 118, 130, 138},
                new int[]{6, 12, 21, 33, 47, 59, 72, 81, 97, 106, 116, 126, 135, 143});
    }

    // ============================================================ NIVEL 3
    private void buildCastle() {
        name = "NIVEL 3 - CASTILLO PERDIDO";
        width = 180 * T;
        bgTint = new float[]{1f, 0.55f, 0.6f};
        terrainTint = new float[]{1.1f, 0.8f, 0.85f};

        ground(0, 20, 3);
        ground(24, 40, 3);
        ground(45, 62, 3);
        ground(66, 80, 5);
        ground(84, 100, 3);
        ground(104, 125, 3);
        ground(129, 180, 3);
        playerStart.set(3 * T, 3 * T);

        coins(6, 128f, 4);
        slime(12, 8, 18);
        bat(16, 8);
        floating(21, 4, 2);
        coinArc(20, 5, 150f, 70f);

        spikes(28, 3);
        floating(27, 6, 5);
        coins(27, 216f, 5);
        coinArc(27, 5, 130f, 60f);
        bat(32, 9);
        slime(36, 34, 39);
        floating(41, 5, 3);
        coinArc(40, 5, 200f, 40f);

        rock(48, 2);
        slime(50, 49, 53);
        bat(55, 8);
        floating(50, 7, 3);
        coins(50, 248f, 3);
        spikes(55, 2);
        coinArc(54, 4, 130f, 70f);
        floating(63, 4, 2);

        slime(68, 67, 78);
        floating(69, 8, 3);
        coins(69, 280f, 3);
        floating(74, 10, 3);
        coins(74, 344f, 3);
        heart(75, 376f);
        bat(72, 12);
        floating(81, 6, 2);
        coinArc(80, 4, 210f, 40f);

        spikes(88, 2);
        spikes(93, 2);
        floating(87, 6, 4);
        coins(87, 216f, 4);
        slime(90, 90, 92);
        bat(86, 8);
        bat(96, 8);
        floating(101, 4, 2);
        coinArc(100, 4, 150f, 40f);

        rock(108, 1);
        rock(112, 2);
        floating(110, 7, 3);
        coins(110, 248f, 3);
        spikes(116, 3);
        coinArc(115, 5, 130f, 70f);
        bat(114, 9);
        slime(120, 118, 123);
        floating(126, 5, 2);
        coinArc(125, 4, 190f, 40f);

        floating(138, 6, 4);
        floating(168, 6, 4);
        coins(138, 216f, 4);
        coins(168, 216f, 4);
        heart(140, 250f);
        heart(169, 250f);
        boss = new Boss(160 * T, 3 * T, 133 * T, 174 * T, 32, "REY TROLL OSCURO", 0.6f, 0.45f, 0.8f);
        enemies.add(boss);
        goal.set(176 * T, 3 * T, 48f, 96f);

        scenery(new int[]{3, 15, 26, 33, 48, 60, 72, 90, 106, 122, 136, 148, 166},
                new int[]{1, 9, 22, 38, 54, 69, 82, 97, 111, 119, 132, 144, 156, 172},
                new int[]{7, 18, 30, 46, 63, 77, 94, 113, 127, 141, 152, 163});
    }
}
