package com.badlogic.gdx.utils;

public class Array<T> {
    public final java.util.ArrayList<T> items = new java.util.ArrayList<T>();
    public int size;
    public Array(){} public Array(boolean o,int c){} public Array(int c){}
    public void add(T t){ items.add(t); size=items.size(); }
    public T get(int i){ return items.get(i); }
    public T removeIndex(int i){ T t=items.remove(i); size=items.size(); return t; }
    public void clear(){ items.clear(); size=0; }
}
