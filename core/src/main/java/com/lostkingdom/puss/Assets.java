package com.lostkingdom.puss;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/**
 * Envoltorio sobre com.badlogic.gdx.assets.AssetManager: carga todos los recursos
 * (texturas, sonidos, musica), construye las animaciones y libera todo en dispose().
 */
public class Assets implements Disposable {
    public static final String[] TEXTURES = {
            "cat.png", "slime.png", "bat.png", "boss.png", "coin.png", "heart.png", "portal.png",
            "spark.png", "slash.png", "fireball.png", "grass.png", "dirt.png", "platform.png",
            "rock.png", "spikes.png", "tree.png", "bush.png", "mushroom.png", "cloud.png",
            "bg_sky.png", "bg_far.png", "bg_mid.png", "btn_left.png", "btn_right.png",
            "btn_jump.png", "btn_attack.png", "btn_pause.png", "button.png", "panel.png"
    };
    public static final String[] SOUNDS = {
            "jump.wav", "attack.wav", "hit.wav", "coin.wav", "hurt.wav", "heart.wav",
            "boss.wav", "win.wav", "lose.wav", "click.wav"
    };
    public static final String MUSIC = "music.wav";

    public final AssetManager manager = new AssetManager();

    public BitmapFont font;
    public BitmapFont bigFont;
    public Texture white;
    public Music music;

    public Animation<TextureRegion> catIdle, catWalk, catRun, catAttack;
    public TextureRegion catJump, catFall, catHurt, catDead;
    public Animation<TextureRegion> slimeAnim, batAnim, bossWalk, coinAnim, portalAnim;
    public TextureRegion bossWindup, heartRegion;

    private final GlyphLayout layout = new GlyphLayout();
    private boolean built;
    public boolean soundOn = true;

    /** Encola todos los archivos; despues hay que llamar a update() hasta que devuelva true. */
    public void queueAll() {
        for (String t : TEXTURES) manager.load(t, Texture.class);
        for (String s : SOUNDS) manager.load(s, Sound.class);
        manager.load(MUSIC, Music.class);
    }

    public boolean update() { return manager.update(); }

    public float progress() { return manager.getProgress(); }

    /** Debe llamarse una vez cuando la carga ha terminado. */
    public void build() {
        if (built) return;
        built = true;
        for (String t : TEXTURES) tex(t).setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        TextureRegion[] cat = TextureRegion.split(tex("cat.png"), 64, 64)[0];
        catIdle = anim(cat, 0, 2, 0.5f, Animation.PlayMode.LOOP);
        catWalk = anim(cat, 2, 4, 0.13f, Animation.PlayMode.LOOP);
        catRun = anim(cat, 6, 4, 0.075f, Animation.PlayMode.LOOP);
        catJump = cat[10];
        catFall = cat[11];
        catAttack = anim(cat, 12, 3, Constants.ATTACK_TIME / 3f, Animation.PlayMode.NORMAL);
        catHurt = cat[15];
        catDead = cat[16];

        slimeAnim = anim(TextureRegion.split(tex("slime.png"), 48, 48)[0], 0, 2, 0.35f, Animation.PlayMode.LOOP);
        batAnim = anim(TextureRegion.split(tex("bat.png"), 48, 48)[0], 0, 2, 0.12f, Animation.PlayMode.LOOP);
        TextureRegion[] boss = TextureRegion.split(tex("boss.png"), 128, 128)[0];
        bossWalk = anim(boss, 0, 2, 0.28f, Animation.PlayMode.LOOP);
        bossWindup = boss[2];
        coinAnim = anim(TextureRegion.split(tex("coin.png"), 32, 32)[0], 0, 4, 0.12f, Animation.PlayMode.LOOP);
        portalAnim = anim(TextureRegion.split(tex("portal.png"), 64, 96)[0], 0, 3, 0.15f, Animation.PlayMode.LOOP);
        heartRegion = new TextureRegion(tex("heart.png"));

        Pixmap pm = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pm.setColor(Color.WHITE);
        pm.fill();
        white = new Texture(pm);
        pm.dispose();

        font = new BitmapFont();
        font.setUseIntegerPositions(false);
        font.getData().setScale(1.5f);
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        bigFont = new BitmapFont();
        bigFont.setUseIntegerPositions(false);
        bigFont.getData().setScale(3.6f);
        bigFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        music = manager.get(MUSIC, Music.class);
        music.setLooping(true);
        music.setVolume(0.35f);
    }

    private static Animation<TextureRegion> anim(TextureRegion[] row, int from, int count, float dur,
                                                 Animation.PlayMode mode) {
        Array<TextureRegion> frames = new Array<TextureRegion>();
        for (int i = 0; i < count; i++) frames.add(row[from + i]);
        return new Animation<TextureRegion>(dur, frames, mode);
    }

    public Texture tex(String name) { return manager.get(name, Texture.class); }

    public void play(String sound) { play(sound, 1f); }

    public void play(String sound, float volume) {
        if (!soundOn) return;
        String file = sound.endsWith(".wav") ? sound : sound + ".wav";
        manager.get(file, Sound.class).play(volume);
    }

    public void startMusic() {
        if (soundOn && music != null && !music.isPlaying()) music.play();
    }

    public void toggleSound() {
        soundOn = !soundOn;
        if (music != null) {
            if (soundOn) music.play(); else music.pause();
        }
    }

    // ---------------------------------------------------------------- utilidades de texto
    public float textWidth(BitmapFont f, String s) {
        layout.setText(f, s);
        return layout.width;
    }

    public float textHeight(BitmapFont f, String s) {
        layout.setText(f, s);
        return layout.height;
    }

    /** Dibuja texto con la esquina superior izquierda en (x, yTop). */
    public void text(SpriteBatch b, BitmapFont f, String s, float x, float yTop, Color c) {
        f.setColor(0f, 0f, 0f, c.a * 0.55f);
        f.draw(b, s, x + 2f, yTop - 2f);
        f.setColor(c);
        f.draw(b, s, x, yTop);
    }

    /** Texto centrado horizontalmente en cx y verticalmente en cy. */
    public void textCentered(SpriteBatch b, BitmapFont f, String s, float cx, float cy, Color c) {
        layout.setText(f, s);
        text(b, f, s, cx - layout.width / 2f, cy + layout.height / 2f, c);
    }

    @Override
    public void dispose() {
        if (font != null) font.dispose();
        if (bigFont != null) bigFont.dispose();
        if (white != null) white.dispose();
        manager.dispose();
    }
}
