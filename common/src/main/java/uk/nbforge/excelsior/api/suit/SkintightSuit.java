package uk.nbforge.excelsior.api.suit;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record SkintightSuit(Identifier id) {
    public static final List<ArmorType> ARMOR_TYPES =
            List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);

    public SuitSet register(ArmorMaterial material) {
        Map<ArmorType, Item> pieces = new EnumMap<>(ArmorType.class);
        for (ArmorType type : ARMOR_TYPES) {
            Identifier itemId = id.withSuffix("_" + type.getName());
            Item item = createPiece(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, itemId)), material, type);
            pieces.put(type, Registry.register(BuiltInRegistries.ITEM, itemId, item));
        }
        return new SuitSet(this, Collections.unmodifiableMap(pieces));
    }

    public Item createPiece(Item.Properties properties, ArmorMaterial material, ArmorType type) {
        Item item = new Item(SkintightSuits.armorProperties(properties, material, type));
        SkintightSuits.bind(item, this);
        return item;
    }
}
