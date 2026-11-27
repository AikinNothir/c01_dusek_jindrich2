package raster;

public interface Raster {
    int getPixel(int x, int y);
    void setPixel(int x, int y, int color);
    int getWidth();
    int getHeight();
    void clear();
}
