package com.msa.offlineqa;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeMap;

/** Local, manually annotated recording review. No game input or live recognition. */
public final class ReviewLedger {
    public static final int LIMIT=500;
    private final TreeMap<Long,Entry> entries=new TreeMap<>();
    public static final class Entry {
        public final long millis;
        public final String observed, truth;
        Entry(long millis,String observed,String truth) { this.millis=millis;this.observed=observed;this.truth=truth; }
        public String status() {
            if(truth.isEmpty()) return "UNANNOTATED";
            if(observed.isEmpty()) return "UNKNOWN";
            return observed.equals(truth)?"CORRECT":"INCORRECT";
        }
    }
    public void add(long millis,String observed,String truth) {
        if(millis<0||observed==null||truth==null||entries.containsKey(millis)||entries.size()>=LIMIT)
            throw new IllegalArgumentException("Timestamp invalid, duplicate, or record limit reached");
        observed=observed.trim();truth=truth.trim();
        if(observed.length()>160||truth.length()>160) throw new IllegalArgumentException("Label too long");
        entries.put(millis,new Entry(millis,observed,truth));
    }
    public List<Entry> snapshot() { return Collections.unmodifiableList(new ArrayList<>(entries.values())); }
    public int count(String status) { int total=0; for(Entry e:entries.values())if(e.status().equals(status))total++;return total; }
    public String summary() {
        int correct=count("CORRECT"),wrong=count("INCORRECT"),unknown=count("UNKNOWN"),unannotated=count("UNANNOTATED");
        int checked=correct+wrong, annotated=checked+unknown;
        String accuracy=checked==0?"N/A":String.format(java.util.Locale.ROOT,"%.1f%%",100.0*correct/checked);
        String coverage=annotated==0?"N/A":String.format(java.util.Locale.ROOT,"%.1f%%",100.0*checked/annotated);
        return "Sampel: "+entries.size()+" | Betul: "+correct+" | Salah: "+wrong+"\nUnknown: "+unknown+" | Tiada label sebenar: "+unannotated+"\nKetepatan bacaan: "+accuracy+" | Liputan: "+coverage;
    }
}
