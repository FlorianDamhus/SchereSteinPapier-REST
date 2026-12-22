package de.vs.ssp;

// Die Objekte die als JSON zwischen Client und Server hin und her geschickt werden
public class Nachrichten {

    public record JoinRequest(String name) {
    }

    public record JoinAntwort(int spielID, int spielerNr, int anzahlRunden) {
    }

    public record ZugRequest(int spielerNr, Wahl wahl) {
    }

    public record Status(String gegnerName, int runde, Wahl meineWahl, Wahl gegnerWahl,
                         Ergebnis ergebnis, int meinePunkte, int gegnerPunkte, boolean spielVorbei) {
    }
}
