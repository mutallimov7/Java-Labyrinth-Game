package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Lock - can be opened by multiple valid key IDs.
 */
public class Lock {
    private boolean locked;
    private final List<String> validKeyIds;

    public Lock(String... keyIds) {
        this.locked = true;
        this.validKeyIds = new ArrayList<>(List.of(keyIds));
    }

    public boolean isLocked() { return locked; }

    public boolean tryUnlock(String keyId) {
        if (validKeyIds.contains(keyId)) {
            locked = false;
            return true;
        }
        return false;
    }

    public void unlock() { locked = false; }
    public void lock()   { locked = true; }
}
