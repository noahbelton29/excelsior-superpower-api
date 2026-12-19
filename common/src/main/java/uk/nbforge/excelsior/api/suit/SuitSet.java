package uk.nbforge.excelsior.api.suit;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Map;

public record SuitSet(SkintightSuit suit, Map<ArmorType, Item> pieces) {
    public Item helmet() {
        return get(ArmorType.HELMET);
    }

    public Item chestplate() {
        return get(ArmorType.CHESTPLATE);
    }

    public Item leggings() {
        return get(ArmorType.LEGGINGS);
    }

    public Item boots() {
        return get(ArmorType.BOOTS);
    }

    public Item get(ArmorType type) {
        Item item = pieces.get(type);
        if (item == null) throw new IllegalArgumentException(suit.id() + " has no " + type.getName());
        return item;
    }
}
