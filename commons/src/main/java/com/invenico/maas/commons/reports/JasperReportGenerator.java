package com.invenico.maas.commons.reports;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.InputStream;

public interface JasperReportGenerator {

    Resource generateReport(JasperReportDTO reportRequest);

    InputStream getLogo() throws IOException;

    ResponseEntity<Resource> generate(JasperReportDTO jasperReportDTO);
}
