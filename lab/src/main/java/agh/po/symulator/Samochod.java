package agh.po.symulator;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class Samochod extends Thread {
    protected String nrRejestracyjny;
    protected String model;
    protected int predkoscMax;

    protected Position position;
    protected boolean stanWylaczenia;

    protected SkrzyniaBiegow skrzyniaBiegow;
    protected Silnik silnik;

    protected Position cel;
    protected double kat = 0;

    private final List<SamochodListener> listeners = new CopyOnWriteArrayList<>();

    public Samochod(String model, String nrRejestracyjny, int predkoscMax, SkrzyniaBiegow skrzyniaBiegow, Silnik silnik) {
        this.model = model;
        this.nrRejestracyjny = nrRejestracyjny;
        this.predkoscMax = predkoscMax;

        this.skrzyniaBiegow = skrzyniaBiegow;
        this.silnik = silnik;

        this.position = new Position(0, 0);
        this.cel = new Position(position.x, position.y);

        setDaemon(true);
        start();
    }

    public String getNrRejestracyjny() { return this.nrRejestracyjny; }
    public String getModel() { return this.model; }
    public int getPredkoscMax() { return this.predkoscMax; }

    public Position getPosition() { return this.position; }
    public boolean getStanWylaczenia() { return this.stanWylaczenia; }

    public SkrzyniaBiegow getSkrzyniaBiegow() { return this.skrzyniaBiegow; }
    public Silnik getSilnik() { return this.silnik; }

    public Position getCel() { return this.cel; }
    public synchronized void setCel(Position newCel) {
        this.cel = new Position(newCel.x, newCel.y);
        notifyListeners();
    }
    public double getKat() { return this.kat; }

    public synchronized boolean czyDotarlDoCelu() { return this.position.x == this.cel.x && this.position.y == this.cel.y; }

    public synchronized float getPredkosc() {
        if (!silnik.isWlaczony()) return 0;
        if (skrzyniaBiegow.getSprzeglo().getStanSprzegla()) return 0;
        if (skrzyniaBiegow.getAktualnyBieg() == 0) return 0;
        if (czyDotarlDoCelu()) return 0;

        float wspolczynnikObrotow = (float) silnik.getObroty() / silnik.getMaxObroty();
        float wspolczynnikBiegu = (float) skrzyniaBiegow.getAktualnyBieg() / skrzyniaBiegow.getLiczbaBiegow();

        return predkoscMax * wspolczynnikObrotow * wspolczynnikBiegu;
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();

        while (!isInterrupted()) {
            long now = System.nanoTime();

            float dt = (now - lastTime) / 1_000_000_000f;
            lastTime = now;

            dt = Math.min(dt, 0.1f);

            aktualizuj(dt);

            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public synchronized void aktualizuj(float dt) {
        float predkosc = getPredkosc();

        if (predkosc <= 0)
            return;

        position.przemiesc(dt, predkosc / 3.6f, cel);

        float dx = cel.x - position.x;
        float dy = cel.y - position.y;

        if (Math.hypot(dx, dy) > 0.1) {
            this.kat = Math.toDegrees(Math.atan2(dy, dx));
        }

        position.przemiesc(dt, predkosc / 3.6f, cel);

        notifyListeners();
    }

    public void addListener(SamochodListener listener) {
        listeners.add(listener);
    }

    public void removeListener(SamochodListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (SamochodListener listener : listeners) {
            listener.update();
        }
    }

    public synchronized void wlacz() {
        silnik.uruchom();
        notifyListeners();
    }

    public synchronized void wylacz() {
        silnik.zatrzymaj();
        notifyListeners();
    }

    public synchronized void dodajGazu() {
        silnik.zwiekszObroty();
        notifyListeners();
    }

    public synchronized void ujmijGazu() {
        silnik.zmniejszObroty();
        notifyListeners();
    }

    public synchronized void wcisnijSprzeglo() {
        skrzyniaBiegow.wcisnijSprzeglo();
        notifyListeners();
    }

    public synchronized void puscSprzeglo() {
        skrzyniaBiegow.puscSprzeglo();
        notifyListeners();
    }

    public synchronized void zwiekszBieg() throws Exception {
        skrzyniaBiegow.zmienBieg(
            skrzyniaBiegow.getAktualnyBieg() + 1
        );
        notifyListeners();
    }

    public synchronized void zmniejszBieg() throws Exception {
        skrzyniaBiegow.zmienBieg(
            skrzyniaBiegow.getAktualnyBieg() - 1
        );
        notifyListeners();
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
