package com.music.instruments.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "digital_instruments")
@PrimaryKeyJoinColumn(name = "instrument_id")
@DiscriminatorValue("DIGITAL")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class DigitalInstrument extends Instrument {
    @Column(name = "type")
    private String type;

    @Column(name = "has_modulation")
    private Boolean hasModulation;

    @Column(name = "filter")
    private String filter;

    public DigitalInstrument(String name, Integer year, Brand brand, String type) {
        super(null, name, year, brand, "Стандартный");
        this.type = type;
        this.hasModulation = false;
        this.filter = "Нет";
    }

    public DigitalInstrument(String name, Integer year, Brand brand, String type, Boolean hasModulation) {
        super(null, name, year, brand, "Стандартный");
        this.type = type;
        this.hasModulation = hasModulation;
        this.filter = "Нет";
    }

    public DigitalInstrument(String name, Integer year, Brand brand, String type, Boolean hasModulation, String filter) {
        super(null, name, year, brand, "Стандартный");
        this.type = type;
        this.hasModulation = hasModulation;
        this.filter = filter;
    }

    @Override
    public String playSound() {
        String sound = getName() + ": играет цифровой звук";
        if (hasModulation) sound += " с модуляцией";
        if (filter != null && !filter.equals("Нет")) sound += " (фильтр " + filter + ")";
        return sound;
    }

    @Override
    public String getSoundDescription() {
        return "Цифровой " + getName() + ": чистый звук" + (hasModulation ? " с модуляцией" : "") + ", фильтр: " + filter;
    }

    @Override
    public String getTypeName() {
        return "Цифровой";
    }

    @Override
    public String getExtraInfo() {
        return "Тип: " + type + " | Модуляция: " + (hasModulation ? "есть" : "нет") + " | Фильтр: " + filter;
    }

    public String updateSoftware() {
        return getName() + " обновлён до последней версии";
    }

    public String savePreset() {
        return "Пресет " + getName() + " сохранён";
    }
}