package agh.po.symulator;

public enum RodzajSilnika {
    BENZYNOWY("Benzynowy 1.6", 5000, 110, 120, 4, 1.6f, 6500),
    DIESEL("Diesel 2.0 TDI", 7500, 165, 190, 4, 2.0f, 4500),
    SPORTOWY("Benzynowy V8 5.0", 18000, 220, 450, 8, 5.0f, 8000);

    private final String nazwa;
    private final float cena;
    private final float waga;
    private final int moc;
    private final int cylindry;
    private final float pojemnosc;
    private final int maxObroty;

    RodzajSilnika(String nazwa, float cena, float waga,
                  int moc, int cylindry, float pojemnosc,
                  int maxObroty) {

        this.nazwa = nazwa;
        this.cena = cena;
        this.waga = waga;
        this.moc = moc;
        this.cylindry = cylindry;
        this.pojemnosc = pojemnosc;
        this.maxObroty = maxObroty;
    }

    public Silnik utworz() {
        return new Silnik(nazwa, cena, waga, moc,
                          cylindry, pojemnosc, maxObroty);
    }

    @Override
    public String toString() {
        return nazwa;
    }
}