package de.vs.ssp;

public class Spiel {

    public static final int RUNDEN = 3;

    private String[] namen = new String[2];
    private Wahl[] zuege = new Wahl[2];
    private Wahl[] letzteZuege = new Wahl[2];
    private int[] punkte = new int[2];
    private int runde = 1;

    public Spiel(String name) {
        namen[0] = name;
    }

    public synchronized void zweiterSpieler(String name) {
        namen[1] = name;
    }

    public synchronized boolean istVorbei() {
        return runde > RUNDEN;
    }

    // gibt false zurueck wenn der Spieler in dieser Runde schon gezogen hat
    public synchronized boolean ziehen(int nr, Wahl wahl) {
        if (zuege[nr] != null || istVorbei() || namen[1] == null) {
            return false;
        }
        zuege[nr] = wahl;

        if (zuege[0] != null && zuege[1] != null) {
            int gewinner = gewinner(zuege[0], zuege[1]);
            if (gewinner != -1) {
                punkte[gewinner]++;
            }
            letzteZuege[0] = zuege[0];
            letzteZuege[1] = zuege[1];
            zuege[0] = null;
            zuege[1] = null;
            runde++;
        }
        return true;
    }

    public synchronized Nachrichten.Status getStatus(int nr) {
        int gegner = 1 - nr;
        Ergebnis ergebnis = null;
        if (letzteZuege[0] != null) {
            int gewinner = gewinner(letzteZuege[0], letzteZuege[1]);
            if (gewinner == -1) {
                ergebnis = Ergebnis.UNENTSCHIEDEN;
            } else if (gewinner == nr) {
                ergebnis = Ergebnis.GEWONNEN;
            } else {
                ergebnis = Ergebnis.VERLOREN;
            }
        }
        return new Nachrichten.Status(namen[gegner], runde, letzteZuege[nr], letzteZuege[gegner],
                ergebnis, punkte[nr], punkte[gegner], istVorbei());
    }

    // -1 = unentschieden, 0 = a gewinnt, 1 = b gewinnt
    public static int gewinner(Wahl a, Wahl b) {
        if (a == b) {
            return -1;
        }
        if (a == Wahl.SCHERE && b == Wahl.PAPIER) return 0;
        if (a == Wahl.STEIN && b == Wahl.SCHERE) return 0;
        if (a == Wahl.PAPIER && b == Wahl.STEIN) return 0;
        return 1;
    }
}
