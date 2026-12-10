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
        Position W = new Position(cel.x - this.x, cel.y - this.y);
        float vectorLength = (float)Math.sqrt(W.x*W.x + W.y*W.y);
        if (droga >= vectorLength) {
            this.x = cel.x;
            this.y = cel.y;
            return;
        }

        float scale = droga/vectorLength;

        Position newPos = new Position(this.x + scale*W.x, this.y + scale*W.y);
        this.x = newPos.x;
        this.y = newPos.y;
    }
}
