package local.hank.mindful;

/** One foreground visit. All deadlines use elapsedRealtime, never wall clock. */
final class Reminder {
    static final int NONE = -2, ASK = -1;
    static final long GRACE = 30 * 60_000L;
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

    // Only an actual A-mode selection can be resumed. A due prompt stays due.
    String snapshot(int boot, long now) {
        int purpose = stage == NONE ? next : stage;
        if (purpose < 0 || purpose > 3) return null;
        return boot + ":" + purpose + ":" + (due > 0 ? due : now) + ":" + now;
    }

    void enter(int mode, long now, int minutesB, int boot, String saved) {
        start(mode, now, minutesB);
        if (mode != 1 || saved == null) return;
        String[] fields = saved.split(":");
        if (fields.length != 4) return;
        try {
            if (Integer.parseInt(fields[0]) != boot) return;
            int purpose = Integer.parseInt(fields[1]);
            long deadline = Long.parseLong(fields[2]), left = Long.parseLong(fields[3]);
            if (purpose < 0 || purpose > 3 || deadline <= 0 || left < 0 ||
                now < left || now - left > GRACE) return;
            schedule(purpose, deadline);
        } catch (NumberFormatException invalid) { /* Ask again. */ }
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

    // Return a single daily counter, or -1 on a stale or unsupported tap.
    int choose(int expected, int choice, long now, int minutes) {
        if (stage == NONE || stage != expected) return -1;
        if (stage == ASK) {
            if (choice < 0 || choice > 4) return -1;
        } else if (choice != 4 && choice != (stage == 4 ? 5 : stage)) return -1;
        int record = stage == ASK ? choice : (choice == 4 ? History.HOME : History.EXTEND) + stage;
        reset();
        if (choice != 4) schedule(choice == 5 ? 4 : choice, now + minutes * 60_000L);
        return record;
    }

    boolean timed() { return due > 0; }
    long delay(long now) {
        return due > now ? Math.min(900, due - now) : 900;
    }
}
