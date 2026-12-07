package com.badlogic.gdx.math;

public class MathUtils {
    public static final float PI = (float)Math.PI, PI2 = PI*2f;
    private static final java.util.Random R = new java.util.Random(1);
    public static float sin(float r){ return (float)Math.sin(r);} public static float cos(float r){ return (float)Math.cos(r);}
    public static float random(float a,float b){ return a + R.nextFloat()*(b-a);}
    public static boolean randomBoolean(){ return R.nextBoolean(); }
    public static float clamp(float v,float a,float b){ return Math.max(a, Math.min(b, v)); }
}
