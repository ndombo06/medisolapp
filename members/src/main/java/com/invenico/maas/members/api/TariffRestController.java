package com.invenico.maas.members.api;

import com.invenico.maas.commons.GenericResponse;
import com.invenico.maas.members.dto.request.CreateTariffRequest;
import com.invenico.maas.members.model.Tariff;
import com.invenico.maas.members.service.TariffsService;
import java.util.Collection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/v1/tariffs")
public class TariffRestController {

    private final TariffsService tariffsService;

    public TariffRestController(TariffsService tariffsService) {
        this.tariffsService = tariffsService;
    }

    @PostMapping
    public Tariff createTariff(@RequestBody CreateTariffRequest request) {
        return tariffsService.createTariff(request);
    }

    @PutMapping("/{tariffId}")
    public Tariff updateTariff(@RequestBody CreateTariffRequest request,
                               @PathVariable long tariffId) {
        request.setId(tariffId);
        return tariffsService.updateTariff(request);
    }

    @DeleteMapping("/{tariffId}")
    public GenericResponse deleteTariff(@PathVariable long tariffId) {
        tariffsService.delete(tariffId);
        return new GenericResponse("Tariff successfully deleted");
    }

    @GetMapping("/{tariffId}")
    public Tariff getTariffById(@PathVariable long tariffId) {
        return tariffsService.findById(tariffId);
    }

    @GetMapping("/all")
    public Collection<Tariff> getAllTariffs() {
        return tariffsService.findAll();
    }

    @GetMapping("/{page}/{size}")
    public Page<Tariff> getTariffs(@PathVariable int page,
                                   @PathVariable int size,
                                   @RequestParam(required = false) String search) {
        return tariffsService.findAll(PageRequest.of(page, size), search);
    }

    @PostMapping("/import")
    public GenericResponse importTariffs(@RequestParam("file") MultipartFile file,
                                         @RequestParam Long benefitId) {
        tariffsService.importTariffs(file, benefitId);
        return new GenericResponse("Tariffs successfully loaded");
    }
}
