package easymod

import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.event.player.ItemEvents
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.commands.Commands
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.ItemStack
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * Grundlage jeder Easy-Mod. Schreib `object MeineMod : EasyMod("meinemod") { ... }`
 * und lege darin Items, Blöcke, Rezepte und Ereignisse an.
 * JSON-Dateien (Modelle, Übersetzungen, Rezepte, Loot) erzeugt EasyMod automatisch.
 */
abstract class EasyMod(
    /** Die ID deiner Mod, z. B. "meinemod" – nur Kleinbuchstaben, Zahlen und _ */
    val modId: String,
) : ModInitializer {

    /** Logger: `log.info("Text")` schreibt in die Konsole */
    val log: Logger = LoggerFactory.getLogger(modId)

    /** @suppress */ val items = mutableListOf<EasyItem>()
    /** @suppress */ val blocks = mutableListOf<EasyBlock>()
    /** @suppress */ val recipes = mutableListOf<RecipeSpec>()

    /** Titel des eigenen Kreativ-Tabs (Standard: Name der Mod) */
    var tabTitle: String? = null

    /** Deutscher Titel des eigenen Kreativ-Tabs */
    var tabTitleGerman: String? = null

    init { ALL += this }

    /** @suppress */ fun id(path: String): Identifier = Identifier.fromNamespaceAndPath(modId, path)

    // ------------------------------------------------------------------ Items

    /**
     * Ein einfaches Item, z. B. ein Edelstein.
     * ```
     * val RUBY = item("ruby") { name = "Ruby"; german = "Rubin" }
     * ```
     */
    fun item(id: String, setup: ItemSettings.() -> Unit = {}): EasyItem {
        val s = ItemSettings().apply(setup)
        return EasyItem.create(this, id, s, ItemKind.PLAIN)
    }

    /**
     * Etwas zum Essen.
     * ```
     * val RUBY_APPLE = food("ruby_apple") { name = "Ruby Apple"; hunger = 6 }
     * ```
     */
    fun food(id: String, setup: FoodSettings.() -> Unit = {}): EasyItem {
        val s = FoodSettings().apply(setup)
        return EasyItem.create(this, id, s, ItemKind.FOOD)
    }

    /** Ein Schwert. `sword("ruby_sword") { name = "Ruby Sword"; material = Material.DIAMOND }` */
    fun sword(id: String, setup: ToolSettings.() -> Unit = {}): EasyItem =
        EasyItem.create(this, id, ToolSettings(damage = 3f, speed = -2.4f).apply(setup), ItemKind.SWORD)

    /** Eine Spitzhacke. `pickaxe("ruby_pickaxe") { name = "Ruby Pickaxe" }` */
    fun pickaxe(id: String, setup: ToolSettings.() -> Unit = {}): EasyItem =
        EasyItem.create(this, id, ToolSettings(damage = 1f, speed = -2.8f).apply(setup), ItemKind.PICKAXE)

    /** Eine Axt. `axe("ruby_axe") { name = "Ruby Axe" }` */
    fun axe(id: String, setup: ToolSettings.() -> Unit = {}): EasyItem =
        EasyItem.create(this, id, ToolSettings(damage = 6f, speed = -3.1f).apply(setup), ItemKind.AXE)

    /** Eine Schaufel. `shovel("ruby_shovel") { name = "Ruby Shovel" }` */
    fun shovel(id: String, setup: ToolSettings.() -> Unit = {}): EasyItem =
        EasyItem.create(this, id, ToolSettings(damage = 1.5f, speed = -3f).apply(setup), ItemKind.SHOVEL)

    /** Eine Hacke. `hoe("ruby_hoe") { name = "Ruby Hoe" }` */
    fun hoe(id: String, setup: ToolSettings.() -> Unit = {}): EasyItem =
        EasyItem.create(this, id, ToolSettings(damage = 0f, speed = -3f).apply(setup), ItemKind.HOE)

    // ------------------------------------------------------------------ Blöcke

    /**
     * Ein Block (mit passendem Item zum Platzieren).
     * ```
     * val RUBY_BLOCK = block("ruby_block") { name = "Block of Ruby"; hardness = 5f; sound = Sound.METAL }
     * ```
     */
    fun block(id: String, setup: BlockSettings.() -> Unit = {}): EasyBlock {
        val s = BlockSettings().apply(setup)
        return EasyBlock.create(this, id, s)
    }

    // ------------------------------------------------------------------ Rezepte

    /**
     * Rezept mit festem Muster in der Werkbank. Zeilen werden mit `/` getrennt.
     * ```
     * shaped(RUBY_BLOCK, "###/###/###", '#' to RUBY)
     * shaped(RUBY_SWORD, " R / R / S ", 'R' to RUBY, 'S' to "stick")
     * ```
     * Zutaten: deine Items/Blöcke, Minecraft-Items wie `Items.DIAMOND` oder einfach `"diamond"`.
     */
    fun shaped(result: Any, pattern: String, vararg keys: Pair<Char, Any>, count: Int = 1) {
        recipes += RecipeSpec.Shaped(result, pattern.split("/"), keys.toList(), count)
    }

    /**
     * Rezept ohne Muster – die Zutaten dürfen beliebig liegen.
     * ```
     * shapeless(RUBY, RUBY_BLOCK, count = 9)
     * ```
     */
    fun shapeless(result: Any, vararg ingredients: Any, count: Int = 1) {
        recipes += RecipeSpec.Shapeless(result, ingredients.toList(), count)
    }

    /**
     * Ofen-Rezept. `smelting(RAW_RUBY, RUBY)` – dauert standardmäßig 10 Sekunden.
     */
    fun smelting(input: Any, result: Any, xp: Float = 0.7f, seconds: Int = 10) {
        recipes += RecipeSpec.Smelting(input, result, xp, seconds)
    }

    // ------------------------------------------------------------------ Ereignisse

    /** Wenn ein Spieler die Welt betritt. `onPlayerJoin { say("Willkommen, $name!") }` */
    fun onPlayerJoin(action: PlayerContext.() -> Unit) {
        ServerPlayConnectionEvents.JOIN.register { handler, _, _ -> PlayerContext(handler.player).action() }
    }

    /**
     * Wenn ein Spieler einen Block abbaut. Mit `cancel()` verhinderst du es.
     * ```
     * onBlockBreak { if (isBlock("diamond_ore")) say("Glückwunsch!") }
     * ```
     */
    fun onBlockBreak(action: BlockBreakContext.() -> Unit) {
        PlayerBlockBreakEvents.BEFORE.register { level, player, pos, state, _ ->
            if (level.isClientSide) true else {
                val ctx = BlockBreakContext(player, pos, state)
                ctx.action()
                !ctx.cancelled
            }
        }
    }

    /**
     * Wenn ein Spieler mit diesem Item in der Hand rechtsklickt.
     * ```
     * onRightClick(MAGIC_WAND) { lightning() }
     * ```
     */
    fun onRightClick(item: Any, action: PlayerContext.() -> Unit) {
        ItemEvents.USE.register { level, player, hand ->
            val stack = player.getItemInHand(hand)
            if (!level.isClientSide && stack.`is`(Resolve.item(item))) {
                PlayerContext(player).action()
                InteractionResult.SUCCESS
            } else InteractionResult.PASS
        }
    }

    /**
     * Ein eigener Chat-Befehl, z. B. `/heal`.
     * ```
     * command("heal") { heal(); say("Du bist wieder gesund!") }
     * ```
     */
    fun command(name: String, action: PlayerContext.() -> Unit) {
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            dispatcher.register(Commands.literal(name).executes { c ->
                val player = c.source.player
                if (player != null) PlayerContext(player).action()
                1
            })
        }
    }

    /** Läuft für jeden Spieler einmal pro Sekunde. `everySecond { if (y < 0) effect(Effect.NIGHT_VISION, 2) }` */
    fun everySecond(action: PlayerContext.() -> Unit) {
        var ticks = 0
        ServerTickEvents.END_SERVER_TICK.register { server ->
            if (++ticks % 20 == 0) for (p in server.playerList.players) PlayerContext(p).action()
        }
    }

    // ------------------------------------------------------------------ Start

    /** Wird beim Start aufgerufen – überschreibe `start()`, wenn du beim Laden etwas tun willst. */
    open fun start() {}

    final override fun onInitialize() {
        check(FabricLoader.getInstance().isModLoaded(modId)) {
            "Die Mod-ID \"$modId\" in EasyMod(\"$modId\") passt nicht zu mod_id in gradle.properties / fabric.mod.json. Bitte an beiden Stellen gleich schreiben."
        }
        val first = items.firstOrNull()?.item ?: blocks.firstOrNull()?.item
        if (first != null) {
            val key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("tab"))
            val tab = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.$modId.tab"))
                .icon { ItemStack(first) }
                .displayItems { _, out ->
                    for (i in items) out.accept(i.item)
                    for (b in blocks) out.accept(b.item)
                }
                .build()
            Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, key, tab)
        }
        for (i in items) i.settings.tab?.let { t -> CreativeModeTabEvents.modifyOutputEvent(t.key).register { it.accept(i.item) } }
        for (b in blocks) b.settings.tab?.let { t -> CreativeModeTabEvents.modifyOutputEvent(t.key).register { it.accept(b.item) } }
        start()
        log.info("$modId geladen: ${items.size} Items, ${blocks.size} Blöcke, ${recipes.size} Rezepte")
    }

    /** @suppress */ fun tabKey(): ResourceKey<CreativeModeTab> = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("tab"))

    companion object {
        /** @suppress */ val ALL = mutableListOf<EasyMod>()
    }
}
