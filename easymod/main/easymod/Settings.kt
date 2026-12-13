package easymod

import net.minecraft.core.Holder
import net.minecraft.resources.ResourceKey
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.ToolMaterial
import net.minecraft.world.level.block.sounds.BlockSoundSet
import net.minecraft.world.level.block.sounds.BlockSoundSets

/** Einstellungen für ein Item */
open class ItemSettings {
    /** Name im Spiel (Englisch), z. B. "Ruby". Ohne Angabe wird er aus der ID gebildet. */
    var name: String? = null

    /** Name im Spiel auf Deutsch, z. B. "Rubin" */
    var german: String? = null

    /** Wie viele in einen Stapel passen (1–99). Standard: 64 */
    var stackSize: Int = 64

    /** Zusätzlich in diesem Kreativ-Tab anzeigen, z. B. `Tab.INGREDIENTS`. Im Tab deiner Mod ist es immer. */
    var tab: Tab? = null

    /** Seltenheit – färbt den Namen, z. B. `ItemRarity.EPIC` */
    var rarity: ItemRarity = ItemRarity.COMMON

    /** Brennt nicht in Lava (wie Netherit) */
    var fireproof: Boolean = false

    /** Farbe der Platzhalter-Textur, solange du keine eigene hast (z. B. `0xE0115F`) */
    var color: Int? = null
}

/** Einstellungen für Essen */
class FoodSettings : ItemSettings() {
    /** Wie viele Hunger-Punkte es füllt (2 = ein ganzer Schenkel). Standard: 4 */
    var hunger: Int = 4

    /** Wie lange man satt bleibt. 0.3 = wenig, 0.6 = normal, 1.2 = sehr viel */
    var saturation: Float = 0.6f

    /** Kann auch gegessen werden, wenn man nicht hungrig ist */
    var alwaysEdible: Boolean = false
}

/** Einstellungen für Werkzeuge und Schwerter */
class ToolSettings(
    /** Zusätzlicher Schaden */
    var damage: Float,
    /** Angriffsgeschwindigkeit (negativ = langsamer) */
    var speed: Float,
) : ItemSettings() {
    /** Material bestimmt Haltbarkeit, Abbaustärke und Verzauberbarkeit */
    var material: Material = Material.IRON

    init { stackSize = 1 }
}

/** Einstellungen für einen Block */
class BlockSettings {
    /** Name im Spiel (Englisch). Ohne Angabe wird er aus der ID gebildet. */
    var name: String? = null

    /** Name im Spiel auf Deutsch */
    var german: String? = null

    /** Wie lange das Abbauen dauert. Erde = 0.5, Stein = 1.5, Eisenblock = 5, Obsidian = 50 */
    var hardness: Float = 1.5f

    /** Widerstand gegen Explosionen. Ohne Angabe gleich `hardness` */
    var resistance: Float? = null

    /** Geräusch beim Laufen und Abbauen, z. B. `Sound.METAL` */
    var sound: Sound = Sound.STONE

    /** Leuchtkraft 0–15 (15 = wie Glowstone) */
    var light: Int = 0

    /** Braucht eine Spitzhacke, sonst gibt es nichts */
    var needsPickaxe: Boolean = false

    /** Mit welchem Werkzeug er schneller abgebaut wird */
    var tool: Tool? = null

    /** Welches Werkzeug-Material mindestens nötig ist, z. B. `Material.IRON` */
    var minMaterial: Material? = null

    /** Was beim Abbauen herausfällt. Standard: der Block selbst. Z. B. `drops = RUBY` */
    var drops: Any? = null

    /** Zusätzlich in diesem Kreativ-Tab anzeigen */
    var tab: Tab? = null

    /** Farbe der Platzhalter-Textur, solange du keine eigene hast */
    var color: Int? = null

    /** Wie rutschig (Eis = 0.98, normal = 0.6) */
    var slipperiness: Float = 0.6f

    /** Sprunghöhe-Faktor (Honig = 0.5) */
    var jumpFactor: Float = 1f

    /** Laufgeschwindigkeit-Faktor (Seelensand = 0.4) */
    var speedFactor: Float = 1f
}

