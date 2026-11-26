package agh.po.symulator;

public class SkrzyniaBiegow extends Komponent {
    protected String typ;
    protected int liczbaBiegow;
    protected int aktualnyBieg;
    protected float aktualnePrzelozenie;
    protected Sprzeglo sprzeglo;

    protected boolean wcisnieteSprzeglo;

    public SkrzyniaBiegow(String nazwa, float cena, float waga, String typ, int liczbaBiegow, Sprzeglo sprzeglo) {
        super(nazwa, cena, waga);
        this.typ = typ;
        this.liczbaBiegow = liczbaBiegow;
        this.sprzeglo = sprzeglo;
    }

    public void wcisnijSprzeglo() {
        if (wcisnieteSprzeglo) return;
        wcisnieteSprzeglo = true;
    }

    public void puscSprzeglo() {
        if (!wcisnieteSprzeglo) return;
        wcisnieteSprzeglo = false;
    }

    public void zmienBieg(int bieg) throws Exception {
        if (bieg <= 0 || bieg > liczbaBiegow || bieg == this.aktualnyBieg) return;
        if (!wcisnieteSprzeglo) {
            throw new Exception("Sprzeglo musi byc wcisniete przy zmianie biegu");
        }
        this.aktualnyBieg = bieg;
    }

    public String getTyp() { return this.typ; }
    public int getLiczbaBiegow() { return this.liczbaBiegow; }
    public Sprzeglo getSprzeglo() { return this.sprzeglo; }
    public int getAktualnyBieg() { return this.aktualnyBieg; }
    public float getAktualnePrzelozenie() { return this.aktualnePrzelozenie; }
}
