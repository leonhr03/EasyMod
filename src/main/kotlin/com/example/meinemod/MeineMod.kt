package com.example.meinemod

import easymod.*

/**
 * Deine Mod. Alles passiert hier – keine JSON-Dateien nötig.
 * Tipp: Tippe einfach los, dein Editor schlägt dir alles vor (z. B. "item", "block", "shaped").
 * Starten: ./gradlew runClient  (oder in IntelliJ: Gradle → Tasks → fabric → runClient)
 * Alle Befehle: docs/BEFEHLE.md
 */
object MeineMod : EasyMod("meinemod") {

    // ---------- Items ----------
    val RUBY = item("ruby") {
        name = "Ruby"
        german = "Rubin"
        color = 0xE0115F          // Farbe der Platzhalter-Textur – oder leg textures/ruby.png an
    }

    val RUBY_APPLE = food("ruby_apple") {
        name = "Ruby Apple"
        german = "Rubinapfel"
        hunger = 6
        saturation = 1.2f
        alwaysEdible = true
        rarity = ItemRarity.RARE
    }

    val RUBY_SWORD = sword("ruby_sword") {
        name = "Ruby Sword"
        german = "Rubinschwert"
        material = Material.DIAMOND
        damage = 4f
    }

    // ---------- Blöcke ----------
    val RUBY_BLOCK = block("ruby_block") {
        name = "Block of Ruby"
        german = "Rubinblock"
        hardness = 5f
        sound = Sound.METAL
        needsPickaxe = true
        color = 0xE0115F
    }

    // ---------- Rezepte & Ereignisse ----------
    init {
        shaped(RUBY_BLOCK, "###/###/###", '#' to RUBY)
        shapeless(RUBY, RUBY_BLOCK, count = 9)
        shaped(RUBY_SWORD, " R / R / S ", 'R' to RUBY, 'S' to "stick")
        shapeless(RUBY_APPLE, RUBY, "apple")

        onPlayerJoin {
            say("Willkommen, $name! Viel Spaß mit Meine Mod 💎")
        }

        command("ruby") {
            give(RUBY, 5)
            say("Hier sind 5 Rubine!")
        }

        onRightClick(RUBY_APPLE) {
            effect(Effect.SPEED, seconds = 20, level = 2)
        }
    }
}
