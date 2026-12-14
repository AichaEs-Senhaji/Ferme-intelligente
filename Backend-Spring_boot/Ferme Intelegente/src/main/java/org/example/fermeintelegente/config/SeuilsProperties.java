package org.example.fermeintelegente.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ferme.seuils")
public class SeuilsProperties {

    private double temperatureMax = 200.0;
    private double humiditeMin = 0.0;
    private double luminositeMin = 200.0;
    private double sonMax = 80.0;

    public double getTemperatureMax() {
        return temperatureMax;
    }

    public void setTemperatureMax(double temperatureMax) {
        this.temperatureMax = temperatureMax;
    }

    public double getHumiditeMin() {
        return humiditeMin;
    }

    public void setHumiditeMin(double humiditeMin) {
        this.humiditeMin = humiditeMin;
    }

    public double getLuminositeMin() {
        return luminositeMin;
    }

    public void setLuminositeMin(double luminositeMin) {
        this.luminositeMin = luminositeMin;
    }

    public double getSonMax() {
        return sonMax;
    }

    public void setSonMax(double sonMax) {
        this.sonMax = sonMax;
    }
}