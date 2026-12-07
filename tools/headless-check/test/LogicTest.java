package com.lostkingdom.puss;

import com.badlogic.gdx.math.Rectangle;

public class LogicTest {
    static int fails = 0;
    static void check(boolean ok, String msg) { System.out.println((ok ? "[OK]   " : "[FAIL] ") + msg); if (!ok) fails++; }

    public static void main(String[] a) {
        Assets assets = new Assets(); assets.soundOn = false;
        Effects fx = new Effects();
        final float dt = 1f / 60f;

        // ---- 1. Fisica del salto en suelo plano
        Level flat = Level.create(0);
        Player p = new Player(3 * 32, 96);
        TouchControls in = new TouchControls();
        for (int i = 0; i < 10; i++) p.update(dt, in, flat, fx, assets);
        check(p.onGround, "el jugador se queda apoyado en el suelo");
        float y0 = p.bounds.y, apex = y0;
        in.jumpHeld = true; in.jumpPressed = true;
        for (int i = 0; i < 120; i++) { p.update(dt, in, flat, fx, assets); in.jumpPressed = false; apex = Math.max(apex, p.bounds.y); }
        System.out.printf("       altura maxima de salto = %.1f px (%.1f tiles)%n", apex - y0, (apex - y0) / 32f);
        check(apex - y0 > 120 && apex - y0 < 135, "altura de salto ~128 px");
        check(p.onGround, "vuelve a aterrizar tras saltar");

        for (int idx = 0; idx < Constants.LEVEL_COUNT; idx++) runLevel(idx, assets, fx, dt);

        Level l3 = Level.create(0); Player pf = new Player(29 * 32, 200);
        TouchControls n = new TouchControls();
        for (int i = 0; i < 200; i++) pf.update(dt, n, l3, fx, assets);
        check(pf.isDead() && pf.hp == 0, "caer a un foso mata al jugador");
        System.out.println(fails == 0 ? "TODAS LAS COMPROBACIONES PASARON" : fails + " COMPROBACIONES FALLARON");
        System.exit(fails == 0 ? 0 : 1);
    }

    static void runLevel(int idx, Assets assets, Effects fx, float dt) {
        Level lv = Level.create(idx);
        String tag = "[nivel " + (idx + 1) + "] ";
        System.out.println("-- " + lv.name + " (" + (int) (lv.width / 32) + " tiles, " + lv.enemies.size + " enemigos, jefe " + lv.boss.name + " hp " + lv.boss.maxHp + ")");
        check(!lv.goalOpen, tag + "el portal empieza cerrado");
        Player pl = new Player(lv.playerStart.x, lv.playerStart.y); pl.hp = 60; // bot torpe: vida extra
        TouchControls c = new TouchControls();
        int coins = 0, kills = 0, hurts = 0; float t = 0; boolean won = false; int lastHp = pl.hp; float maxX = 0;
        boolean openedEarly = false;
        for (int step = 0; step < 60 * 400 && !won && !pl.isDead(); step++) {
            t += dt;
            bot(pl, lv, c);
            pl.update(dt, c, lv, fx, assets);
            for (int i = 0; i < lv.collectibles.size; i++) lv.collectibles.get(i).update(dt);
            for (int i = lv.enemies.size - 1; i >= 0; i--) { Enemy e = lv.enemies.get(i); e.update(dt, pl, lv); if (e.removed) lv.enemies.removeIndex(i); }
            for (int i = lv.projectiles.size - 1; i >= 0; i--) { Projectile pr = lv.projectiles.get(i); pr.update(dt, lv); if (pr.dead) lv.projectiles.removeIndex(i); }
            if (pl.attackActive()) {
                Rectangle atk = pl.getAttackBounds();
                for (int i = 0; i < lv.enemies.size; i++) {
                    Enemy e = lv.enemies.get(i);
                    if (e.isAlive() && e.bounds.overlaps(atk) && !(e == lv.boss && !lv.boss.activated)
                            && e.takeHit(1, pl.centerX(), pl.swingId) && !e.isAlive()) { kills++; if (e == lv.boss) lv.goalOpen = true; }
                }
            }
            for (int i = 0; i < lv.enemies.size; i++) {
                Enemy e = lv.enemies.get(i);
                if (e.canHurtPlayer() && e.bounds.overlaps(pl.bounds) && !(e == lv.boss && !lv.boss.activated)) pl.takeDamage(e.contactDamage, e.centerX());
            }
            for (int i = lv.projectiles.size - 1; i >= 0; i--)
                if (lv.projectiles.get(i).bounds.overlaps(pl.bounds)) { pl.takeDamage(1, lv.projectiles.get(i).bounds.x); lv.projectiles.removeIndex(i); }
            for (int i = 0; i < lv.platforms.size; i++) { Platform pf = lv.platforms.get(i); if (pf.isHazard() && pf.bounds.overlaps(pl.bounds)) pl.takeDamage(1, pf.bounds.x); }
            for (int i = 0; i < lv.collectibles.size; i++) {
                Collectible co = lv.collectibles.get(i);
                if (!co.collected && co.bounds.overlaps(pl.bounds) && co.type == Collectible.Type.COIN) { co.collected = true; coins++; }
            }
            if (pl.hp < lastHp) hurts++;
            lastHp = pl.hp;
            if (lv.goalOpen && lv.boss.hp > 0) openedEarly = true;
            if (lv.goal.overlaps(pl.bounds) && lv.goalOpen) won = true;
            maxX = Math.max(maxX, pl.centerX());
        }
        System.out.printf("       bot: x max=%.0f/%.0f t=%.1fs monedas=%d/%d derrotas=%d danos=%d%n", maxX, lv.width, t, coins, lv.totalCoins, kills, hurts);
        check(!pl.isDead() && won, tag + "recorrido completo hasta el portal tras derrotar al jefe");
        check(lv.boss.hp == 0 && !openedEarly, tag + "jefe derrotable y portal solo abre con el jefe muerto");

        Level cl = Level.create(idx); int unreachable = 0, embedded = 0, total = 0, overVoid = 0;
        for (int i = 0; i < cl.collectibles.size; i++) {
            Collectible co = cl.collectibles.get(i); total++;
            float cx = co.bounds.x + 12, cb = co.bounds.y; boolean reach = false;
            for (int j = 0; j < cl.platforms.size; j++) {
                Platform pf = cl.platforms.get(j);
                if (!pf.isSolid()) continue;
                float dx = Math.max(0, Math.max(pf.bounds.x - cx, cx - (pf.bounds.x + pf.bounds.width)));
                if (dx <= 160 && cb - pf.top() <= 123 + 40 - 2 && cb >= pf.top() - 40) reach = true;
                if (co.bounds.overlaps(pf.bounds) && !pf.isOneWay()) embedded++;
            }
            if (!reach) unreachable++;
        }
        check(unreachable == 0, tag + "monedas/corazones al alcance de un salto (" + total + " objetos, " + unreachable + " fuera)");
        check(embedded == 0, tag + "ninguna moneda incrustada en el terreno (" + embedded + ")");
        // decoracion: no debe flotar sobre fosos
        int floating = 0;
        for (int i = 0; i < cl.decor.size; i++) {
            Level.Decor d = cl.decor.get(i); float cx = d.x + d.w / 2; boolean sup = false;
            for (int j = 0; j < cl.platforms.size; j++) { Platform pf = cl.platforms.get(j); if (pf.type == Platform.Type.GROUND && cx >= pf.bounds.x && cx <= pf.bounds.x + pf.bounds.width) sup = true; }
            if (!sup) floating++;
        }
        check(floating == 0, tag + "decoracion siempre sobre suelo (" + floating + " flotando)");
        check(cl.goal.x + cl.goal.width < cl.width, tag + "portal dentro del nivel");
    }

