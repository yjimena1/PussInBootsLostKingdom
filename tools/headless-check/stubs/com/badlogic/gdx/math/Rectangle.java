package com.badlogic.gdx.math;

public class Rectangle { public float x,y,width,height;
    public Rectangle(){} public Rectangle(float x,float y,float w,float h){set(x,y,w,h);}
    public Rectangle set(float x,float y,float w,float h){this.x=x;this.y=y;width=w;height=h;return this;}
    public boolean overlaps(Rectangle r){ return x < r.x + r.width && x + width > r.x && y < r.y + r.height && y + height > r.y; }
    public boolean contains(float px,float py){ return x <= px && x + width >= px && y <= py && y + height >= py; } }
