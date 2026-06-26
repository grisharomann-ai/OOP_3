package com.music.instruments.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "instrument_type")
@Table(name = "instruments")
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class Instrument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private Integer year;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    @JsonIgnoreProperties("instruments")
    private Brand brand;

    @Column(name = "tuning")
    private String tuning = "Стандартный";

    public abstract String playSound();
    public abstract String getSoundDescription();
    public abstract String getTypeName();
    public abstract String getExtraInfo();

    public String tune() {
        this.tuning = "Настроен";
        return getName() + " настроен (базовый метод)";
    }

    public String printInfo() {
        return getName() + " (" + (brand != null ? brand.getName() : "нет бренда") + ", " + year + ")";
    }

    public String DisplayBaseInfo() {
        return "Название: " + name + ", Бренд: " + (brand != null ? brand.getName() : "нет") + ", Год: " + year;
    }
}