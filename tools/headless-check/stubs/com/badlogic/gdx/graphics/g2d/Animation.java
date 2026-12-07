package com.badlogic.gdx.graphics.g2d;

import com.badlogic.gdx.utils.Array;
public class Animation<T> { public enum PlayMode { NORMAL, LOOP }
    public Animation(float d, Array<? extends T> k, PlayMode m){} public T getKeyFrame(float t, boolean l){return null;} public T getKeyFrame(float t){return null;} }
