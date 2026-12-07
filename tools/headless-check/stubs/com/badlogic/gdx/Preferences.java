package com.badlogic.gdx;

public interface Preferences { int getInteger(String k,int d); Preferences putInteger(String k,int v); void flush(); }
