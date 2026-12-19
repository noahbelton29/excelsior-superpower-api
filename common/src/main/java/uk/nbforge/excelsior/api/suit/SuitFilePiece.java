package uk.nbforge.excelsior.api.suit;

import java.util.List;
import java.util.Optional;

public record SuitFilePiece(Optional<String> texture, Optional<String> slim, Optional<List<BodyPart>> parts) {
    public static final SuitFilePiece EMPTY = new SuitFilePiece(Optional.empty(), Optional.empty(), Optional.empty());

    public static SuitFilePiece texture(String texture) {
        return new SuitFilePiece(Optional.of(texture), Optional.empty(), Optional.empty());
    }

    public SuitFilePiece withSlim(String slim) {
        return new SuitFilePiece(texture, Optional.of(slim), parts);
    }

    public SuitFilePiece withParts(BodyPart... parts) {
        return new SuitFilePiece(texture, slim, Optional.of(List.of(parts)));
    }
}
