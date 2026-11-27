package com.hlpriver.platinum_crafting.world;

import com.hlpriver.platinum_crafting.core.PlatinumCore;
import com.hlpriver.platinum_crafting.network.JukeboxAudioMessage;
import com.hlpriver.platinum_crafting.network.JukeboxStopMessage;
import com.hlpriver.platinum_crafting.network.MNetwork;
import com.hlpriver.platinum_crafting.util.PlatinumDiscs;
import com.hlpriver.platinum_crafting.util.RecordFiles;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.JukeboxTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStoppedEvent;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Keeps track of vanilla jukeboxes playing a recorded platinum disc.
 *
 * <p>The vanilla {@code JukeboxTileEntity} never sends its stored record to
 * clients, so a client cannot detect the inserted disc by itself. The server
 * therefore owns the state: when a recorded disc is inserted it resolves the
 * ogg path in the world save and tells every nearby player to play it, and it
 * periodically checks that the disc is still inside to tell them to stop when
 * it is ejected or the jukebox is broken.</p>
 */
@Mod.EventBusSubscriber(modid = PlatinumCore.MOD_ID)
public final class JukeboxRecordTracker {
    /** How far the recorded music is sent, in blocks. */
    private static final double RANGE = 64.0D;
    private static final int CHECK_INTERVAL = 5;

    /** Tracked jukeboxes, per dimension: position -> recorded file inside. */
    private static final Map<RegistryKey<World>, Map<BlockPos, String>> TRACKED = new HashMap<>();

    private static int tickCounter;

    private JukeboxRecordTracker() {
    }

    /** Called on the server right after a recorded disc was put into a jukebox. */
    public static void start(ServerWorld world, BlockPos pos, ItemStack disc) {
        String file = PlatinumDiscs.getRecordedFile(disc);
        if (file.isEmpty()) {
            return;
        }

        String path;
        try {
            File target = RecordFiles.resolveWorldRelativePath(world.getServer(), file);
            if (!target.isFile()) {
                return;
            }
            path = target.getAbsolutePath();
        } catch (IOException | RuntimeException exception) {
            return;
        }

        TRACKED.computeIfAbsent(world.getDimensionKey(), key -> new HashMap<>())
                .put(pos.toImmutable(), file);
        send(world, pos, new JukeboxAudioMessage(pos, path, PlatinumDiscs.getRecordName(disc)));
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++tickCounter % CHECK_INTERVAL != 0) {
            return;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }

        Iterator<Map.Entry<RegistryKey<World>, Map<BlockPos, String>>> dimensions =
                TRACKED.entrySet().iterator();
        while (dimensions.hasNext()) {
            Map.Entry<RegistryKey<World>, Map<BlockPos, String>> dimension = dimensions.next();
            ServerWorld world = server.getWorld(dimension.getKey());
            if (world == null) {
                dimensions.remove();
                continue;
            }

            Iterator<Map.Entry<BlockPos, String>> records = dimension.getValue().entrySet().iterator();
            while (records.hasNext()) {
                Map.Entry<BlockPos, String> record = records.next();
                if (!isStillPlaying(world, record.getKey(), record.getValue())) {
                    records.remove();
                    send(world, record.getKey(), new JukeboxStopMessage(record.getKey()));
                }
            }
            if (dimension.getValue().isEmpty()) {
                dimensions.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopped(FMLServerStoppedEvent event) {
        TRACKED.clear();
    }

    private static boolean isStillPlaying(ServerWorld world, BlockPos pos, String file) {
        if (!world.isBlockLoaded(pos)) {
            // Keep the entry: the chunk is not loaded, so nobody is listening
            // and forcing a chunk load here would be wasteful.
            return true;
        }
        TileEntity tileEntity = world.getTileEntity(pos);
        if (!(tileEntity instanceof JukeboxTileEntity)) {
            return false;
        }
        ItemStack record = ((JukeboxTileEntity) tileEntity).getRecord();
        return PlatinumDiscs.isRecordedPlatinumDisc(record)
                && file.equals(PlatinumDiscs.getRecordedFile(record));
    }

    private static <MSG> void send(ServerWorld world, BlockPos pos, MSG message) {
        forEachNearby(world, pos, player -> MNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player), message));
    }

    private static void forEachNearby(ServerWorld world, BlockPos pos, Consumer<ServerPlayerEntity> action) {
        double rangeSquared = RANGE * RANGE;
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
                    <= rangeSquared) {
                action.accept(player);
            }
        }
    }
}
