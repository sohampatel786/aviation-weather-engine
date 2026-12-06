package com.aviation.core.model;

import java.util.Objects;

/**
 * Represents a single cloud layer extracted from a METAR observation.
 * Example: "SCT060" -> coverage="SCT", baseAglFt=6000
 */
public class CloudLayer {

    /** Coverage code: FEW (1-2 octas), SCT (3-4 octas), BKN (5-7 octas), OVC (8 octas), CLR/SKC (clear) */
    private String coverage;

    /** Base altitude in feet above ground level (AGL). Null for clear sky (CLR/SKC). */
    private Integer baseAglFt;

    /** Optional convective suffix: "CB" (Cumulonimbus) or "TCU" (Towering Cumulus), or null */
    private String significantCloud;

    public CloudLayer() {
    }

    public CloudLayer(String coverage, Integer baseAglFt) {
        this.coverage = coverage;
        this.baseAglFt = baseAglFt;
    }

    public CloudLayer(String coverage, Integer baseAglFt, String significantCloud) {
        this.coverage = coverage;
        this.baseAglFt = baseAglFt;
        this.significantCloud = significantCloud;
    }

    public String getCoverage() {
        return coverage;
    }

    public void setCoverage(String coverage) {
        this.coverage = coverage;
    }

    public Integer getBaseAglFt() {
        return baseAglFt;
    }

    public void setBaseAglFt(Integer baseAglFt) {
        this.baseAglFt = baseAglFt;
    }

    public String getSignificantCloud() {
        return significantCloud;
    }

    public void setSignificantCloud(String significantCloud) {
        this.significantCloud = significantCloud;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CloudLayer that = (CloudLayer) o;
        return Objects.equals(coverage, that.coverage) &&
                Objects.equals(baseAglFt, that.baseAglFt) &&
                Objects.equals(significantCloud, that.significantCloud);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coverage, baseAglFt, significantCloud);
    }

    @Override
    public String toString() {
        return "CloudLayer{" +
                "coverage='" + coverage + '\'' +
                ", baseAglFt=" + baseAglFt +
                (significantCloud != null ? ", significantCloud='" + significantCloud + '\'' : "") +
                '}';
    }
}
