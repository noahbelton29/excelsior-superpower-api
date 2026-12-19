package uk.nbforge.excelsior.impl.client.suit;

import net.minecraft.resources.Identifier;

public record SuitPiece(Identifier texture, Identifier slimTexture, int partMask) {
    public Identifier texture(boolean slim) {
        return slim ? slimTexture : texture;
    }
}
