package local.hank.mindful;

// Pure Java so timing and replay can be tested without an Android device.
// Keep only a configured app index (-1 for everything else), never a usage log.
final class Foreground {
    private static final long REPLAY_MS = 5000, PAGE_GAP_MS = 1200;
    private static final class State {
        int app = -1;
        long entered = -1, paused = -1;
        void copy(State other) {
            app = other.app;
            entered = other.entered;
            paused = other.paused;
        }
        void accept(long time, int index, boolean resumed) {
            if (resumed) {
                if (app != index || (paused >= 0 && time - paused >= PAGE_GAP_MS))
                    entered = time;
                app = index;
                paused = -1;
            } else if (app == index && index >= 0 && paused < 0) {
                paused = time;
            }
        }
    }

    // Replay the recent window from a checkpoint, not from its previous result.
    private final State checkpoint = new State(), current = new State();
    private long start, nextStart, end;
    private int previous = -1;
    private long previousEntry = -1;

    void reset(long now) {
        start = end = now;
        checkpoint.app = previous = -1;
        checkpoint.paused = checkpoint.entered = previousEntry = -1;
        current.copy(checkpoint);
    }
    long begin(long now) {
        if (now < end || now - start > 30000) {
            reset(Math.max(0, now - REPLAY_MS));
            previous = -2; // Invalidate any overlay and timer held by the service.
        }
        end = now;
        nextStart = Math.max(start, now - REPLAY_MS);
        current.copy(checkpoint);
        return start;
    }
    void event(long time, int index, boolean resumed) {
        if (time < start || time >= end) return;
        current.accept(time, index, resumed);
        if (time < nextStart) checkpoint.copy(current);
    }
    boolean finish() {
        start = nextStart;
        if (current.paused >= 0 && end - current.paused >= PAGE_GAP_MS)
            current.app = -1;
        int index = current.app;
        boolean changed = index != previous || (index >= 0 && current.entered != previousEntry);
        previous = index;
        previousEntry = current.entered;
        return changed;
    }
    int app() { return previous; }
    boolean paused() { return current.paused >= 0; }
}

