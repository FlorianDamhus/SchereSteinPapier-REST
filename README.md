# Schere Stein Papier - REST

Fortsetzung der Schere-Stein-Papier-Aufgabe (vorher mit TCP-Sockets und gRPC), jetzt als REST-Schnittstelle mit Spring Boot.

## Starten

1. `SpielServer` starten (läuft auf Port 8080)
2. `SpielClient` zweimal starten, jeder Client ist ein Spieler

Oder über die Konsole: `./mvnw spring-boot:run`

## Schnittstelle

| Methode | Pfad | Beschreibung |
|---|---|---|
| POST | `/spiele` | Spiel beitreten, Body: `{"name": "Flo"}` |
| GET | `/spiele/{id}?spielerNr=0` | Aktuellen Stand abfragen |
| POST | `/spiele/{id}/zug` | Zug abgeben, Body: `{"spielerNr": 0, "wahl": "STEIN"}` |

Da der Server bei REST nichts von sich aus an den Client schicken kann, fragt der Client den Stand regelmäßig ab (Polling).
Es werden 3 Runden gespielt.
