package com.badlogic.gdx.assets;

public class AssetManager { public <T> void load(String f, Class<T> c){} public void finishLoading(){} public boolean update(){return true;}
    public float getProgress(){return 1f;} public <T> T get(String f, Class<T> c){ return null; } public void dispose(){} }
