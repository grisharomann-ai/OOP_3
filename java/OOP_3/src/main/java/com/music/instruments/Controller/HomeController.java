package com.music.instruments.Controller;

import com.music.instruments.Entity.*;
import com.music.instruments.Repository.BrandRepository;
import com.music.instruments.Repository.InstrumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class HomeController {

    @Autowired
    private InstrumentRepository instrumentRepository;

    @Autowired
    private BrandRepository brandRepository;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("instruments", instrumentRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        return "index";
    }

    @GetMapping("/instruments/api")
    @ResponseBody
    public Iterable<Instrument> getApi() {
        return instrumentRepository.findAll();
    }

    // Фильтр по ID бренда через связь в Brand
    @GetMapping("/instruments/by-brand/{brandId}")
    @ResponseBody
    public List<Instrument> getInstrumentsByBrand(@PathVariable Long brandId) {
        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand == null) {
            return Collections.emptyList();
        }
        return brand.getInstruments();
    }

    @PostMapping("/instruments/api")
    @ResponseBody
    public Instrument addApi(@RequestBody Map<String, Object> data) {
        String name = (String) data.get("name");
        Integer year = (Integer) data.get("year");
        Long brandId = ((Number) data.get("brandId")).longValue();
        String type = (String) data.get("type");
        boolean isAnalog = data.containsKey("stringCount");

        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand == null) {
            throw new RuntimeException("Бренд не найден");
        }

        Instrument saved;
        if (isAnalog) {
            Integer stringCount = (Integer) data.get("stringCount");
            String tuning = (String) data.get("tuning");

            if (stringCount == null && tuning == null)
                saved = new AnalogInstrument(name, year, brand, type);
            else if (tuning == null)
                saved = new AnalogInstrument(name, year, brand, type, stringCount);
            else
                saved = new AnalogInstrument(name, year, brand, type, stringCount, tuning);
        } else {
            Boolean hasModulation = (Boolean) data.get("hasModulation");
            String filter = (String) data.get("filter");

            if (hasModulation == null && filter == null)
                saved = new DigitalInstrument(name, year, brand, type);
            else if (filter == null)
                saved = new DigitalInstrument(name, year, brand, type, hasModulation);
            else
                saved = new DigitalInstrument(name, year, brand, type, hasModulation, filter);
        }
        return instrumentRepository.save(saved);
    }

    @PutMapping("/instruments/api/{id}")
    @ResponseBody
    public Instrument updateApi(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Instrument existing = instrumentRepository.findById(id).orElse(null);
        if (existing == null) return null;

        String name = (String) data.get("name");
        Integer year = (Integer) data.get("year");
        Long brandId = ((Number) data.get("brandId")).longValue();
        String type = (String) data.get("type");
        boolean wantAnalog = data.containsKey("stringCount");

        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand == null) {
            throw new RuntimeException("Бренд не найден");
        }

        boolean isAnalogNow = existing instanceof AnalogInstrument;

        if (isAnalogNow == wantAnalog) {
            existing.setName(name);
            existing.setYear(year);
            existing.setBrand(brand);

            if (wantAnalog) {
                AnalogInstrument analog = (AnalogInstrument) existing;
                analog.setType(type);
                analog.setStringCount((Integer) data.get("stringCount"));
                analog.setTuning((String) data.get("tuning"));
            } else {
                DigitalInstrument digital = (DigitalInstrument) existing;
                digital.setType(type);
                digital.setHasModulation((Boolean) data.get("hasModulation"));
                digital.setFilter((String) data.get("filter"));
            }
            return instrumentRepository.save(existing);
        } else {
            instrumentRepository.deleteById(id);
            if (wantAnalog) {
                AnalogInstrument analog = new AnalogInstrument(name, year, brand, type,
                        (Integer) data.get("stringCount"), (String) data.get("tuning"));
                return instrumentRepository.save(analog);
            } else {
                DigitalInstrument digital = new DigitalInstrument(name, year, brand, type,
                        (Boolean) data.get("hasModulation"), (String) data.get("filter"));
                return instrumentRepository.save(digital);
            }
        }
    }

    @DeleteMapping("/instruments/api/{id}")
    @ResponseBody
    public void deleteApi(@PathVariable Long id) {
        instrumentRepository.deleteById(id);
    }

    @GetMapping("/instrument/data/{id}")
    @ResponseBody
    public Instrument getInstrumentData(@PathVariable Long id) {
        return instrumentRepository.findById(id).orElse(null);
    }

    @GetMapping("/instrument/play/{id}")
    @ResponseBody
    public String playSound(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        return instrument.playSound();
    }

    @GetMapping("/instrument/description/{id}")
    @ResponseBody
    public String getDescription(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        return instrument.getSoundDescription();
    }

    @GetMapping("/instrument/tune-base/{id}")
    @ResponseBody
    public String tuneBase(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        String result = instrument.tune();
        instrumentRepository.save(instrument);
        return result;
    }

    @GetMapping("/instrument/print-info/{id}")
    @ResponseBody
    public String printInfo(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        return instrument.printInfo();
    }

    @GetMapping("/instrument/tune/{id}")
    @ResponseBody
    public String tuneInstrument(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        if (instrument instanceof AnalogInstrument analog) {
            String result = analog.detuneInstrument();
            instrumentRepository.save(analog);
            return result;
        }
        return "Это действие только для аналоговых";
    }

    @GetMapping("/instrument/clean/{id}")
    @ResponseBody
    public String cleanInstrument(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        if (instrument instanceof AnalogInstrument analog) {
            return analog.cleanInstrument();
        }
        return "Это действие только для аналоговых";
    }

    @GetMapping("/instrument/update-software/{id}")
    @ResponseBody
    public String updateSoftware(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        if (instrument instanceof DigitalInstrument digital) {
            return digital.updateSoftware();
        }
        return "Это действие только для цифровых";
    }

    @GetMapping("/instrument/save-preset/{id}")
    @ResponseBody
    public String savePreset(@PathVariable Long id) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return "Инструмент не найден";
        if (instrument instanceof DigitalInstrument digital) {
            return digital.savePreset();
        }
        return "Это действие только для цифровых";
    }
}