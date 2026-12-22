package de.vs.ssp;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Scanner;

public class SpielClient {

    private static RestClient client = RestClient.create("http://localhost:8080");

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.print("Dein Name: ");
            String name = scanner.nextLine().trim();

            Nachrichten.JoinAntwort join = client.post()
                    .uri("/spiele")
                    .body(new Nachrichten.JoinRequest(name))
                    .retrieve()
                    .body(Nachrichten.JoinAntwort.class);
            int id = join.spielID();
            int nr = join.spielerNr();

            // bei REST kann der Server nicht von sich aus was schicken, deshalb fragen wir immer wieder nach
            System.out.println("Warte auf einen Gegner ...");
            Nachrichten.Status status = holeStatus(id, nr);
            while (status.gegnerName() == null) {
                Thread.sleep(500);
                status = holeStatus(id, nr);
            }
            System.out.println("Gegner gefunden: " + status.gegnerName()
                    + " (Spiel " + id + ", " + join.anzahlRunden() + " Runden)");

            while (!status.spielVorbei()) {
                int runde = status.runde();
                Wahl wahl = eingabe(scanner);

                client.post()
                        .uri("/spiele/{id}/zug", id)
                        .body(new Nachrichten.ZugRequest(nr, wahl))
                        .retrieve()
                        .toBodilessEntity();

                System.out.println("Warte auf " + status.gegnerName() + " ...");
                while (status.runde() == runde) {
                    Thread.sleep(500);
                    status = holeStatus(id, nr);
                }

                System.out.println("Runde " + runde + ": " + status.meineWahl() + " gegen "
                        + status.gegnerWahl() + " -> " + status.ergebnis());
                System.out.println("Stand: " + status.meinePunkte() + " : " + status.gegnerPunkte());
            }

            if (status.meinePunkte() > status.gegnerPunkte()) {
                System.out.println("Du hast das Spiel gewonnen!");
            } else if (status.meinePunkte() < status.gegnerPunkte()) {
                System.out.println("Du hast das Spiel verloren.");
            } else {
                System.out.println("Das Spiel endet unentschieden.");
            }
        } catch (RestClientException e) {
            System.out.println("Fehler bei der Verbindung zum Server: " + e.getMessage());
        }
    }

    private static Nachrichten.Status holeStatus(int id, int nr) {
        return client.get()
                .uri("/spiele/{id}?spielerNr={nr}", id, nr)
                .retrieve()
                .body(Nachrichten.Status.class);
    }

    private static Wahl eingabe(Scanner scanner) {
        while (true) {
            System.out.print("Deine Wahl (1 = Schere, 2 = Stein, 3 = Papier): ");
            String zeile = scanner.nextLine().trim();
            switch (zeile) {
                case "1": return Wahl.SCHERE;
                case "2": return Wahl.STEIN;
                case "3": return Wahl.PAPIER;
                default: System.out.println("Ungültige Eingabe.");
            }
        }
    }
}
