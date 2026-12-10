package com.hexvane.wraithbusters.possessable;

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
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** Hides possessable marker icon entities from human players. Ghosts and creative-mode players still see them. */
public final class PossessableMarkerIconVisibilitySystem extends EntityVisibilityFilter {
    /** Icons carry no component of their own; they are recognised by ref in {@link #isHidden}. */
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
        GameSession session = iconSession(commandBuffer);
        if (session == null || PossessableMarkerIconService.activeIconRefs(session.getSessionId()).isEmpty()) {
            return false;
        }
        PlayerRef playerRef = viewerChunk.getComponent(viewerIndex, PlayerRef.getComponentType());
        Player player = viewerChunk.getComponent(viewerIndex, Player.getComponentType());
        if (playerRef == null || player == null) {
            return false;
        }
        return !PossessableMarkerIconService.canPlayerSeeIcons(session, playerRef.getUuid(), player);
    }

    @Override
    public boolean isHidden(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull Ref<EntityStore> targetRef,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        GameSession session = iconSession(commandBuffer);
        return session != null && PossessableMarkerIconService.activeIconRefs(session.getSessionId()).contains(targetRef);
    }

    @Nullable
    private static GameSession iconSession(@Nonnull CommandBuffer<EntityStore> commandBuffer) {
        GameSession session = GameRegistry.get()
            .getSessionForWorld(commandBuffer.getExternalData().getWorld().getWorldConfig().getUuid());
        if (session == null) {
            return null;
        }
        if (session.getPhase() != GamePhase.ACTIVE && !GhostTestService.hasTestMarkers(session)) {
            return null;
        }
        return session;
    }
}
