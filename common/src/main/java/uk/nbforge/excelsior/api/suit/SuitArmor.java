package uk.nbforge.excelsior.api.suit;

import net.minecraft.world.item.equipment.ArmorMaterial;

public record SuitArmor(int durability, int helmet, int chestplate, int leggings, int boots) {
    public static final SuitArmor DEFAULT = new SuitArmor(10, 1, 2, 2, 1);

    public ArmorMaterial material() {
        return SkintightSuits.material(durability, helmet, chestplate, leggings, boots);
    }
}
