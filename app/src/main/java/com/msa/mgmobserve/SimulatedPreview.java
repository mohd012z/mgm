package com.msa.mgmobserve;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;

/** Offline preview; observations trigger refresh but supply no values or seed. */
public final class SimulatedPreview {
    private final Random random;
    private final Random auditRandom=new Random();
    private final Map<Integer, Long> auditSeeds = new HashMap<>();
    private final Map<Integer, String> lines = new HashMap<>();
    private final Map<Integer, Integer> totals = new HashMap<>();
    private final Map<Integer, Integer> faces = new HashMap<>();
    private boolean enabled;
    private String lastComparison = "";
    private final Map<Integer,String> verdicts = new HashMap<>();

    public SimulatedPreview(Random random) {
        this.random = Objects.requireNonNull(random);
    }
    public void setEnabled(boolean value) {
        enabled = value;
        if (!enabled) { lines.clear(); totals.clear(); faces.clear(); auditSeeds.clear(); verdicts.clear(); lastComparison=""; }
    }
    public boolean isEnabled() { return enabled; }
    public boolean hasSamples() { return !lines.isEmpty(); }
    public boolean onReadyHud(boolean ready) {
        if (!ready || !enabled || hasSamples()) return false;
        sample();
        return true;
    }
    public void afterCorrectedRoll(){lastComparison="";afterObservedRoll();}
    public void afterObservedRoll() {
        if (!enabled) return;
        sample();
    }
    public SimulationAudit.Batch afterConfirmedRoll(int left,int right,int multiplier,boolean sampleWasVisible){
        if(!enabled || left<1 || left>6 || right<1 || right>6 || !Recognition.validMultiplier(multiplier)) return null;
        final Integer expected=sampleWasVisible?faces.get(multiplier):null;
        final Long seed=sampleWasVisible?auditSeeds.get(multiplier):null;
        if(expected==null){lastComparison="";verdicts.remove(multiplier);}
        else{
            final int expectedLeft=expected/10,expectedRight=expected%10;
            final String verdict=left==expectedLeft&&right==expectedRight?"HIT DADU":
                left+right==expectedLeft+expectedRight?"HIT JUMLAH":"MISS";
            verdicts.put(multiplier,verdict.equals("HIT DADU")?"Tepat":verdict.equals("HIT JUMLAH")?"Jumlah sama":"Tersasar");
            lastComparison=verdict+" ×"+multiplier+" · Semak "+expectedLeft+"+"+expectedRight+
                    " / sebenar "+left+"+"+right;
        }
        sample();
        return seed==null?null:new SimulationAudit.Batch(seed,multiplier,left,right,expected==null?0:expected);
    }
    public SimulationAudit.Snapshot auditSnapshot(){return enabled&&!auditSeeds.isEmpty()?new SimulationAudit.Snapshot(auditSeeds):null;}
    public boolean lastExact(){return lastComparison.startsWith("HIT DADU "); }
    public String referenceKeyFor(int multiplier){
        Integer pair=faces.get(multiplier);
        return pair==null?null:SimulationAudit.referenceKey(multiplier,pair/10,pair%10);
    }
    public String lastComparison(){return lastComparison;}
    public Integer referenceTile(int level,int anchor){
        Integer pair=faces.get(level);
        return pair==null||anchor<0||anchor>=40?null:LandingTile.advance(anchor,pair/10,pair%10,40);
    }
    private void sample() {
        for (int level : RollGrid.observedLevels()) {
            int left = 1 + random.nextInt(6);
            int right = 1 + random.nextInt(6);
            lines.put(level, left + "+" + right);
            totals.put(level, left + right);
            faces.put(level, left*10+right);
            auditSeeds.put(level, auditRandom.nextLong());
        }
    }
    String dashboardCard(int multiplier, int anchor, boolean pending, boolean estimated) {
        return MultiplierCardText.render(multiplier, diceFacesFor(multiplier),
                referenceTile(multiplier, pending || estimated ? -1 : anchor), verdictFor(multiplier));
    }
    public String diceFacesFor(int level) {
        Integer pair=faces.get(level);
        return pair==null?"—":(pair/10)+" × "+(pair%10);
    }
    public String lineFor(int level) {
        return lines.getOrDefault(level, "");
    }
    public int totalFor(int level) { return totals.getOrDefault(level, 0); }
    public String verdictFor(int multiplier){return verdicts.getOrDefault(multiplier,"");}
    public void clearVerdict(int multiplier){verdicts.remove(multiplier);}
    public String title() {
        if (!enabled) return "Dadu direkod";
        return lines.isEmpty()
                ? "Next Roll · Simulasi\nMenunggu GO sedia"
                : "Next Roll · Simulasi";
    }
}
