package dev.shirokai.essentials.mixin;

import dev.shirokai.essentials.integrations.BreedingLock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Pseudo
@Mixin(targets = "dev.shirokai.daycare.integration.BreedingRules", remap = false)
public abstract class DaycareBreedingMixin {
    @Unique
    private static void shirokaiEssentials$breedingGuard() {}

    @Inject(method = "incompatible(Lcom/cobblemon/mod/common/pokemon/Pokemon;Lcom/cobblemon/mod/common/pokemon/Pokemon;Ldev/shirokai/daycare/config/Settings$Breeding;)Ljava/util/Optional;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void shirokaiEssentials$rejectSterileParents(@Coerce Object first, @Coerce Object second,
                                                               @Coerce Object settings,
                                                               CallbackInfoReturnable<Optional<String>> result) {
        if (BreedingLock.isMarked(first) || BreedingLock.isMarked(second)) {
            result.setReturnValue(Optional.of("Um dos Pokémon foi castrado e não pode reproduzir."));
        }
    }
}
