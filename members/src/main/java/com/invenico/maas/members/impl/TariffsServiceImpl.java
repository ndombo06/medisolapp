package com.invenico.maas.members.impl;

import com.invenico.maas.commons.ObjectMap;
import com.invenico.maas.commons.exceptions.InvalidArgumentException;
import com.invenico.maas.commons.exceptions.RecordNotFoundException;
import com.invenico.maas.commons.service.ReadBaseServiceImpl;
import com.invenico.maas.members.dto.request.CreateTariffRequest;
import com.invenico.maas.members.model.Tariff;
import com.invenico.maas.members.repository.TariffRepository;
import com.invenico.maas.members.service.BenefitService;
import com.invenico.maas.members.service.TariffsService;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.function.Function;

import static com.invenico.maas.commons.BeanValidator.validate;
import static java.util.Objects.isNull;

@Slf4j
@Service
public class TariffsServiceImpl extends ReadBaseServiceImpl<Tariff> implements TariffsService {

    private final TariffRepository tariffRepository;

    private final BenefitService benefitService;
    private static final String SEPARATOR_CHARACTER = ",";

    public TariffsServiceImpl(TariffRepository tariffRepository, BenefitService benefitService) {
        super(tariffRepository);
        this.tariffRepository = tariffRepository;
        this.benefitService = benefitService;
    }

    @Override
    public Tariff createTariff(CreateTariffRequest request) {
        validate(request);

        val benefit = benefitService.findById(request.getBenefitId());

        val tariff = ObjectMap.mapToEntity(request, Tariff.class);
        tariff.setBenefit(benefit);

        return tariffRepository.save(tariff);
    }

    @Override
    public Tariff updateTariff(CreateTariffRequest request) {

        validate(request);

        val tariff = findById(request.getId());

        val benefit = benefitService.findById(request.getBenefitId());

        ObjectMap.updateEntity(tariff, request);
        tariff.setBenefit(benefit);

        return tariffRepository.save(tariff);
    }

    @Override
    public void importTariffs(MultipartFile file, Long benefitId) {
        log.info("Processing tariff file {}", file.getName());

        val benefit = benefitService.findById(benefitId);

        try (final BufferedReader br = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            val tariffsFileRecords = br.lines()
                    .skip(1)
                    .map(mapToTariff)
                    .peek(tariff -> tariff.setBenefit(benefit))
                    .toList();

            tariffRepository.saveAll(tariffsFileRecords);

        } catch (IOException e) {
            log.error("Failed to upload tariff batch file ", e);
            throw new InvalidArgumentException("Failed to upload tariff batch file");
        }
    }

    @Override
    public Tariff findByTariffCode(String tariffNo) {
        return tariffRepository.findByTariffNo(tariffNo)
                .orElseThrow(() -> new RecordNotFoundException("Tariff code " + tariffNo + " does not exist. " +
                        "Please contact the system administrator so that this code can be added to the system."));
    }

    private final Function<String, Tariff> mapToTariff = (line) -> {
        log.info("Mapping line {}", line);
        val data = line.split(SEPARATOR_CHARACTER);

        val EXPECTED_NUMBER_OF_COLUMNS = 3;
        if (data.length != EXPECTED_NUMBER_OF_COLUMNS) {
            throw new InvalidArgumentException("File uploaded does not have the expected columns");
        }

        val tariffCode = data[0];
        val description = data[1];
        val fee = data[2];

        BigDecimal tariffFee;
        try {
            tariffFee = new BigDecimal(fee);
        } catch (Exception e) {
            throw new InvalidArgumentException("Invalid tariff fee for tariff code: " + tariffCode);
        }

        if (isNull(tariffCode) || tariffCode.isBlank()) {
            throw new InvalidArgumentException("Invalid tariff code for this record : " + line);
        }

        Tariff tariff = new Tariff();
        tariff.setTariffNo(tariffCode);
        tariff.setDescription(description);
        tariff.setFees(tariffFee);

        return tariff;
    };
}
