package com.hexvane.wraithbusters.team;

import com.hexvane.wraithbusters.game.GamePhase;
import com.hexvane.wraithbusters.game.GameRegistry;
import com.hexvane.wraithbusters.game.GameSession;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.tracker.EntityVisibilityFilter;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Enforces team visibility every tick. Humans cannot see ghosts or spectators during an active round,
 * even when entity markers bypass {@code HiddenPlayersManager}.
 */
public final class GhostPlayerVisibilitySystem extends EntityVisibilityFilter {
    /** Only other players can be hidden. */
    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return PlayerRef.getComponentType();
    }

    @Override
    public boolean appliesTo(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        GameSession session = activeSession(commandBuffer);
        if (session == null) {
            return false;
        }
        PlayerRef viewerPlayerRef = viewerChunk.getComponent(viewerIndex, PlayerRef.getComponentType());
        Player viewer = viewerChunk.getComponent(viewerIndex, Player.getComponentType());
        if (viewerPlayerRef == null || viewer == null) {
            return false;
        }
        UUID viewerUuid = viewerPlayerRef.getUuid();
        if (TeamSetupService.canBypassTeamVisibility(viewerUuid, viewer)) {
            return false;
        }
        return session.getPlayers().get(viewerUuid) != null;
    }

    @Override
    public boolean isHidden(
        @Nonnull ArchetypeChunk<EntityStore> viewerChunk,
        int viewerIndex,
        @Nonnull Ref<EntityStore> targetRef,
        @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        GameSession session = activeSession(commandBuffer);
        PlayerRef viewerPlayerRef = viewerChunk.getComponent(viewerIndex, PlayerRef.getComponentType());
        PlayerRef targetPlayerRef = commandBuffer.getComponent(targetRef, PlayerRef.getComponentType());
        if (session == null || viewerPlayerRef == null || targetPlayerRef == null) {
            return false;
        }
        return !TeamSetupService.shouldViewerSeeSessionPlayer(session, viewerPlayerRef.getUuid(), targetPlayerRef.getUuid());
    }

    @Nullable
    private static GameSession activeSession(@Nonnull CommandBuffer<EntityStore> commandBuffer) {
        GameSession session = GameRegistry.get()
            .getSessionForWorld(commandBuffer.getExternalData().getWorld().getWorldConfig().getUuid());
        return session != null && session.getPhase() == GamePhase.ACTIVE ? session : null;
    }
}
