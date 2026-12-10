package com.hexvane.wraithbusters.interaction;

import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkGrid;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Vector3i;

/**
 * Base for the mod's block interactions. Since 0.8 a block can sit on an extra chunk grid; every WraithBusters
 * block reads and writes the world's own chunks, so an interaction aimed at another grid fails.
 */
abstract class WraithBustersBlockInteractionBase extends SimpleBlockInteraction {
    @Override
    protected final void interactWithBlock(
        @Nonnull World world,
        @Nonnull CommandBuffer<EntityStore> commandBuffer,
        @Nonnull InteractionType type,
        @Nonnull InteractionContext context,
        @Nullable ItemStack itemInHand,
        @Nonnull ChunkGrid chunkGrid,
        @Nonnull Vector3i targetBlock,
        @Nonnull CooldownHandler cooldownHandler
    ) {
        if (!chunkGrid.isMainChunkGrid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        interactWithWorldBlock(world, commandBuffer, type, context, itemInHand, targetBlock, cooldownHandler);
    }

    /** Handles an interaction with a block of the world's main chunk grid. */
    protected abstract void interactWithWorldBlock(
        @Nonnull World world,
        @Nonnull CommandBuffer<EntityStore> commandBuffer,
        @Nonnull InteractionType type,
        @Nonnull InteractionContext context,
        @Nullable ItemStack itemInHand,
        @Nonnull Vector3i targetBlock,
        @Nonnull CooldownHandler cooldownHandler
    );

    @Override
    protected void simulateInteractWithBlock(
        @Nonnull InteractionType interactionType,
        @Nonnull InteractionContext interactionContext,
        @Nullable ItemStack itemStack,
        @Nonnull World world,
        @Nonnull ChunkGrid chunkGrid,
        @Nonnull Vector3i vector3i
    ) {}
}
