# Mystic Gems (Fabric, Minecraft Java 1.21.11)

**Stand:** Quellcode vollständig, aber noch NICHT kompiliert und NICHT im Spiel getestet.

## 1. Die .jar bauen

### Variante A: auf deinem PC
1. JDK 21 installieren (z. B. von adoptium.net).
2. ZIP entpacken, Terminal im Ordner `mysticgems` öffnen.
3. Windows: `gradlew.bat build` — Linux/macOS: `chmod +x gradlew && ./gradlew build`
4. Ergebnis: `build/libs/mysticgems-1.0.0.jar` (nicht die `-sources`-Datei). Der erste Build lädt viel herunter.

### Variante B: über GitHub (ohne Java auf dem PC)
1. Neues Repository anlegen und den **Inhalt** des Ordners hochladen, inklusive `.github`.
2. Tab "Actions" -> "Mod bauen" abwarten -> Artefakt `mysticgems-jar` herunterladen.

Schlägt der Build fehl: die Fehlermeldung kopieren und an Claude schicken.
Meldet Gradle, dass eine Version nicht existiert, die aktuelle Nummer für 1.21.11
von fabricmc.net/develop in `gradle.properties` eintragen.

## 2. Installieren (Server UND jeder Spieler)
1. Fabric Loader für 1.21.11 installieren (fabricmc.net/use).
2. In den Ordner `mods`: Fabric API für 1.21.11 und `mysticgems-1.0.0.jar`.

## 3. Freischaltung
| Gem | Bedingung |
|---|---|
| Dunkelrot | Netherit-Hacke am Schmiedetisch herstellen |
| Dunkelblau | Advancement "Es verbreitet sich" |
| Dunkelgelb | Raid gewinnen (Advancement "Held des Dorfes") |
| Dunkellila | Drachenei im Inventar haben |

## 4. Tasten (änderbar unter Steuerung -> Mystic Gems)
| Fähigkeit | Taste | Cooldown (Standard) |
|---|---|---|
| Tiermenü / verwandeln | R | 10 s |
| Zurückverwandeln | V | 0 s |
| Teleport (Enderman, Shulker) | G | 5 s |
| Feuerball (Blaze, Ghast) | H | 4 s |
| Sprung (Frosch, Hase, Ziege, Pferd, Spinnen, Schleim) | J | 3 s |
| Spucken (Lama, Schneegolem; wirft einen Schneeball) | K | 2 s |
| Explosion (Creeper, ohne Blockschaden) | N | 30 s |
| Phantom rufen / entfernen | B | 30 s |
| Absteigen | Z | 0 s |
| Selbst schrumpfen / vergrößern | Y / U | 45 s |
| Anderen schrumpfen / vergrößern | I / O | 60 s |
| Inventar-Mix | M | 120 s |

**Phantom:** Maus lenkt, W/S/A/D fliegen, Leertaste steigen, Sprint-Taste sinken.
Tipp: Falls eine Standardtaste schon belegt ist, in der Steuerung umlegen.

## 5. Commands (nur Operatoren, mit Tab-Vervollständigung)
    /mystic give <Spieler> <red|blue|yellow|purple>
    /mystic remove <Spieler> <gem>
    /mystic list <Spieler>
    /mystic cooldown <gem> <fähigkeit> <sekunden>    z. B. /mystic cooldown purple mix 60
    /mystic cooldown reset <gem> <fähigkeit>         Standardwert + laufende Cooldowns löschen
    /mystic cooldown resetall
    /mystic cooldowns
    /mystic reload
    /mystic help
Fähigkeitsnamen: morph revert teleport fireball leap spit explode summon dismount
shrinkself growself shrinkother growother mix

## 6. Konfiguration und Speicherung
- `config/mysticgems.json`: Cooldowns, Dauer und Stärke der Größenänderung, Reichweiten, Actionbar.
- `<Welt>/mysticgems.json`: Besitz, Freischaltungen, Tiere, Cooldowns.

## 7. Grenzen
- Tiermenü nutzt die Spawn-Ei-Symbole. Der Enderdrache ist nicht wählbar.
- Nicht jedes Tier hat Spezialfähigkeiten; alle übernehmen Aussehen und Hitbox, Leben wird auf 3–20 Herzen begrenzt.
- Manche tiereigenen Animationen (z. B. Flügelschlag) können bei Verwandlungen stillstehen.
- Ohne den Gem-Gegenstand bleiben freigeschaltete Fähigkeiten erhalten (Besitz ist am Spieler gespeichert).

## 8. Testplan (mit 2 Spielern)
- [ ] Jeder Gem wird genau einmal freigeschaltet, auch bei vollem Inventar
- [ ] Verwandlung für den anderen Spieler sichtbar; Fliegen, Klettern, Zurückverwandeln
- [ ] Nach Tod/Relog kein Flugrecht und keine falsche Größe übrig
- [ ] Phantom flüssig, verschwindet bei Absteigen/Tod/Disconnect
- [ ] Größenänderung in engem Gang: niemand steckt fest
- [ ] Inventar-Mix mit offener Kiste: nichts verschwindet oder verdoppelt sich
- [ ] Cooldowns bleiben nach Serverneustart
