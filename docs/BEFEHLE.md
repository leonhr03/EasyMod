# EasyMod – alle Befehle

Alles, was EasyMod kann, auf einer Seite. Die gleichen Erklärungen zeigt dir auch dein Editor beim Tippen an.

- [Grundgerüst](#grundgerüst)
- Items: [item](#item) · [food](#food) · [Werkzeuge und Schwerter](#werkzeuge-und-schwerter)
- [block](#block)
- Rezepte: [shaped](#shaped) · [shapeless](#shapeless) · [smelting](#smelting)
- Ereignisse: [onPlayerJoin](#onplayerjoin) · [onRightClick](#onrightclick) · [onBlockBreak](#onblockbreak) · [command](#command) · [everySecond](#everysecond)
- [Was du mit dem Spieler machen kannst](#was-du-mit-dem-spieler-machen-kannst)
- Auswahllisten: [Tab](#tab) · [ItemRarity](#itemrarity) · [Material](#material) · [Tool](#tool) · [Sound](#sound) · [Effect](#effect)

---

## Grundgerüst

```kotlin
package com.example.meinemod

import easymod.*

object MeineMod : EasyMod("meinemod") {
    // Items und Blöcke: val NAME = item(...) { ... }

    init {
        // Rezepte und Ereignisse
    }
}
```

| Einstellung im Mod-Objekt | Bedeutung |
| --- | --- |
| `tabTitle = "My Stuff"` | Titel des eigenen Kreativ-Tabs (Standard: Name der Mod) |
| `tabTitleGerman = "Meine Sachen"` | deutscher Titel des Kreativ-Tabs |
| `log.info("Text")` | schreibt in die Konsole/das Log |
| `override fun start() { … }` | eigener Code beim Laden der Mod |

---

## item

```kotlin
val RUBY = item("ruby") {
    name = "Ruby"
    german = "Rubin"
}
```

| Einstellung | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `name` | Text | aus der ID | Name im Spiel (Englisch) |
| `german` | Text | = `name` | Name im Spiel (Deutsch) |
| `stackSize` | Zahl | `64` | wie viele in einen Stapel passen (1–99) |
| `tab` | [Tab](#tab) | – | zusätzlich in diesem Kreativ-Tab anzeigen |
| `rarity` | [ItemRarity](#itemrarity) | `COMMON` | Seltenheit, färbt den Namen |
| `fireproof` | `true`/`false` | `false` | verbrennt nicht in Lava |
| `color` | `0xRRGGBB` | automatisch | Farbe der Platzhalter-Textur |

## food

Alles von [item](#item), dazu:

```kotlin
val RUBY_APPLE = food("ruby_apple") {
    name = "Ruby Apple"
    hunger = 6
    saturation = 1.2f
}
```

| Einstellung | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `hunger` | Zahl | `4` | Hunger-Punkte (2 = ein ganzer Schenkel) |
| `saturation` | Kommazahl (`f`) | `0.6f` | wie lange man satt bleibt (0.3 wenig, 1.2 sehr viel) |
| `alwaysEdible` | `true`/`false` | `false` | auch ohne Hunger essbar |

## Werkzeuge und Schwerter

`sword`, `pickaxe`, `axe`, `shovel`, `hoe`: alles von [item](#item) (Stapelgröße ist automatisch 1), dazu:

```kotlin
val RUBY_SWORD = sword("ruby_sword") {
    name = "Ruby Sword"
    material = Material.DIAMOND
    damage = 4f
}
```

| Einstellung | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `material` | [Material](#material) | `IRON` | Haltbarkeit, Abbaustärke, Verzauberbarkeit |
| `damage` | Kommazahl | Schwert `3f`, Spitzhacke `1f`, Axt `6f`, Schaufel `1.5f`, Hacke `0f` | zusätzlicher Schaden |
| `speed` | Kommazahl | Schwert `-2.4f`, Spitzhacke `-2.8f`, Axt `-3.1f`, Schaufel/Hacke `-3f` | Angriffstempo (negativer = langsamer) |

---

## block

Erstellt einen Block und das passende Item zum Platzieren.

```kotlin
val RUBY_BLOCK = block("ruby_block") {
    name = "Block of Ruby"
    hardness = 5f
    sound = Sound.METAL
    needsPickaxe = true
}
```

| Einstellung | Typ | Standard | Bedeutung |
| --- | --- | --- | --- |
| `name` | Text | aus der ID | Name (Englisch) |
| `german` | Text | = `name` | Name (Deutsch) |
| `hardness` | Kommazahl | `1.5f` | Abbaudauer: Erde 0.5 · Stein 1.5 · Eisenblock 5 · Obsidian 50 |
| `resistance` | Kommazahl | = `hardness` | Widerstand gegen Explosionen |
| `sound` | [Sound](#sound) | `STONE` | Geräusch beim Laufen/Abbauen |
| `light` | 0–15 | `0` | Leuchtkraft (15 = Glowstone) |
| `needsPickaxe` | `true`/`false` | `false` | ohne Spitzhacke fällt nichts heraus |
| `tool` | [Tool](#tool) | – | mit diesem Werkzeug schneller abbaubar |
| `minMaterial` | [Material](#material) | – | mindestens nötiges Werkzeug-Material |
| `drops` | Item | der Block selbst | was beim Abbauen herausfällt, z. B. `drops = RUBY` |
| `tab` | [Tab](#tab) | – | zusätzlich in diesem Kreativ-Tab |
| `color` | `0xRRGGBB` | automatisch | Farbe der Platzhalter-Textur |
| `slipperiness` | Kommazahl | `0.6f` | rutschig (Eis = 0.98) |
| `jumpFactor` | Kommazahl | `1f` | Sprunghöhe (Honig = 0.5) |
| `speedFactor` | Kommazahl | `1f` | Laufgeschwindigkeit (Seelensand = 0.4) |

---

## Rezepte

Rezepte stehen im `init { … }`-Block. **Zutaten und Ergebnisse** können sein: deine Items/Blöcke (`RUBY`), Minecraft-Namen als Text (`"diamond"`, `"oak_planks"`), Namen anderer Mods (`"mod:item"`) oder `Items.DIAMOND` / `Blocks.STONE`.

### shaped

Werkbank-Rezept mit Muster. Zeilen mit `/` trennen, Leerzeichen = leeres Feld.

```kotlin
shaped(RUBY_BLOCK, "###/###/###", '#' to RUBY)
shaped(RUBY_SWORD, " R / R / S ", 'R' to RUBY, 'S' to "stick")
shaped(RUBY, "D", 'D' to "diamond", count = 4)
```

`shaped(ergebnis, muster, 'zeichen' to zutat, …, count = 1)`

### shapeless

Werkbank-Rezept ohne Muster.

```kotlin
shapeless(RUBY, RUBY_BLOCK, count = 9)
shapeless(RUBY_APPLE, RUBY, "apple")
```

`shapeless(ergebnis, zutat1, zutat2, …, count = 1)`

### smelting

Ofen-Rezept.

```kotlin
smelting(RUBY_ORE, RUBY)
smelting("raw_gold", RUBY, xp = 1f, seconds = 5)
```

`smelting(zutat, ergebnis, xp = 0.7f, seconds = 10)`

---

## Ereignisse

Ereignisse stehen im `init { … }`-Block. In den geschweiften Klammern kannst du alle [Spieler-Befehle](#was-du-mit-dem-spieler-machen-kannst) benutzen.

### onPlayerJoin

Wenn ein Spieler die Welt betritt.

```kotlin
onPlayerJoin { say("Willkommen, $name!") }
```

### onRightClick

Wenn ein Spieler mit diesem Item rechtsklickt.

```kotlin
onRightClick(MAGIC_WAND) { lightning() }
```

### onBlockBreak

Wenn ein Spieler einen Block abbaut. Zusätzlich gibt es hier:

| Befehl | Bedeutung |
| --- | --- |
| `isBlock("diamond_ore")` / `isBlock(RUBY_BLOCK)` | ist es dieser Block? |
| `blockId` | ID des Blocks, z. B. `"minecraft:stone"` |
| `cancel()` | Abbauen verhindern |
| `dropItem(RUBY, 2)` | zusätzlich Items fallen lassen |
| `pos` | Position des Blocks |

```kotlin
onBlockBreak {
    if (isBlock("diamond_ore")) dropItem(RUBY)
}
```

### command

Eigener Chat-Befehl.

```kotlin
command("heilen") { heal(); say("Geheilt!") }    // im Spiel: /heilen
```

### everySecond

Läuft jede Sekunde für jeden Spieler.

```kotlin
everySecond { if (y < 0) effect(Effect.NIGHT_VISION, seconds = 15) }
```

---

## Was du mit dem Spieler machen kannst

In jedem Ereignis-Block verfügbar:

| Befehl / Wert | Bedeutung |
| --- | --- |
| `name` | Name des Spielers |
| `x`, `y`, `z` | Position |
| `health` | Leben (0–20) |
| `isCreative` | im Kreativmodus? |
| `level` | die Welt (für Fortgeschrittene) |
| `player` | der Minecraft-Spieler selbst (für Fortgeschrittene) |
| `say("Text")` | Nachricht an den Spieler |
| `broadcast("Text")` | Nachricht an alle |
| `give(RUBY, 5)` / `give("diamond")` | Items geben |
| `isHolding(RUBY)` | hält er dieses Item in der Hand? |
| `heal()` / `heal(4f)` | heilen (Standard: komplett) |
| `feed()` | satt machen |
| `teleport(x, y, z)` | teleportieren |
| `setOnFire(5)` | für 5 Sekunden anzünden |
| `effect(Effect.SPEED, seconds = 10, level = 1)` | Trank-Effekt geben |
| `lightning()` | Blitz einschlagen lassen |
| `explode(2f)` | Explosion (zerstört keine Blöcke) |

---

## Auswahllisten

### Tab

Kreativ-Tabs von Minecraft (für `tab = Tab.…`). Im Tab deiner Mod ist jedes Item ohnehin.

`BUILDING_BLOCKS` · `COLORED_BLOCKS` · `NATURAL` · `FUNCTIONAL` · `REDSTONE` · `TOOLS` · `COMBAT` · `FOOD` · `INGREDIENTS`

### ItemRarity

`COMMON` (weiß) · `UNCOMMON` (gelb) · `RARE` (hellblau) · `EPIC` (lila)

### Material

Werkzeug-Materialien: `WOOD` · `STONE` · `COPPER` · `IRON` · `GOLD` · `DIAMOND` · `NETHERITE`

### Tool

`PICKAXE` · `AXE` · `SHOVEL` · `HOE`

### Sound

`STONE` · `WOOD` · `METAL` · `GLASS` · `GRASS` · `GRAVEL` · `SAND` · `WOOL` · `SNOW` · `ANVIL` · `SLIME` · `HONEY` · `LANTERN` · `NETHERRACK`

### Effect

`SPEED` · `SLOWNESS` · `HASTE` · `STRENGTH` · `JUMP_BOOST` · `REGENERATION` · `RESISTANCE` · `FIRE_RESISTANCE` · `WATER_BREATHING` · `INVISIBILITY` · `NIGHT_VISION` · `GLOWING` · `LEVITATION` · `SLOW_FALLING` · `ABSORPTION` · `SATURATION` · `LUCK` · `POISON` · `WITHER` · `BLINDNESS` · `NAUSEA` · `HUNGER` · `WEAKNESS` · `DARKNESS`
