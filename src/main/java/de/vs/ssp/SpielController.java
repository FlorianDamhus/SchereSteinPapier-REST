package de.vs.ssp;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/spiele")
public class SpielController {

    private Map<Integer, Spiel> spiele = new HashMap<>();
    private int naechsteID = 1;
    private Spiel offenesSpiel = null;
    private int offeneID;

    // POST /spiele -> einem Spiel beitreten (oder ein neues aufmachen)
    @PostMapping
    public synchronized Nachrichten.JoinAntwort join(@RequestBody Nachrichten.JoinRequest request) {
        int nr;
        int id;
        if (offenesSpiel == null) {
            id = naechsteID;
            naechsteID++;
            offenesSpiel = new Spiel(request.name());
            offeneID = id;
            spiele.put(id, offenesSpiel);
            nr = 0;
        } else {
            id = offeneID;
            offenesSpiel.zweiterSpieler(request.name());
            offenesSpiel = null;
            nr = 1;
        }
        System.out.println(request.name() + " ist in Spiel " + id + " (Spieler " + nr + ")");
        return new Nachrichten.JoinAntwort(id, nr, Spiel.RUNDEN);
    }

    // GET /spiele/{id}?spielerNr=0 -> aktuellen Stand abfragen
    @GetMapping("/{id}")
    public Nachrichten.Status status(@PathVariable int id, @RequestParam int spielerNr) {
        return findeSpiel(id).getStatus(spielerNr);
    }

    // POST /spiele/{id}/zug -> Schere, Stein oder Papier abgeben
    @PostMapping("/{id}/zug")
    public void zug(@PathVariable int id, @RequestBody Nachrichten.ZugRequest request) {
        if (!findeSpiel(id).ziehen(request.spielerNr(), request.wahl())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Zug gerade nicht moeglich");
        }
    }

    private synchronized Spiel findeSpiel(int id) {
        Spiel spiel = spiele.get(id);
        if (spiel == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Spiel " + id + " gibt es nicht");
        }
        return spiel;
    }
}
