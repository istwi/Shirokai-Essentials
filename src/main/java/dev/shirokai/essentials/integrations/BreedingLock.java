package dev.shirokai.essentials.integrations;

import dev.shirokai.essentials.Messages;
import dev.shirokai.essentials.ShirokaiEssentials;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Server-only bridge. Cobblemon and Daycare remain optional for the rest of Essentials. */
public final class BreedingLock {
    private static final String MARKER = "shirokai_essentials:sterile";
    private static final String RULES = "dev.shirokai.daycare.integration.BreedingRules";
    private static final long CONFIRMATION_NANOS = TimeUnit.SECONDS.toNanos(30);

    private record Pending(UUID pokemon, int slot, long expiresAt) {}

    private final Map<UUID, Pending> pending = new HashMap<>();

    public int command(ServerCommandSource source, Messages messages, int slot, boolean confirm)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        Pending selection = pending.remove(player.getUuid());
        var loader = FabricLoader.getInstance();
        if (!loader.isModLoaded("cobblemon") || !loader.isModLoaded("shirokai_daycare")) {
            return messages.error(source, "sterility_unavailable");
        }
        try {
            // The unique method exists only when the Daycare mixin has been applied.
            Class.forName(RULES, false, getClass().getClassLoader())
                    .getDeclaredMethod("shirokaiEssentials$breedingGuard");
            Class<?> cobblemon = Class.forName("com.cobblemon.mod.common.Cobblemon");
            Object storage = cobblemon.getMethod("getStorage").invoke(cobblemon.getField("INSTANCE").get(null));
            Object party = storage.getClass().getMethod("getParty", ServerPlayerEntity.class).invoke(storage, player);
            Object pokemon = party.getClass().getMethod("get", int.class).invoke(party, slot - 1);
            if (pokemon == null) {
                return messages.error(source, "sterility_empty_slot", "slot", slot);
            }

            UUID id = (UUID) pokemon.getClass().getMethod("getUuid").invoke(pokemon);
            NbtCompound data = persistentData(pokemon);
            if (data.getBoolean(MARKER)) return messages.error(source, "sterility_already");
            long now = System.nanoTime();
            if (confirm && (selection == null || selection.slot() != slot
                    || !selection.pokemon().equals(id) || now - selection.expiresAt() >= 0)) {
                return messages.error(source, "sterility_selection_changed", "slot", slot);
            }

            String name = ((Text) pokemon.getClass().getMethod("getDisplayName", boolean.class)
                    .invoke(pokemon, true)).getString();
            if (!confirm) {
                pending.put(player.getUuid(), new Pending(id, slot, now + CONFIRMATION_NANOS));
                return messages.send(source, "sterility_confirm", "pokemon", name, "slot", slot);
            }

            var notifyStore = party.getClass().getMethod("onPokemonChanged", pokemon.getClass());
            data.putBoolean(MARKER, true);
            notifyStore.invoke(party, pokemon);
            ShirokaiEssentials.LOGGER.info("Reprodução bloqueada permanentemente para Pokémon {} de {}", id, player.getUuid());
            return messages.send(source, "sterility_done", "pokemon", name);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            ShirokaiEssentials.LOGGER.warn("Falha na integração de castração com o Daycare", e);
            return messages.error(source, "sterility_unavailable");
        }
    }

    public void disconnect(UUID player) {
        pending.remove(player);
    }

    public void clear() {
        pending.clear();
    }

    public static boolean isMarked(Object pokemon) {
        try {
            return persistentData(pokemon).getBoolean(MARKER);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Não foi possível verificar a marca de castração", e);
        }
    }

    private static NbtCompound persistentData(Object pokemon) throws ReflectiveOperationException {
        return (NbtCompound) pokemon.getClass().getMethod("getPersistentData").invoke(pokemon);
    }
}
