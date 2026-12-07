package com.badlogic.gdx;

public interface Screen { void show(); void render(float d); void resize(int w,int h); void pause(); void resume(); void hide(); void dispose(); }
