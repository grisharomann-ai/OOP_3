package com.music.instruments.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "analog_instruments")
@PrimaryKeyJoinColumn(name = "instrument_id")
@DiscriminatorValue("ANALOG")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AnalogInstrument extends Instrument {
    @Column(name = "type")
    private String type;

    @Column(name = "string_count")
    private Integer stringCount;

    public AnalogInstrument(String name, Integer year, Brand brand, String type) {
        super(null, name, year, brand, "Стандартный");
        this.type = type;
        this.stringCount = 0;
    }

    public AnalogInstrument(String name, Integer year, Brand brand, String type, Integer stringCount) {
        super(null, name, year, brand, "Стандартный");
        this.type = type;
        this.stringCount = stringCount;
    }

    public AnalogInstrument(String name, Integer year, Brand brand, String type, Integer stringCount, String tuning) {
        super(null, name, year, brand, tuning);
        this.type = type;
        this.stringCount = stringCount;
    }

    @Override
    public String playSound() {
        if (type == null) return getName() + ": *НЕИЗВЕСТНЫЙ ЗВУК* (аналоговый)";
        switch (type) {
            case "струнный": return getName() + ": *ЗВУК СТРУН* (аналоговый)";
            case "клавишный": return getName() + ": *ЗВУК ПИАНИНО* (аналоговый)";
            case "духовой": return getName() + ": *ЗВУК ТРУБЫ* (аналоговый)";
            case "ударный": return getName() + ": *ЗВУК БАРАБАНА* (аналоговый)";
            default: return getName() + ": *НЕИЗВЕСТНЫЙ ЗВУК* (аналоговый)";
        }
    }

    @Override
    public String getSoundDescription() {
        String soundType = (type != null && type.equals("струнный")) ? "тёплый" : "яркий";
        return "Аналоговый " + getName() + ": звук " + soundType + ", строй " + getTuning();
    }

    @Override
    public String getTypeName() {
        return "Аналоговый";
    }

    @Override
    public String getExtraInfo() {
        return "Тип: " + type + " | Струн/клавиш: " + stringCount + " | Строй: " + getTuning();
    }

    public String detuneInstrument() {
        setTuning("Расстроен");
        return getName() + " расстроен (специально)";
    }

    public String cleanInstrument() {
        return getName() + " очищен";
    }
}