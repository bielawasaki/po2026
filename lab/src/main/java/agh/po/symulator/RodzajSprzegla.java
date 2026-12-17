package agh.po.symulator;

public enum RodzajSprzegla {
    STANDARDOWE("Standardowe", 500, 10),
    SPORTOWE("Sportowe", 1500, 8);

    private final String nazwa;
    private final float cena;
    private final float waga;

    RodzajSprzegla(String nazwa, float cena, float waga) {
        this.nazwa = nazwa;
        this.cena = cena;
        this.waga = waga;
    }

    public Sprzeglo utworz() {
        return new Sprzeglo(nazwa, cena, waga);
    }

    @Override
    public String toString() {
        return nazwa;
    }
}