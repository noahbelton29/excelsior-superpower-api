package uk.nbforge.excelsior.api.hero;

import net.minecraft.resources.Identifier;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public final class HeroClass {
    private final Identifier id;
    private final Set<Identifier> powers;

    private HeroClass(Identifier id, Set<Identifier> powers) {
        this.id = id;
        this.powers = Collections.unmodifiableSet(powers);
    }

    public Identifier id() {
        return id;
    }

    public Set<Identifier> powers() {
        return powers;
    }

    public static Builder builder(Identifier id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final Identifier id;
        private final Set<Identifier> powers = new LinkedHashSet<>();

        private Builder(Identifier id) {
            this.id = id;
        }

        public Builder power(Identifier powerId) {
            powers.add(powerId);
            return this;
        }

        public HeroClass build() {
            return new HeroClass(id, new LinkedHashSet<>(powers));
        }
    }
}
