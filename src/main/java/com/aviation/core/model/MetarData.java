package com.aviation.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds all parsed data fields from a single METAR observation string.
 * All fields use wrapper types and can be null if missing from the raw METAR.
 * Missing fields never cause exceptions — partial data is returned instead.
 */
public class MetarData {

    /** Original raw METAR string */
    private String rawMetar;

    /** 4-letter ICAO airport identifier (e.g., "KJFK", "KATL") */
    private String icaoCode;

    /** Raw observation timestamp from the METAR (e.g., "021852Z") */
    private String timestamp;

    /** Wind direction in degrees (000-360). Null for calm or VRB wind. */
    private Integer windDirection;

    /** Wind speed in knots. 0 for calm wind (00000KT). */
    private Integer windSpeedKt;

    /** Wind gust in knots. Null if no gust reported. */
    private Integer gustSpeedKt;

    /** True if wind direction is variable (reported as "VRB"). */
    private boolean isVariableWind;

    /** True if wind is calm (reported as "00000KT"). */
    private boolean isCalm;

    /** Horizontal visibility in statute miles (e.g., 10.0, 0.5 for 1/2SM, 1.5 for 1 1/2SM). */
    private Double visibilitySm;

    /** Cloud layers observed, from lowest to highest. Never null (empty list if clear). */
    private List<CloudLayer> cloudLayers = new ArrayList<>();

    /** True if skies are clear (reported as "CLR" or "SKC"). */
    private boolean isClearSky;

    /** Temperature in degrees Celsius. Negative values handled (from 'M' prefix). */
    private Integer tempC;

    /** Dew point in degrees Celsius. Negative values handled (from 'M' prefix). */
    private Integer dewpointC;

    /** Altimeter setting in inches of mercury (e.g., 30.09 from "A3009"). */
    private Double altimeterInHg;

    public MetarData() {
    }

    public String getRawMetar() {
        return rawMetar;
    }

    public void setRawMetar(String rawMetar) {
        this.rawMetar = rawMetar;
    }

    public String getIcaoCode() {
        return icaoCode;
    }

    public void setIcaoCode(String icaoCode) {
        this.icaoCode = icaoCode;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public Integer getWindDirection() {
        return windDirection;
    }

    public void setWindDirection(Integer windDirection) {
        this.windDirection = windDirection;
    }

    public Integer getWindSpeedKt() {
        return windSpeedKt;
    }

    public void setWindSpeedKt(Integer windSpeedKt) {
        this.windSpeedKt = windSpeedKt;
    }

    public Integer getGustSpeedKt() {
        return gustSpeedKt;
    }

    public void setGustSpeedKt(Integer gustSpeedKt) {
        this.gustSpeedKt = gustSpeedKt;
    }

    public boolean isVariableWind() {
        return isVariableWind;
    }

    public void setVariableWind(boolean variableWind) {
        isVariableWind = variableWind;
    }

    public boolean isCalm() {
        return isCalm;
    }

    public void setCalm(boolean calm) {
        isCalm = calm;
    }

    public Double getVisibilitySm() {
        return visibilitySm;
    }

    public void setVisibilitySm(Double visibilitySm) {
        this.visibilitySm = visibilitySm;
    }

    public List<CloudLayer> getCloudLayers() {
        return cloudLayers;
    }

    public void setCloudLayers(List<CloudLayer> cloudLayers) {
        this.cloudLayers = cloudLayers != null ? cloudLayers : new ArrayList<>();
    }

    public void addCloudLayer(CloudLayer layer) {
        if (layer != null) {
            this.cloudLayers.add(layer);
        }
    }

    public boolean isClearSky() {
        return isClearSky;
    }

    public void setClearSky(boolean clearSky) {
        isClearSky = clearSky;
    }

    public Integer getTempC() {
        return tempC;
    }

    public void setTempC(Integer tempC) {
        this.tempC = tempC;
    }

    public Integer getDewpointC() {
        return dewpointC;
    }

    public void setDewpointC(Integer dewpointC) {
        this.dewpointC = dewpointC;
    }

    public Double getAltimeterInHg() {
        return altimeterInHg;
    }

    public void setAltimeterInHg(Double altimeterInHg) {
        this.altimeterInHg = altimeterInHg;
    }

    @Override
    public String toString() {
        return "MetarData{" +
                "icaoCode='" + icaoCode + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", wind=" + (isCalm ? "CALM" : (isVariableWind ? "VRB" : windDirection + "°")) +
                "@" + windSpeedKt + "kt" + (gustSpeedKt != null ? "G" + gustSpeedKt + "kt" : "") +
                ", visibility=" + visibilitySm + "SM" +
                ", clouds=" + cloudLayers +
                ", temp=" + tempC + "°C, dewpoint=" + dewpointC + "°C" +
                ", altimeter=" + altimeterInHg + " inHg" +
                '}';
    }
}
