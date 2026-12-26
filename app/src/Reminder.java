package local.hank.mindful;

/** One foreground visit. All deadlines use elapsedRealtime, never wall clock. */
final class Reminder {
    static final int NONE = -2, ASK = -1;
    private static final long AGAIN = 10_000;
    private int stage = NONE, next = NONE;
    private long due;
    private boolean deferred;

    void reset() {
        stage = next = NONE;
        due = 0;
        deferred = false;
    }

    void start(int mode, long now, int minutesB) {
        reset();
        if (mode == 1) stage = ASK;
        if (mode == 2) schedule(4, now + 60_000L * minutesB);
    }

    private void schedule(int target, long deadline) {
        stage = NONE;
        next = target;
        due = deadline;
    }

    boolean canDefer() { return stage == ASK && !deferred; }
    boolean defer(long now) {
        if (!canDefer()) return false;
        deferred = true;
        schedule(ASK, now + AGAIN);
        return true;
    }

    int current(long now) {
        if (due > 0 && now >= due) {
            stage = next;
            due = 0;
            next = NONE;
        }
        return stage;
    }

    // A click from a previous window, or a second tap, must not count twice.
    int choose(int expected, int choice, long now, int minutes) {
        if (stage == NONE || stage != expected) return -1;
        if (stage == ASK && (choice < 0 || choice > 4)) return -1;
        int record = stage == ASK ? choice : (choice == 4 ? 5 : -1);
        stage = NONE;
        if (choice >= 0 && choice != 4)
            schedule(choice == 5 ? 4 : choice, now + minutes * 60_000L);
        return record;
    }

    boolean timed() { return due > 0; }
    long delay(long now) {
        return due > now ? Math.min(900, due - now) : 900;
    }
}
