package uk.nbforge.excelsior.impl.client.suit;

import org.jspecify.annotations.Nullable;

public final class SuitAccess {
    private SuitAccess() {}

    public interface State {
        @Nullable SuitRenderData excelsior$getSuitData();

        void excelsior$setSuitData(@Nullable SuitRenderData data);
    }

    public interface SkinModel {
        void excelsior$markAsSkinModel();
    }

    public interface Renderer {
        @Nullable SuitModel excelsior$getSuitModel();
    }

    public static @Nullable SuitRenderData data(Object avatarRenderState) {
        return ((State) avatarRenderState).excelsior$getSuitData();
    }
}