    static boolean solidAt(Level l, float x, float yFrom, float yTo) {
        for (int i = 0; i < l.platforms.size; i++) {
            Platform p = l.platforms.get(i);
            if (!p.isSolid()) continue;
            if (x >= p.bounds.x && x <= p.bounds.x + p.bounds.width && p.top() <= yFrom + 1 && p.top() >= yTo) return true;
        }
        return false;
    }

    static float atkCool;
    static void bot(Player p, Level l, TouchControls c) {
        c.left = false; c.right = true;
        c.jumpPressed = false; c.attackPressed = false;
        float front = p.bounds.x + p.bounds.width;
        boolean jump = false;
        if (p.onGround) {
            if (!solidAt(l, front + 24, p.bounds.y + 2, p.bounds.y - 40)) jump = true;
            for (int i = 0; i < l.platforms.size; i++) {
                Platform pf = l.platforms.get(i);
                boolean ahead = pf.bounds.x > front - 1 && pf.bounds.x < front + 26;
                if (!ahead) continue;
                if (pf.isHazard() && pf.bounds.x < front + 70) jump = true;
                if ((pf.type == Platform.Type.ROCK || pf.type == Platform.Type.GROUND) && pf.top() > p.bounds.y + 1) jump = true;
            }
            for (int i = 0; i < l.platforms.size; i++) {
                Platform pf = l.platforms.get(i);
                if (pf.isHazard() && pf.bounds.x > front && pf.bounds.x < front + 50) jump = true;
            }
        }
        atkCool -= 1f / 60f;
        for (int i = 0; i < l.enemies.size; i++) {
            Enemy e = l.enemies.get(i);
            if (!e.isAlive()) continue;
            float d = e.centerX() - p.centerX();
            if (Math.abs(e.centerY() - p.centerY()) < 70 && d > -20 && d < 62) {
                c.right = d > 40 ? true : false; // se frena para golpear
                if (atkCool <= 0) { c.attackPressed = true; atkCool = 0.4f; }
            }
        }
        Boss b = l.boss;
        if (b.isAlive() && b.activated) {
            float d = b.centerX() - p.centerX();
            c.left = d < 0; c.right = d > 0;
            if (Math.abs(d) < 75 && atkCool <= 0) { c.attackPressed = true; atkCool = 0.4f; }
            if (Math.abs(d) < 75) { c.left = d < 0; c.right = d > 0; }
            jump = false;
        }
        if (jump) c.jumpPressed = true;
        c.jumpHeld = jump || !p.onGround;
    }
}
