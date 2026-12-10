package agh.po.symulator;

public class Samochod {
    protected String nrRejestracyjny;
    protected String model;
    protected int predkoscMax;

    protected Position position;
    protected boolean stanWylaczenia;

    protected SkrzyniaBiegow skrzyniaBiegow;
    protected Silnik silnik;

    protected Position cel;

    public Samochod(String model, String nrRejestracyjny, int predkoscMax, SkrzyniaBiegow skrzyniaBiegow, Silnik silnik) {
        this.model = model;
        this.nrRejestracyjny = nrRejestracyjny;
        this.predkoscMax = predkoscMax;

        this.skrzyniaBiegow = skrzyniaBiegow;
        this.silnik = silnik;

        this.position = new Position(0, 0);
        this.cel = new Position(position.x, position.y);
    }

    public String getNrRejestracyjny() { return this.nrRejestracyjny; }
    public String getModel() { return this.model; }
    public int getPredkoscMax() { return this.predkoscMax; }

    public Position getPosition() { return this.position; }
    public boolean getStanWylaczenia() { return this.stanWylaczenia; }

    public SkrzyniaBiegow getSkrzyniaBiegow() { return this.skrzyniaBiegow; }
    public Silnik getSilnik() { return this.silnik; }

    public Position getCel() { return this.cel; }
    public void setCel(Position newCel ) { this.cel = new Position(newCel.x, newCel.y); }

    public boolean czyDotarlDoCelu() { return this.position.x == this.cel.x && this.position.y == this.cel.y; }

    public float getPredkosc() {
        if (!silnik.isWlaczony()) return 0;
        if (skrzyniaBiegow.getSprzeglo().getStanSprzegla()) return 0;
        if (skrzyniaBiegow.getAktualnyBieg() == 0) return 0;
        if (czyDotarlDoCelu()) return 0;

        float wspolczynnikObrotow = (float) silnik.getObroty() / silnik.getMaxObroty();
        float wspolczynnikBiegu = (float) skrzyniaBiegow.getAktualnyBieg() / skrzyniaBiegow.getLiczbaBiegow();

        return predkoscMax * wspolczynnikObrotow * wspolczynnikBiegu;
    }

    public void aktualizuj(float dt) {
        float predkosc = getPredkosc();

        if (predkosc <= 0)
            return;

        position.przemiesc(dt, predkosc / 3.6f, cel);
    }

    public static void main(String[] args) {
        Silnik silnik1 = new Silnik("BMW mocarny silnik", 5000, 150, 300, 4, 3, 7000);
        Sprzeglo sprzeglo1 = new Sprzeglo("Potezne sprzeglo", 700, 10);
        SkrzyniaBiegow skrzyniaBiegow1 = new SkrzyniaBiegow("ZF", 10000, 50, "automatyczna", 8, sprzeglo1);

        Samochod mercedes = new Samochod("Mercedes", "KR 12345", 300, skrzyniaBiegow1, silnik1);
        printInfo(mercedes);
    }

    public static void printInfo(Samochod samochod) {
        System.out.println("------SAMOCHOD------");
        System.out.println("Model: " + samochod.getModel());
        System.out.println("Nr rejestracyjny: " + samochod.getNrRejestracyjny());
        System.out.println("Prędkość max: " + samochod.getPredkoscMax());
        System.out.println("------SILNIK------");
        Silnik silnik = samochod.getSilnik();
        System.out.println("Nazwa: " + silnik.getNazwa());
        System.out.println("Cena: " + silnik.getCena() + "zł");
        System.out.println("Waga: " + silnik.getWaga() + "kg");
        System.out.println("Moc: " + silnik.getMoc() + "hp");
        System.out.println("Cylindry: " + silnik.getCylindry());
        System.out.println("Pojemność: " + silnik.getCylindry() + "l");
        System.out.println("Max obroty: " + silnik.getMaxObroty() + "RPM");
        System.out.println("------SKRZYNIA BIEGOW------");
        SkrzyniaBiegow skrzyniaBiegow = samochod.getSkrzyniaBiegow();
        System.out.println("Nazwa: " + skrzyniaBiegow.getNazwa());
        System.out.println("Cena: " + skrzyniaBiegow.getCena() + "zł");
        System.out.println("Waga: " + skrzyniaBiegow.getWaga() + "kg");
        System.out.println("Typ: " + skrzyniaBiegow.getTyp());
        System.out.println("Liczba biegow: " + skrzyniaBiegow.getLiczbaBiegow());
        System.out.println("------SPRZEGLO------");
        Sprzeglo sprzeglo = skrzyniaBiegow.getSprzeglo();
        System.out.println("Nazwa: " + sprzeglo.getNazwa());
        System.out.println("Cena: " + sprzeglo.getCena() + "zł");
        System.out.println("Waga: " + sprzeglo.getWaga() + "kg");
    }
}
