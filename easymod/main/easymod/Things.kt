package easymod

import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.food.FoodProperties
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockBehaviour

/** @suppress */ enum class ItemKind { PLAIN, FOOD, SWORD, PICKAXE, AXE, SHOVEL, HOE }

/** Ein Item deiner Mod. Kann überall benutzt werden, wo ein Item erwartet wird (Rezepte, `give`, …). */
class EasyItem internal constructor(
    /** Die ID, z. B. "ruby" */
    val id: String,
    /** Das Minecraft-Item dahinter */
    val item: Item,
    /** @suppress */ val settings: ItemSettings,
    /** @suppress */ val kind: ItemKind,
    /** @suppress */ val mod: EasyMod,
) : ItemLike {
    override fun asItem(): Item = item

    /** @suppress */ companion object {
        fun create(mod: EasyMod, id: String, s: ItemSettings, kind: ItemKind): EasyItem {
            val key = ResourceKey.create(Registries.ITEM, mod.id(id))
            var props = Item.Properties().setId(key).stacksTo(s.stackSize.coerceIn(1, 99)).rarity(s.rarity.vanilla)
            if (s.fireproof) props = props.fireResistant()
            if (s is FoodSettings) {
                var food = FoodProperties.Builder().nutrition(s.hunger).saturationModifier(s.saturation)
                if (s.alwaysEdible) food = food.alwaysEdible()
                props = props.food(food.build())
            }
            if (s is ToolSettings) {
                val m = s.material.vanilla
                props = when (kind) {
                    ItemKind.SWORD -> props.sword(m, s.damage, s.speed)
                    ItemKind.PICKAXE -> props.pickaxe(m, s.damage, s.speed)
                    ItemKind.AXE -> props.axe(m, s.damage, s.speed)
                    ItemKind.SHOVEL -> props.shovel(m, s.damage, s.speed)
                    ItemKind.HOE -> props.hoe(m, s.damage, s.speed)
                    else -> props
                }
            }
            val item = Registry.register(BuiltInRegistries.ITEM, key, Item(props))
            return EasyItem(id, item, s, kind, mod).also { mod.items += it }
        }
    }
}

/** Ein Block deiner Mod (inklusive Item zum Platzieren). */
class EasyBlock internal constructor(
    /** Die ID, z. B. "ruby_block" */
    val id: String,
    /** Der Minecraft-Block dahinter */
    val block: Block,
    /** Das Item zum Platzieren */
    val item: Item,
    /** @suppress */ val settings: BlockSettings,
    /** @suppress */ val mod: EasyMod,
) : ItemLike {
    override fun asItem(): Item = item

    /** @suppress */ companion object {
        fun create(mod: EasyMod, id: String, s: BlockSettings): EasyBlock {
            val blockKey = ResourceKey.create(Registries.BLOCK, mod.id(id))
            var props = BlockBehaviour.Properties.of().setId(blockKey)
                .strength(s.hardness, s.resistance ?: s.hardness)
                .sound(s.sound.key)
                .friction(s.slipperiness).jumpFactor(s.jumpFactor).speedFactor(s.speedFactor)
            val light = s.light.coerceIn(0, 15)
            if (light > 0) props = props.lightLevel { light }
            if (s.needsPickaxe || s.minMaterial != null) props = props.requiresCorrectToolForDrops()
            val block = Registry.register(BuiltInRegistries.BLOCK, blockKey, Block(props))
            val itemKey = ResourceKey.create(Registries.ITEM, mod.id(id))
            val item = Registry.register(BuiltInRegistries.ITEM, itemKey, BlockItem(block, Item.Properties().setId(itemKey).useBlockDescriptionPrefix()))
            return EasyBlock(id, block, item, s, mod).also { mod.blocks += it }
        }
    }
}

/** Wandelt alles, was wie ein Item aussieht, in ein Minecraft-Item um. */
/** @suppress */ object Resolve {
    fun item(x: Any): Item = when (x) {
        is EasyItem -> x.item
        is EasyBlock -> x.item
        is Item -> x
        is Block -> x.asItem()
        is ItemLike -> x.asItem()
        is String -> {
            val id = if (':' in x) Identifier.parse(x) else Identifier.withDefaultNamespace(x)
            BuiltInRegistries.ITEM.getOptional(id).orElseThrow { IllegalArgumentException("Unbekanntes Item: \"$x\"") }
        }
        else -> throw IllegalArgumentException("Kein Item: $x (erlaubt: deine Items/Blöcke, Items.XYZ oder \"name\")")
    }

    fun block(x: Any): Block? = when (x) {
        is EasyBlock -> x.block
        is Block -> x
        is BlockItem -> x.block
        is String -> {
            val id = if (':' in x) Identifier.parse(x) else Identifier.withDefaultNamespace(x)
            BuiltInRegistries.BLOCK.getOptional(id).orElse(null)
        }
        else -> null
    }
}

/** @suppress */ sealed class RecipeSpec {
    data class Shaped(val result: Any, val rows: List<String>, val keys: List<Pair<Char, Any>>, val count: Int) : RecipeSpec()
    data class Shapeless(val result: Any, val ingredients: List<Any>, val count: Int) : RecipeSpec()
    data class Smelting(val input: Any, val result: Any, val xp: Float, val seconds: Int) : RecipeSpec()
}
