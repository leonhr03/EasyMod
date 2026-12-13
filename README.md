# EasyMod 💎

**Minecraft-Mods so einfach wie möglich – ohne eine einzige JSON-Datei.**

EasyMod ist eine kleine Kotlin-Bibliothek für [Fabric](https://fabricmc.net). Du beschreibst Items, Blöcke, Rezepte und Ereignisse in ein paar Zeilen. Modelle, Übersetzungen (Englisch + Deutsch), Rezepte, Loot-Tabellen, Tags und sogar Platzhalter-Texturen werden automatisch erzeugt.

```kotlin
object MeineMod : EasyMod("meinemod") {

    val RUBY = item("ruby") {
        name = "Ruby"
        german = "Rubin"
        rarity = ItemRarity.RARE
    }

    val RUBY_BLOCK = block("ruby_block") {
        name = "Block of Ruby"
        german = "Rubinblock"
        hardness = 5f
        sound = Sound.METAL
    }

    init {
        shaped(RUBY_BLOCK, "###/###/###", '#' to RUBY)
        shapeless(RUBY, RUBY_BLOCK, count = 9)

        onPlayerJoin { say("Willkommen, $name!") }
        command("ruby") { give(RUBY, 5) }
    }
}
```

Das ist die ganze Mod. `./gradlew runClient` startet Minecraft mit Rubin, Rubinblock, Rezepten und dem Befehl `/ruby`.

| | |
| --- | --- |
| Minecraft | **26.4** (Fabric) |
| Sprache | Kotlin |
| Java | 25 |
| Funktioniert in | IntelliJ IDEA, VS Code, [CodeX](https://github.com/leonhr03/codeEditorWebsite), Terminal |

## Schnellstart

1. **Java 25** installieren (z. B. [Temurin 25](https://adoptium.net/temurin/releases/?version=25)).
2. Dieses Projekt herunterladen: oben auf **Use this template** (eigenes Repository) oder **Code → Download ZIP**.
3. Im Projektordner starten:
   ```bash
   ./gradlew runClient        # macOS / Linux
   gradlew.bat runClient      # Windows
   ```
   Beim ersten Mal werden Minecraft und Fabric heruntergeladen. Das dauert ein paar Minuten.
4. Im Spiel: Kreativmodus → Tab **Meine Mod**. Oder im Chat `/ruby` eingeben.

👉 **Ausführliche Anleitung:** [docs/ANLEITUNG.md](docs/ANLEITUNG.md), mit Einrichtung für IntelliJ und VS Code, Umbenennen, eigenen Texturen und Hilfe bei Fehlern.
👉 **Alle Befehle:** [docs/BEFEHLE.md](docs/BEFEHLE.md)

## Was EasyMod kann

- **Items**: `item`, `food`, `sword`, `pickaxe`, `axe`, `shovel`, `hoe`
- **Blöcke**: `block`, mit Härte, Geräusch, Leuchten, Werkzeug, Drops, rutschig wie Eis …
- **Rezepte**: `shaped` (Werkbank mit Muster), `shapeless`, `smelting` (Ofen)
- **Ereignisse**: `onPlayerJoin`, `onRightClick`, `onBlockBreak`, `everySecond`, eigene Chat-Befehle mit `command`
- **Spieler-Aktionen**: `say`, `broadcast`, `give`, `heal`, `feed`, `teleport`, `effect`, `lightning`, `explode`, `setOnFire` …
- **Automatisch erzeugt**: Modelle, Blockstates, Übersetzungen (en_us + de_de), Rezepte, Loot-Tabellen, Werkzeug-Tags, eigener Kreativ-Tab und bunte Platzhalter-Texturen
- **Eigene Texturen**: einfach `textures/ruby.png` (16×16) in den Projektordner legen
- **Autovervollständigung mit Erklärung** in jedem Kotlin-Editor: alle Befehle sind auf Deutsch dokumentiert

## Projektaufbau

```
src/main/kotlin/…/MeineMod.kt   ← deine Mod (hier schreibst du)
textures/                      ← eigene Texturen (optional)
gradle.properties              ← Name, ID, Autor, Version
easymod/                       ← die EasyMod-Bibliothek (musst du nicht ändern)
docs/                          ← Anleitung und Befehlsliste
```

## Fertige Mod weitergeben

```bash
./gradlew build
```

Die fertige Datei liegt in `build/libs/meinemod-1.0.0.jar`. Sie kommt zusammen mit [Fabric API](https://modrinth.com/mod/fabric-api) und [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) in den `mods`-Ordner.

## Lizenz

[MIT](LICENSE): Du darfst EasyMod frei benutzen, ändern und weitergeben, auch in eigenen veröffentlichten Mods.
