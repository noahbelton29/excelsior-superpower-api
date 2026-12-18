package uk.nbforge.excelsior.impl.power;

import org.jspecify.annotations.Nullable;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

final class PlayerPowerData {
    final Set<Identifier> powers = new LinkedHashSet<>();
    final Map<Identifier, Integer> cooldowns = new HashMap<>();
    @Nullable Identifier heroClass;
}
