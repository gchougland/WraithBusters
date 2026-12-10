package com.hexvane.wraithbusters.ghost;

import com.hexvane.wraithbusters.debug.GhostTestService;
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
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Humans never see phase portals. Ghosts see both portal sides. Creative and setup builders see all.
 */
public final class PhasePortalVisibilitySystem extends EntityVisibilityFilter {
    /** Portals carry no component of their own; they are recognised by role in {@link #isHidden}. */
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
        GameSession session = GameRegistry.get()
            .getSessionForWorld(commandBuffer.getExternalData().getWorld().getWorldConfig().getUuid());
        if (session == null) {
            return false;
        }
        if (session.getPhase() != GamePhase.ACTIVE && !GhostTestService.hasTestMarkers(session)) {
            return false;
        }
        if (!PhasePortalMarkerService.hasTrackedPortals(session)) {
            return false;
        }
        PlayerRef playerRef = viewerChunk.getComponent(viewerIndex, PlayerRef.getComponentType());
        Player player = viewerChunk.getComponent(viewerIndex, Player.getComponentType());
        if (playerRef == null || player == null) {
            return false;
        }
        UUID uuid = playerRef.getUuid();
        return !PhasePortalMarkerService.canPlayerSeeAllPhasePortals(session, uuid, player)
            && !PhasePortalMarkerService.canPlayerSeePhasePortals(session, uuid);
    }

    @Override
    public boolean isHidden(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull Ref<EntityStore> targetRef,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        return PhasePortalMarkerService.isTrackedPortal(targetRef, commandBuffer.getStore());
    }
}
