package agh.po.symulator;

public class Silnik extends Komponent {
    protected int moc;
    protected int cylindry;
    protected float pojemnosc;
    protected int maxObroty;
    protected int obroty;

    protected boolean wlaczony;

    public Silnik(String nazwa, float cena, float waga, int moc, int cylindry, float pojemnosc, int maxObroty) {
        super(nazwa, cena, waga);
        this.moc = moc;
        this.cylindry = cylindry;
        this.pojemnosc = pojemnosc;
        this.maxObroty = maxObroty;
    }

    public void uruchom() {
        if (this.wlaczony) return;
        this.wlaczony = true;
        this.obroty = 500;
    }

    public void zatrzymaj() {
        if (!this.wlaczony) return;
        this.wlaczony = false;
        this.obroty = 0;
    }

    public void zwiekszObroty() {
        if (! wlaczony) return;
        obroty += 100;
        if (obroty >= maxObroty) obroty = maxObroty;
    }

    public void zmniejszObroty() {
        if (!wlaczony) return;
        obroty -= 100;
        if (obroty <= 500) obroty = 500;
    }

    public int getMoc() { return this.moc; }
    public int getCylindry() { return this.cylindry; }
    public float getPojemnosc() { return this.pojemnosc; }
    public float getMaxObroty() { return this.maxObroty; }
    public int getObroty() { return this.obroty; }
    public boolean isWlaczony() { return this.wlaczony; }
}
