package agh.po.symulator;

public enum RodzajSkrzyni {
    MANUALNA_5("Manualna 5-biegowa", 3000, 35, "manualna", 5),
    MANUALNA_6("Manualna 6-biegowa", 5000, 45, "manualna", 6);

    private final String nazwa;
    private final float cena;
    private final float waga;
    private final String typ;
    private final int liczbaBiegow;

    RodzajSkrzyni(String nazwa, float cena, float waga,
                  String typ, int liczbaBiegow) {

        this.nazwa = nazwa;
        this.cena = cena;
        this.waga = waga;
        this.typ = typ;
        this.liczbaBiegow = liczbaBiegow;
    }

    public SkrzyniaBiegow utworz(Sprzeglo sprzeglo) {
        return new SkrzyniaBiegow(
                nazwa, cena, waga, typ,
                liczbaBiegow, sprzeglo
        );
    }

    @Override
    public String toString() {
        return nazwa;
    }
}