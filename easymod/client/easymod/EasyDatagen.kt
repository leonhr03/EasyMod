package easymod

import com.google.common.hash.Hashing
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider
import net.minecraft.advancements.Advancement
import net.minecraft.client.data.models.BlockModelGenerators
import net.minecraft.client.data.models.ItemModelGenerators
import net.minecraft.client.data.models.model.ModelTemplates
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.data.CachedOutput
import net.minecraft.data.DataProvider
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.tags.BlockTags
import net.minecraft.world.item.crafting.CookingBookCategory
import net.minecraft.world.item.crafting.Ingredient
import net.minecraft.world.item.crafting.Recipe
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CompletableFuture

/**
 * Erzeugt alle JSON-Dateien deiner Mod automatisch (läuft automatisch vor jedem Start und vor dem Bauen der .jar).
 * Hier musst du normalerweise nichts ändern.
 */
class EasyDatagen : DataGeneratorEntrypoint {
    override fun onInitializeDataGenerator(gen: FabricDataGenerator) {
        val pack = gen.createPack()
        pack.addProvider { out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider> -> Lang(out, reg, "en_us") }
        pack.addProvider { out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider> -> Lang(out, reg, "de_de") }
        pack.addProvider { out: FabricPackOutput -> Models(out) }
        pack.addProvider { out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider> -> Recipes(out, reg) }
        pack.addProvider { out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider> -> Loot(out, reg) }
        pack.addProvider { out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider> -> BlockTagsGen(out, reg) }
        pack.addProvider { out: FabricPackOutput -> Textures(out) }
    }
}

private val mods get() = EasyMod.ALL

internal fun prettyName(id: String) = id.split('_').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }

private class Lang(out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider>, val code: String) : FabricLanguageProvider(out, code, reg) {
    override fun generateTranslations(lookup: HolderLookup.Provider, b: TranslationBuilder) {
        val de = code == "de_de"
        for (mod in mods) {
            for (i in mod.items) b.add(i.item, (if (de) i.settings.german else null) ?: i.settings.name ?: prettyName(i.id))
            for (bl in mod.blocks) b.add(bl.block, (if (de) bl.settings.german else null) ?: bl.settings.name ?: prettyName(bl.id))
            val modName = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(mod.modId).map { it.metadata.name }.orElse(prettyName(mod.modId))
            val title = (if (de) mod.tabTitleGerman else null) ?: mod.tabTitle ?: modName
            if (!b.has("itemGroup.${mod.modId}.tab")) b.add("itemGroup.${mod.modId}.tab", title)
        }
    }
}

private class Models(out: FabricPackOutput) : FabricModelProvider(out) {
    override fun generateBlockStateModels(g: BlockModelGenerators) {
        for (mod in mods) for (b in mod.blocks) g.createTrivialCube(b.block)
    }

    override fun generateItemModels(g: ItemModelGenerators) {
        for (mod in mods) for (i in mod.items) {
            val handheld = i.kind in setOf(ItemKind.SWORD, ItemKind.PICKAXE, ItemKind.AXE, ItemKind.SHOVEL, ItemKind.HOE)
            g.generateFlatItem(i.item, if (handheld) ModelTemplates.FLAT_HANDHELD_ITEM else ModelTemplates.FLAT_ITEM)
        }
    }
}

private class Recipes(out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider>) : FabricRecipeProvider(out, reg) {
    override fun createRecipeProvider(lookup: HolderLookup.Provider, recipes: BootstrapContext<Recipe<*>>, advancements: BootstrapContext<Advancement>): RecipeProvider =
        object : RecipeProvider(recipes, advancements) {
            override fun buildRecipes() {
                for (mod in mods) mod.recipes.forEachIndexed { n, r ->
                    when (r) {
                        is RecipeSpec.Shaped -> {
                            val result = Resolve.item(r.result)
                            var b = shaped(RecipeCategory.MISC, result, r.count)
                            for (row in r.rows) b = b.pattern(row)
                            for ((c, ing) in r.keys) b = b.define(c, Resolve.item(ing))
                            val first = Resolve.item(r.keys.first().second)
                            b.unlockedBy(getHasName(first), has(first)).save(output, "${mod.modId}:${idOf(result)}_shaped_$n")
                        }
                        is RecipeSpec.Shapeless -> {
                            val result = Resolve.item(r.result)
                            var b = shapeless(RecipeCategory.MISC, result, r.count)
                            for (ing in r.ingredients) b = b.requires(Resolve.item(ing))
                            val first = Resolve.item(r.ingredients.first())
                            b.unlockedBy(getHasName(first), has(first)).save(output, "${mod.modId}:${idOf(result)}_shapeless_$n")
                        }
                        is RecipeSpec.Smelting -> {
                            val input = Resolve.item(r.input)
                            val result = Resolve.item(r.result)
                            SimpleCookingRecipeBuilder.smelting(Ingredient.of(input), RecipeCategory.MISC, CookingBookCategory.MISC, result, r.xp, r.seconds * 20)
                                .unlockedBy(getHasName(input), has(input)).save(output, "${mod.modId}:${idOf(result)}_smelting_$n")
                        }
                    }
                }
            }
        }

