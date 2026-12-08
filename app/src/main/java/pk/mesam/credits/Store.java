package pk.mesam.credits;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

/** Keeps the app data and the queue of Letswork events in SharedPreferences. */
final class Store {
    private static final String PREFS = "credits";
    private static final long DUPLICATE_WINDOW_MS = 30 * 60 * 1000L;

    private Store() {}

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static String load(Context c) {
        return prefs(c).getString("state", "");
    }

    static void save(Context c, String json) {
        prefs(c).edit().putString("state", json).commit();
    }

    /** Adds a Letswork event. Returns false when the same text was already queued recently. */
    static synchronized boolean addEvent(Context c, String text, long ts) {
        SharedPreferences p = prefs(c);
        String lastText = p.getString("lastText", "");
        long lastTs = p.getLong("lastTs", 0);
        if (text.equals(lastText) && Math.abs(ts - lastTs) < DUPLICATE_WINDOW_MS) return false;
        try {
            JSONArray events = new JSONArray(p.getString("events", "[]"));
            JSONObject e = new JSONObject();
            e.put("text", text);
            e.put("ts", ts);
            events.put(e);
            p.edit()
                    .putString("events", events.toString())
                    .putString("lastText", text)
                    .putLong("lastTs", ts)
                    .commit();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    /** Returns all queued events and clears the queue. */
    static synchronized String takeEvents(Context c) {
        SharedPreferences p = prefs(c);
        String events = p.getString("events", "[]");
        p.edit().putString("events", "[]").commit();
        return events;
    }
}
