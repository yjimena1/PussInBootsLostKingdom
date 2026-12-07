package com.badlogic.gdx.utils.viewport;

import com.badlogic.gdx.math.Vector2; import com.badlogic.gdx.graphics.Camera;
public abstract class Viewport { public float ww=800, wh=480; public float getWorldWidth(){return ww;} public float getWorldHeight(){return wh;} public void apply(){}
    public void update(int w,int h,boolean c){} public Vector2 unproject(Vector2 v){ return v; } }
