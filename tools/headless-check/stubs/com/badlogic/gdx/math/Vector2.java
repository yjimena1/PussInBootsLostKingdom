package com.badlogic.gdx.math;

public class Vector2 { public float x,y; public Vector2(){} public Vector2(float x,float y){this.x=x;this.y=y;}
    public Vector2 set(float x,float y){this.x=x;this.y=y;return this;} public Vector2 scl(float s){x*=s;y*=s;return this;} }
