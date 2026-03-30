package com.labpro.controller.components;

public class Dimension {
    private Integer length;
    private Integer width;
    private Integer height;

    public Dimension(){
        length = 0;
        width = 0;
        height = 0;
    }

    public Dimension(Integer l, Integer w, Integer h){
        length = l;
        width = w;
        height = h;
    }

    // Getter
    public Integer getLength(){ return length; }
    public Integer getWidth(){ return width; }
    public Integer getHeight(){ return height; }

    // Setter
    public void setLength(Integer l){ length = l; }
    public void setWidth(Integer w){ width = w; }
    public void setHeight(Integer h){ height = h; }

    public int getVolume(){ return length * width * height; }

    // Print
    public void print() {
        System.out.println("L = " + length + ", W = " + width + ", H = " + height + ", V = " + this.getVolume());
    }

    @Override
    public String toString(){
        return (length + " x " + width + " x " + height);
    }

    public boolean isDefault() {
        return length == 0 &&
                width == 0 &&
                height == 0;
    }
}
