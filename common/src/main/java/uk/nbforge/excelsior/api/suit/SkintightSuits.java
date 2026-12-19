package uk.nbforge.excelsior.api.suit;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import uk.nbforge.excelsior.Constants;
import uk.nbforge.excelsior.impl.suit.SuitFiles;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class SkintightSuits {
    private static final Map<Item, SkintightSuit> BY_ITEM = new ConcurrentHashMap<>();

    private SkintightSuits() {}

    public static Map<String, SuitSet> registerAll(String modId) {
        Map<String, SuitSet> sets = new LinkedHashMap<>();
        SuitFiles.readAll(modId).forEach((name, file) -> {
            SkintightSuit suit = new SkintightSuit(Identifier.fromNamespaceAndPath(modId, name));
            sets.put(name, suit.register(file.armor().material()));
        });
        Constants.LOG.info("Loaded {} suits for {}: {}", sets.size(), modId, sets.keySet());
        return sets;
    }

    public static void bind(Item item, SkintightSuit suit) {
        SkintightSuit old = BY_ITEM.putIfAbsent(item, suit);
        if (old == null || old == suit) return;
        throw new IllegalStateException("Item already bound to suit " + old.id());
    }

    public static Optional<SkintightSuit> getSuit(Item item) {
        return Optional.ofNullable(BY_ITEM.get(item));
    }

    public static Optional<SkintightSuit> getWornSuit(ItemStack stack, EquipmentSlot slot) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot() != slot) return Optional.empty();

        return getSuit(stack.getItem());
    }

    public static ArmorMaterial material(int durability, int helmet, int chestplate, int leggings, int boots) {
        Map<ArmorType, Integer> defense = Map.of(
                ArmorType.HELMET, helmet,
                ArmorType.CHESTPLATE, chestplate,
                ArmorType.LEGGINGS, leggings,
                ArmorType.BOOTS, boots);
        var unusedAsset = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("excelsior", "skintight"));
        return new ArmorMaterial(durability, defense, 15, SoundEvents.ARMOR_EQUIP_LEATHER,
                0.0F, 0.0F, ItemTags.REPAIRS_LEATHER_ARMOR, unusedAsset);
    }

    public static Item.Properties armorProperties(Item.Properties properties, ArmorMaterial material, ArmorType type) {
        Equippable noModel = Equippable.builder(type.getSlot()).setEquipSound(material.equipSound()).build();
        return properties.humanoidArmor(material, type).component(DataComponents.EQUIPPABLE, noModel);
    }
}
