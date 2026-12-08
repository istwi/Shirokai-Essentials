package dev.shirokai.essentials;

import dev.shirokai.essentials.integrations.BreedingLock;
import net.minecraft.nbt.NbtCompound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BreedingLockTest {
    public record Pokemon(NbtCompound data) {
        public NbtCompound getPersistentData() {
            return data;
        }
    }

    @Test
    void readsTheIndividualPersistentMarkerFromEitherParent() {
        var cleanData = new NbtCompound();
        var markedData = new NbtCompound();
        markedData.putBoolean("shirokai_essentials:sterile", true);
        assertFalse(BreedingLock.isMarked(new Pokemon(cleanData)));
        assertTrue(BreedingLock.isMarked(new Pokemon(markedData.copy())));
        assertFalse(BreedingLock.isMarked(new Pokemon(cleanData.copy())));
    }
}