    private fun idOf(item: net.minecraft.world.item.Item) = BuiltInRegistries.ITEM.getKey(item).path

    override fun getName() = "EasyMod Recipes"
}

private class Loot(out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider>) : FabricBlockLootSubProvider(out, reg) {
    override fun generate() {
        for (mod in mods) for (b in mod.blocks) {
            val drop = b.settings.drops
            if (drop == null) dropSelf(b.block) else add(b.block, createOreDrop(b.block, Resolve.item(drop)))
        }
    }
}

private class BlockTagsGen(out: FabricPackOutput, reg: CompletableFuture<HolderLookup.Provider>) : FabricTagsProvider.BlockTagsProvider(out, reg) {
    override fun addTags(lookup: HolderLookup.Provider) {
        for (mod in mods) for (b in mod.blocks) {
            val s = b.settings
            val key = BuiltInRegistries.BLOCK.getResourceKey(b.block).orElseThrow()
            val tool = s.tool ?: if (s.needsPickaxe || s.minMaterial != null) Tool.PICKAXE else null
            when (tool) {
                Tool.PICKAXE -> builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key)
                Tool.AXE -> builder(BlockTags.MINEABLE_WITH_AXE).add(key)
                Tool.SHOVEL -> builder(BlockTags.MINEABLE_WITH_SHOVEL).add(key)
                Tool.HOE -> builder(BlockTags.MINEABLE_WITH_HOE).add(key)
                null -> {}
            }
            when (s.minMaterial) {
                Material.STONE, Material.COPPER -> builder(BlockTags.NEEDS_STONE_TOOL).add(key)
                Material.IRON, Material.GOLD -> builder(BlockTags.NEEDS_IRON_TOOL).add(key)
                Material.DIAMOND, Material.NETHERITE -> builder(BlockTags.NEEDS_DIAMOND_TOOL).add(key)
                else -> {}
            }
        }
    }
}

/**
 * Texturen: Liegt `textures/<id>.png` im Projektordner, wird sie benutzt.
 * Sonst bekommt das Item/der Block eine bunte Platzhalter-Textur.
 */
private class Textures(val out: FabricPackOutput) : DataProvider {
    override fun run(cache: CachedOutput): CompletableFuture<*> = CompletableFuture.runAsync {
        val generated = out.outputFolder
        val projectDir = generated.parent.parent.parent // src/main/generated -> Projekt
        val resources = projectDir.resolve("src/main/resources")
        for (mod in mods) {
            for (i in mod.items) write(cache, mod, "item", i.id, projectDir, resources) { Placeholder.item(i.settings.color ?: Placeholder.colorFor(i.id), i.kind) }
            for (b in mod.blocks) write(cache, mod, "block", b.id, projectDir, resources) { Placeholder.block(b.settings.color ?: Placeholder.colorFor(b.id)) }
        }
    }

    private fun write(cache: CachedOutput, mod: EasyMod, kind: String, id: String, project: Path, resources: Path, placeholder: () -> ByteArray) {
        val rel = "assets/${mod.modId}/textures/$kind/$id.png"
        if (Files.exists(resources.resolve(rel))) return // eigene Textur im Standard-Ordner
        val custom = project.resolve("textures/$id.png")
        val bytes = if (Files.exists(custom)) Files.readAllBytes(custom) else placeholder()
        @Suppress("DEPRECATION")
        cache.writeIfNeeded(out.outputFolder.resolve(rel), bytes, Hashing.sha1().hashBytes(bytes))
    }

    override fun getName() = "EasyMod Textures"
}
