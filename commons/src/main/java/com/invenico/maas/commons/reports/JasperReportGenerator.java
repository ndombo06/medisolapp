package com.invenico.maas.commons.reports;

import java.io.IOException;
import java.io.InputStream;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;

public interface JasperReportGenerator {

    Resource generateReport(JasperReportDTO reportRequest);

    InputStream getLogo() throws IOException;

    ResponseEntity<Resource> generate(JasperReportDTO jasperReportDTO);
}