/** Kreativ-Tabs von Minecraft */
enum class Tab(internal val key: ResourceKey<CreativeModeTab>) {
    BUILDING_BLOCKS(CreativeModeTabs.BUILDING_BLOCKS),
    COLORED_BLOCKS(CreativeModeTabs.COLORED_BLOCKS),
    NATURAL(CreativeModeTabs.NATURAL_BLOCKS),
    FUNCTIONAL(CreativeModeTabs.FUNCTIONAL_BLOCKS),
    REDSTONE(CreativeModeTabs.REDSTONE_BLOCKS),
    TOOLS(CreativeModeTabs.TOOLS_AND_UTILITIES),
    COMBAT(CreativeModeTabs.COMBAT),
    FOOD(CreativeModeTabs.FOOD_AND_DRINKS),
    INGREDIENTS(CreativeModeTabs.INGREDIENTS),
}

/** Seltenheit eines Items (Farbe des Namens) */
enum class ItemRarity(internal val vanilla: Rarity) {
    /** weiß */
    COMMON(Rarity.COMMON),
    /** gelb */
    UNCOMMON(Rarity.UNCOMMON),
    /** hellblau */
    RARE(Rarity.RARE),
    /** lila */
    EPIC(Rarity.EPIC),
}

/** Werkzeug-Materialien */
enum class Material(internal val vanilla: ToolMaterial) {
    WOOD(ToolMaterial.WOOD),
    STONE(ToolMaterial.STONE),
    COPPER(ToolMaterial.COPPER),
    IRON(ToolMaterial.IRON),
    GOLD(ToolMaterial.GOLD),
    DIAMOND(ToolMaterial.DIAMOND),
    NETHERITE(ToolMaterial.NETHERITE),
}

/** Werkzeugart, mit der ein Block schneller abgebaut wird */
enum class Tool { PICKAXE, AXE, SHOVEL, HOE }

/** Block-Geräusche */
enum class Sound(internal val key: ResourceKey<BlockSoundSet>) {
    STONE(BlockSoundSets.STONE),
    WOOD(BlockSoundSets.WOOD),
    METAL(BlockSoundSets.METAL),
    GLASS(BlockSoundSets.GLASS),
    GRASS(BlockSoundSets.GRASS),
    GRAVEL(BlockSoundSets.GRAVEL),
    SAND(BlockSoundSets.SAND),
    WOOL(BlockSoundSets.WOOL),
    SNOW(BlockSoundSets.SNOW),
    ANVIL(BlockSoundSets.ANVIL),
    SLIME(BlockSoundSets.SLIME_BLOCK),
    HONEY(BlockSoundSets.HONEY_BLOCK),
    LANTERN(BlockSoundSets.LANTERN),
    NETHERRACK(BlockSoundSets.NETHERRACK),
}

/** Trank-Effekte für `effect(...)` */
enum class Effect(internal val holder: Holder<MobEffect>) {
    SPEED(MobEffects.SPEED),
    SLOWNESS(MobEffects.SLOWNESS),
    HASTE(MobEffects.HASTE),
    STRENGTH(MobEffects.STRENGTH),
    JUMP_BOOST(MobEffects.JUMP_BOOST),
    REGENERATION(MobEffects.REGENERATION),
    RESISTANCE(MobEffects.RESISTANCE),
    FIRE_RESISTANCE(MobEffects.FIRE_RESISTANCE),
    WATER_BREATHING(MobEffects.WATER_BREATHING),
    INVISIBILITY(MobEffects.INVISIBILITY),
    NIGHT_VISION(MobEffects.NIGHT_VISION),
    GLOWING(MobEffects.GLOWING),
    LEVITATION(MobEffects.LEVITATION),
    SLOW_FALLING(MobEffects.SLOW_FALLING),
    ABSORPTION(MobEffects.ABSORPTION),
    SATURATION(MobEffects.SATURATION),
    LUCK(MobEffects.LUCK),
    POISON(MobEffects.POISON),
    WITHER(MobEffects.WITHER),
    BLINDNESS(MobEffects.BLINDNESS),
    NAUSEA(MobEffects.NAUSEA),
    HUNGER(MobEffects.HUNGER),
    WEAKNESS(MobEffects.WEAKNESS),
    DARKNESS(MobEffects.DARKNESS),
}
