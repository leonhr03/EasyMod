package easymod

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState

/**
 * Alles, was du in Ereignissen mit dem Spieler machen kannst.
 * Innerhalb von `onPlayerJoin { ... }`, `command("…") { ... }` usw. schreibst du einfach `say("Hallo")`.
 */
open class PlayerContext(
    /** Der Minecraft-Spieler (für Fortgeschrittene) */
    val player: Player,
) {
    /** Name des Spielers */
    val name: String get() = player.name.string

    /** Die Welt, in der der Spieler ist */
    val level: Level get() = player.level()

    /** Position des Spielers */
    val x: Double get() = player.x
    val y: Double get() = player.y
    val z: Double get() = player.z

    /** Leben (0–20) */
    val health: Float get() = player.health

    /** Ist der Spieler im Kreativmodus? */
    val isCreative: Boolean get() = player.isCreative

    /** Schreibt dem Spieler eine Nachricht in den Chat */
    fun say(text: String) = player.sendSystemMessage(Component.literal(text))

    /** Schreibt allen Spielern eine Nachricht */
    fun broadcast(text: String) {
        val server = (level as? ServerLevel)?.server ?: return
        server.playerList.broadcastSystemMessage(Component.literal(text), false)
    }

    /** Gibt dem Spieler Items, z. B. `give(RUBY, 5)` oder `give("diamond")` */
    fun give(item: Any, count: Int = 1) {
        val stack = ItemStack(Resolve.item(item), count)
        if (!player.inventory.add(stack)) (level as? ServerLevel)?.let { player.spawnAtLocation(it, stack) }
    }

    /** Hält der Spieler dieses Item in der Hand? */
    fun isHolding(item: Any): Boolean = player.mainHandItem.`is`(Resolve.item(item))

    /** Heilt den Spieler (Standard: komplett) */
    fun heal(amount: Float = 20f) = player.heal(amount)

    /** Macht den Spieler satt */
    fun feed() { player.foodData.foodLevel = 20; player.foodData.setSaturation(10f) }

    /** Teleportiert den Spieler */
    fun teleport(x: Double, y: Double, z: Double) = player.teleportTo(x, y, z)

    /** Setzt den Spieler in Brand */
    fun setOnFire(seconds: Int = 5) = player.igniteForSeconds(seconds.toFloat())

    /** Gibt einen Trank-Effekt, z. B. `effect(Effect.SPEED, seconds = 30, level = 2)` */
    fun effect(effect: Effect, seconds: Int = 10, level: Int = 1) {
        player.addEffect(MobEffectInstance(effect.holder, seconds * 20, (level - 1).coerceAtLeast(0)))
    }

    /** Lässt einen Blitz beim Spieler einschlagen */
    fun lightning() {
        val lvl = level as? ServerLevel ?: return
        val bolt = EntityTypes.LIGHTNING_BOLT.create(lvl, EntitySpawnReason.TRIGGERED) ?: return
        bolt.setPos(x, y, z)
        lvl.addFreshEntity(bolt)
    }

    /** Explosion beim Spieler (zerstört keine Blöcke) */
    fun explode(power: Float = 2f) {
        val lvl = level as? ServerLevel ?: return
        lvl.explode(null, x, y, z, power, Level.ExplosionInteraction.NONE)
    }
}

/** Ereignis „Block wird abgebaut“ – zusätzlich zu allem aus PlayerContext */
class BlockBreakContext(
    player: Player,
    /** Position des Blocks */
    val pos: BlockPos,
    /** Der Block-Zustand (für Fortgeschrittene) */
    val state: BlockState,
) : PlayerContext(player) {
    internal var cancelled = false

    /** ID des Blocks, z. B. "minecraft:stone" */
    val blockId: String get() = BuiltInRegistries.BLOCK.getKey(state.block).toString()

    /** Ist es dieser Block? `isBlock("diamond_ore")` oder `isBlock(RUBY_BLOCK)` */
    fun isBlock(block: Any): Boolean = Resolve.block(block)?.let { state.`is`(it) } ?: false

    /** Verhindert das Abbauen */
    fun cancel() { cancelled = true }

    /** Lässt zusätzlich Items an der Stelle fallen */
    fun dropItem(item: Any, count: Int = 1) {
        val lvl = level as? ServerLevel ?: return
        net.minecraft.world.level.block.Block.popResource(lvl, pos, ItemStack(Resolve.item(item), count))
    }
}
