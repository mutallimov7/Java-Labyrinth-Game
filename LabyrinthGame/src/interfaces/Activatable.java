package interfaces;

import objects.GameObject;

/**
 * Activatable interface - any entity that can be activated with a game object.
 */
public interface Activatable {
    void activate(GameObject object);
}
