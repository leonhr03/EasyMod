# EasyMod – Anleitung

Diese Anleitung führt dich von null bis zur fertigen Mod. Du brauchst keine Vorkenntnisse in Fabric oder Minecraft-Modding.

**Inhalt**

1. [Was du brauchst](#1-was-du-brauchst)
2. [Projekt herunterladen](#2-projekt-herunterladen)
3. [Editor einrichten](#3-editor-einrichten): IntelliJ IDEA, VS Code, CodeX, Terminal
4. [Deiner Mod einen Namen geben](#4-deiner-mod-einen-namen-geben)
5. [Das erste eigene Item](#5-das-erste-eigene-item)
6. [Blöcke, Essen und Werkzeuge](#6-blöcke-essen-und-werkzeuge)
7. [Rezepte](#7-rezepte)
8. [Ereignisse und Befehle](#8-ereignisse-und-befehle)
9. [Eigene Texturen](#9-eigene-texturen)
10. [Die Mod weitergeben](#10-die-mod-weitergeben)
11. [Wenn etwas nicht klappt](#11-wenn-etwas-nicht-klappt)
12. [Wie EasyMod funktioniert](#12-wie-easymod-funktioniert)

---

## 1. Was du brauchst

- **Java 25 (JDK)**: z. B. [Eclipse Temurin 25](https://adoptium.net/temurin/releases/?version=25). Prüfen im Terminal:
  ```bash
  java -version     # sollte "25" anzeigen
  ```
- **Einen Editor**: am besten [IntelliJ IDEA Community](https://www.jetbrains.com/idea/download/) (kostenlos, beste Kotlin-Unterstützung). VS Code oder CodeX gehen auch.
- **Minecraft Java Edition** musst du für das Testen **nicht** installieren. Gradle lädt alles selbst herunter. Zum Spielen der fertigen Mod brauchst du Minecraft mit Fabric.
- Internet beim ersten Start (ca. 1 GB Downloads, danach geht es offline).

> Gradle (das Build-Werkzeug) musst du **nicht** installieren. Es kommt mit dem Projekt (`gradlew`).

## 2. Projekt herunterladen

**Mit GitHub-Konto (empfohlen):** Oben auf der GitHub-Seite **Use this template → Create a new repository**. Dann hast du deine eigene Kopie und kannst sie klonen:

```bash
git clone https://github.com/DEIN-NAME/DEINE-MOD.git
cd DEINE-MOD
```

**Ohne GitHub:** **Code → Download ZIP**, entpacken und den Ordner öffnen.

## 3. Editor einrichten

### IntelliJ IDEA (empfohlen)

1. **File → Open…** → den Projektordner auswählen (den mit `build.gradle`) → **Trust Project**.
2. IntelliJ erkennt Gradle und lädt alles (unten rechts läuft ein Balken). Beim ersten Mal dauert das einige Minuten.
3. Falls IntelliJ nach einem JDK fragt: **File → Project Structure → SDK → Add SDK → Download JDK… → Version 25**.
4. **Starten:** rechts das **Gradle**-Fenster öffnen (Elefant-Symbol) → **Tasks → fabric → runClient** doppelklicken.
   Danach steht „runClient“ oben in der Leiste, dann reicht der grüne ▶-Knopf.

Autovervollständigung: Tippe in deiner Mod-Datei z. B. `item` oder in einem `item("…") { }`-Block einfach los, dann zeigt IntelliJ alle Möglichkeiten. **Strg+Q** (macOS: **F1**) zeigt die Erklärung zum Befehl unter dem Cursor.

> Benutze immer die **Gradle-Tasks** (`runClient`) zum Starten, nicht selbst angelegte „Application“-Startkonfigurationen. Nur so werden Modelle, Übersetzungen und Texturen vorher erzeugt.

### VS Code

1. Erweiterungen installieren: **Kotlin** (von fwcd) und **Gradle for Java** (von Microsoft).
2. **Datei → Ordner öffnen…** → Projektordner.
3. Starten: Terminal öffnen (**Strg+`**) und eingeben:
   ```bash
   ./gradlew runClient
   ```
   oder links im **Gradle**-Bereich **Tasks → fabric → runClient** anklicken.

Die Kotlin-Unterstützung in VS Code ist einfacher als in IntelliJ. Vorschläge kommen, sind aber manchmal langsamer.

### CodeX

**Neues Projekt → Minecraft Mod (Easy)** legt ein fertiges EasyMod-Projekt an. Bestehende EasyMod-Projekte öffnest du einfach mit **Öffnen**. CodeX wählt JDK und Gradle automatisch und zeigt bei jedem Befehl die Erklärung an. Starten mit **Minecraft Client** und ▶.

### Nur Terminal

```bash
./gradlew runClient      # Minecraft mit deiner Mod starten
./gradlew runServer      # Test-Server starten
./gradlew build          # fertige .jar bauen → build/libs/
./gradlew runDatagen     # nur die Dateien erzeugen (Modelle, Rezepte …)
```

Unter Windows `gradlew.bat` statt `./gradlew`.

## 4. Deiner Mod einen Namen geben

Öffne `gradle.properties` und ändere den oberen Teil:

```properties
mod_id=meinemod                  # nur Kleinbuchstaben, Zahlen und _
mod_name=Meine Mod
mod_description=Gemacht mit EasyMod
mod_author=Dein Name
mod_version=1.0.0
mod_main=com.example.meinemod.MeineMod
```

Ändere danach in deiner Mod-Datei (`src/main/kotlin/…/MeineMod.kt`) die ID im Klammerausdruck, sodass sie **genau gleich** ist wie `mod_id`:

```kotlin
object MeineMod : EasyMod("meinemod") {
```

Wenn du auch den Namen des Objekts oder das Paket (`package …` ganz oben) änderst, passe `mod_main` an: `mod_main` = Paket + `.` + Objektname.

> Wenn die beiden IDs nicht übereinstimmen, zeigt EasyMod beim Start eine deutliche Fehlermeldung.

Den Namen in `settings.gradle` (`rootProject.name`) kannst du auch ändern. Er bestimmt nur den Projektnamen im Editor.

## 5. Das erste eigene Item

Jedes Item ist eine Zeile `val NAME = item("id") { … }` innerhalb deines Mod-Objekts:

```kotlin
val SAPPHIRE = item("sapphire") {
    name = "Sapphire"           // englischer Name
    german = "Saphir"           // deutscher Name
    rarity = ItemRarity.RARE    // Name wird hellblau
    color = 0x2255FF            // Farbe der Platzhalter-Textur
}
```

- Die **ID** (`"sapphire"`) besteht nur aus Kleinbuchstaben, Zahlen und `_`.
- Der **Variablenname** (`SAPPHIRE`) ist frei wählbar. Mit ihm sprichst du das Item später an, z. B. in Rezepten.
- Lässt du `name` weg, wird er aus der ID gebildet („Sapphire“).

Starte mit `runClient`. Das Item ist im Kreativ-Tab deiner Mod. Alle Einstellungen stehen in [BEFEHLE.md](BEFEHLE.md#item).

## 6. Blöcke, Essen und Werkzeuge

```kotlin
val SAPPHIRE_BLOCK = block("sapphire_block") {
    name = "Block of Sapphire"
    german = "Saphirblock"
    hardness = 5f
    sound = Sound.METAL
    needsPickaxe = true          // ohne Spitzhacke fällt nichts heraus
    minMaterial = Material.IRON  // mindestens Eisen-Spitzhacke
    light = 7                    // leuchtet ein bisschen
}

val SAPPHIRE_ORE = block("sapphire_ore") {
    name = "Sapphire Ore"
    german = "Saphirerz"
    hardness = 3f
    needsPickaxe = true
    drops = SAPPHIRE             // gibt beim Abbauen Saphire statt des Erzes
}

val MAGIC_COOKIE = food("magic_cookie") {
    name = "Magic Cookie"
    german = "Zauberkeks"
    hunger = 2
    saturation = 0.3f
    alwaysEdible = true
}

val SAPPHIRE_PICKAXE = pickaxe("sapphire_pickaxe") {
    name = "Sapphire Pickaxe"
    german = "Saphirspitzhacke"
    material = Material.DIAMOND  // Haltbarkeit und Abbaustärke wie Diamant
}
```

Werkzeuge: `sword`, `pickaxe`, `axe`, `shovel`, `hoe`. Mit `damage` und `speed` stellst du Schaden und Tempo ein.

## 7. Rezepte

Rezepte kommen in den `init { … }`-Block.

**Werkbank mit Muster:** Die drei Zeilen werden mit `/` getrennt, jedes Zeichen steht für eine Zutat, ein Leerzeichen für ein leeres Feld:

```kotlin
init {
    shaped(SAPPHIRE_BLOCK, "###/###/###", '#' to SAPPHIRE)
    shaped(SAPPHIRE_PICKAXE, "SSS/ | / | ", 'S' to SAPPHIRE, '|' to "stick")
}
```

**Ohne Muster** (Zutaten dürfen beliebig liegen):

```kotlin
shapeless(SAPPHIRE, SAPPHIRE_BLOCK, count = 9)
shapeless(MAGIC_COOKIE, "cookie", SAPPHIRE)
```

**Ofen:**

```kotlin
smelting(SAPPHIRE_ORE, SAPPHIRE)                     // 10 Sekunden
smelting("raw_iron", SAPPHIRE, xp = 1f, seconds = 5)
```

**Zutaten** können sein:
- deine eigenen Items und Blöcke (`SAPPHIRE`)
- Minecraft-Items als Text: `"diamond"`, `"stick"`, `"oak_planks"`, also der Name aus `/give @s minecraft:…` ohne `minecraft:`
- Items anderer Mods: `"andere_mod:irgendwas"`
- Minecraft-Klassen: `Items.DIAMOND`, `Blocks.STONE`

Vertippst du dich bei einem Namen (z. B. `"diamnd"`), stoppt der Start mit der Meldung `Unbekanntes Item: "diamnd"`.

## 8. Ereignisse und Befehle

Auch Ereignisse kommen in den `init { … }`-Block. Innerhalb der geschweiften Klammern kannst du direkt mit dem Spieler arbeiten (`say`, `give`, `heal` …):

```kotlin
init {
    // Spieler betritt die Welt
    onPlayerJoin {
        say("Hallo $name! Du hast $health Leben.")
        if (!isCreative) give(SAPPHIRE, 3)
    }

    // Rechtsklick mit einem Item
    onRightClick(SAPPHIRE) {
        effect(Effect.SPEED, seconds = 10, level = 2)
        lightning()
    }

    // Block abbauen
    onBlockBreak {
        if (isBlock("diamond_ore")) {
            say("Bonus!")
            dropItem(SAPPHIRE)
        }
        if (isBlock("bedrock")) cancel()   // verhindern
    }

    // eigener Chat-Befehl: /heilen
    command("heilen") {
        heal()
        feed()
        say("Du bist wieder fit!")
    }

    // jede Sekunde für jeden Spieler
    everySecond {
        if (y < 0) effect(Effect.NIGHT_VISION, seconds = 15)
    }
}
```

Alle Spieler-Befehle stehen in [BEFEHLE.md](BEFEHLE.md#was-du-mit-dem-spieler-machen-kannst).

## 9. Eigene Texturen

Ohne eigene Textur bekommt jedes Item und jeder Block automatisch eine bunte Platzhalter-Textur. Ihre Farbe stellst du mit `color = 0xRRGGBB` ein.

Für eigene Bilder:

1. Ein **PNG mit 16×16 Pixeln** malen (z. B. mit [Pixilart](https://www.pixilart.com), Aseprite, Paint.NET oder Piskel).
2. Als `textures/<id>.png` in den Projektordner legen, z. B. `textures/sapphire.png` oder `textures/sapphire_block.png`.
3. Neu starten. Fertig.

Werkzeuge und Schwerter werden automatisch schräg in der Hand gehalten.

## 10. Die Mod weitergeben

```bash
./gradlew build
```

Die Datei `build/libs/<mod_id>-<version>.jar` ist deine fertige Mod. So spielen andere sie:

1. [Fabric Loader](https://fabricmc.net/use/installer/) für Minecraft **26.4** installieren.
2. In den `mods`-Ordner legen:
   - deine `.jar`
   - [Fabric API](https://modrinth.com/mod/fabric-api)
   - [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
3. Minecraft mit dem Fabric-Profil starten.

Hochladen kannst du die Mod z. B. auf [Modrinth](https://modrinth.com) oder [CurseForge](https://www.curseforge.com/minecraft).

**Automatisch bauen auf GitHub:** Das Projekt enthält `.github/workflows/build.yml`. Bei jedem Push baut GitHub die `.jar` und hängt sie unter **Actions → letzter Lauf → Artifacts** an.

## 11. Wenn etwas nicht klappt

| Problem | Lösung |
| --- | --- |
| `Unsupported class file major version` / `requires Java 25` | Java 25 installieren. In IntelliJ: **Settings → Build Tools → Gradle → Gradle JVM → 25**. Im Terminal: `JAVA_HOME` auf das JDK 25 setzen. |
| `Permission denied: ./gradlew` (macOS/Linux) | `chmod +x gradlew` |
| Lila-schwarze Kacheln statt Texturen | Mit dem Gradle-Task `runClient` starten, nicht mit einer eigenen Startkonfiguration. |
| `Unbekanntes Item: …` | Tippfehler in einem Rezept oder bei `give`. Der Name muss wie bei `/give` sein, z. B. `"oak_planks"`. |
| `Die Mod-ID "…" in EasyMod("…") passt nicht …` | `mod_id` in `gradle.properties` und die ID in `EasyMod("…")` gleich schreiben. |
| `Could not find or load main class` / Mod wird nicht geladen | `mod_main` in `gradle.properties` muss Paket + Objektname deiner Mod-Datei sein. |
| Kotlin-Fehler `Unresolved reference` | Meist ein Tippfehler. Achte auf Groß-/Kleinschreibung (`Sound.METAL`, nicht `sound.metal`). |
| Der erste Start dauert ewig | Normal: Minecraft wird heruntergeladen. Ab dem zweiten Mal geht es schnell. |
| Fehler `401` / „Realms“ im Log | Harmlos: Beim Testen bist du nicht mit einem Minecraft-Konto angemeldet. |

## 12. Wie EasyMod funktioniert

Das musst du nicht wissen, falls es dich interessiert:

- `easymod/main` enthält die Bibliothek (Items, Blöcke, Rezepte, Ereignisse), `easymod/client` die Datengenerierung.
- Vor `runClient`, `runServer` und `build` läuft automatisch der Gradle-Task `runDatagen`. Er startet Minecraft kurz unsichtbar und erzeugt aus deinem Code alle JSON-Dateien und Platzhalter-Texturen in `src/main/generated`. Dieser Ordner wird nicht eingecheckt (`.gitignore`), weil er immer neu entsteht.
- Alles ist ganz normales Fabric: Du kannst jederzeit eigene Fabric- oder Minecraft-Klassen benutzen, wenn dir EasyMod nicht reicht. Der Spieler steht in jedem Ereignis als `player` zur Verfügung.
- Getestete Versionen stehen unten in `gradle.properties`. Ändere sie nur gemeinsam.
