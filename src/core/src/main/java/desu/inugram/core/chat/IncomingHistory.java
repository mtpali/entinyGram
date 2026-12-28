package desu.inugram.core.chat;

import java.util.LinkedHashMap;

public final class IncomingHistory {
    private static final long TTL_MS = 15 * 60_000L;
    private final LinkedHashMap<Long, Hint> hints = new LinkedHashMap<>();

    private static final class Hint {
        final int id;
        final long time;

        Hint(int id, long time) {
            this.id = id;
            this.time = time;
        }
    }

    public synchronized void note(long dialog, int id, long now) {
        if (dialog <= 0 || id <= 0) return;
        Hint previous = hints.get(dialog);
        if (previous != null && now - previous.time < TTL_MS && previous.id >= id) return;
        hints.remove(dialog);
        hints.put(dialog, new Hint(id, now));
        if (hints.size() > 128) hints.remove(hints.keySet().iterator().next());
    }

    public synchronized boolean hasRecent(long dialog, long now) {
        Hint hint = hints.get(dialog);
        return hint != null && now - hint.time < TTL_MS;
    }

    public synchronized boolean behind(long dialog, int newest, int dialogTop, long now) {
        if (dialog <= 0 || newest <= 0) return false;
        Hint hint = hints.get(dialog);
        if (hint != null && (now - hint.time >= TTL_MS || newest >= hint.id)) {
            hints.remove(dialog);
            hint = null;
        }
        return dialogTop > newest || (hint != null && hint.id > newest);
    }

    public synchronized void clear() {
        hints.clear();
    }
}
