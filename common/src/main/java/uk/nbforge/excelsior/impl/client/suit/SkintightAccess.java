package uk.nbforge.excelsior.impl.client.suit;

import org.jspecify.annotations.Nullable;

public final class SkintightAccess {
    private SkintightAccess() {}

    public interface State {
        @Nullable SkintightRenderData excelsior$getSuitData();

        void excelsior$setSuitData(@Nullable SkintightRenderData data);
    }

    public interface SkinModel {
        void excelsior$markAsSkinModel();
    }

    public interface Renderer {
        @Nullable SkintightSuitModel excelsior$getSuitModel();
    }

    public static @Nullable SkintightRenderData data(Object avatarRenderState) {
        return ((State) avatarRenderState).excelsior$getSuitData();
    }
}
