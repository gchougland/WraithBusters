package com.hexvane.wraithbusters.door;

import com.hexvane.wraithbusters.game.GamePhase;
import com.hexvane.wraithbusters.game.GameRegistry;
import com.hexvane.wraithbusters.game.GameSession;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityTrackerSystems;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityVisibilityFilter;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Ghosts never see human locked-door interact markers; humans see them during active rounds. */
public final class HumanLockedDoorVisibilitySystem extends EntityVisibilityFilter {
    /** Markers carry no component of their own; they are recognised by UUID in {@link #isHidden}. */
    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return EntityTrackerSystems.VisibilitySlot.getComponentType();
    }

    @Override
    public boolean appliesTo(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        GameSession session = activeSession(commandBuffer);
        if (session == null || !HumanLockedDoorMarkerService.hasTrackedMarkers(session)) {
            return false;
        }
        PlayerRef playerRef = viewerChunk.getComponent(viewerIndex, PlayerRef.getComponentType());
        Player player = viewerChunk.getComponent(viewerIndex, Player.getComponentType());
        if (playerRef == null || player == null) {
            return false;
        }
        return !HumanLockedDoorMarkerService.canPlayerSeeMarkers(session, playerRef.getUuid(), player);
    }

    @Override
    public boolean isHidden(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull Ref<EntityStore> targetRef,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        return HumanLockedDoorMarkerService.isTrackedMarker(targetRef, commandBuffer.getStore());
    }

    @Nullable
    private static GameSession activeSession(@Nonnull CommandBuffer<EntityStore> commandBuffer) {
        GameSession session = GameRegistry.get()
            .getSessionForWorld(commandBuffer.getExternalData().getWorld().getWorldConfig().getUuid());
        return session != null && session.getPhase() == GamePhase.ACTIVE ? session : null;
    }
}
