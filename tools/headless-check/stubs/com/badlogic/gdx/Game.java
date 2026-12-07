package com.badlogic.gdx;

public abstract class Game {
    private Screen screen;
    public abstract void create();
    public void setScreen(Screen s){ if(screen!=null) screen.hide(); screen=s; if(s!=null){ s.show(); } }
    public Screen getScreen(){ return screen; }
    public void dispose(){}
}
