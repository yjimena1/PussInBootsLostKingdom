package com.badlogic.gdx.graphics.glutils;

import com.badlogic.gdx.math.Matrix4;
public class ShapeRenderer { public enum ShapeType { Line, Filled } public void setProjectionMatrix(Matrix4 m){} public void begin(ShapeType t){} public void end(){}
    public void setColor(float r,float g,float b,float a){} public void rect(float x,float y,float w,float h){} public void dispose(){} }
