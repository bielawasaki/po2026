package agh.po.symulator;

public class Position {
    public float x;
    public float y;

    public Position(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void przemiesc(float dt, float v, Position cel) {
        float droga = dt * v;
        Position vector = new Position(cel.x - this.x, cel.y - this.y);
        float vectorLength = (float)Math.sqrt(vector.x*vector.x + vector.y*vector.y);
        if (droga >= vectorLength) {
            this.x = cel.x;
            this.y = cel.y;
            return;
        }

        float scale = droga/vectorLength;

        Position newPos = new Position(this.x + scale*vector.x, this.y + scale*vector.y);
        this.x = newPos.x;
        this.y = newPos.y;
    }
}
