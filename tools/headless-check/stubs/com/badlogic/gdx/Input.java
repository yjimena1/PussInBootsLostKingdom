package com.badlogic.gdx;

public interface Input {
    boolean isKeyPressed(int k); boolean isKeyJustPressed(int k); boolean isTouched(int p); int getX(int p); int getY(int p);
    int getX(); int getY(); boolean justTouched(); void setCatchKey(int k, boolean c);
    class Keys { public static final int A=29,D=32,LEFT=21,RIGHT=22,SPACE=62,W=51,UP=19,J=38,P=44,ESCAPE=131,BACK=4,ENTER=66,M=41,R=46,F1=244,NUM_1=8,NUM_2=9,NUM_3=10; }
}
