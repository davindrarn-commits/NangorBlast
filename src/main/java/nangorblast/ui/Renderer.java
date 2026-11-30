package nangorblast.ui;

import nangorblast.core.GameWorld;

/** View: hanya MEMBACA GameWorld, tidak pernah mengubahnya. */
public interface Renderer {
    void render(GameWorld world);
}
