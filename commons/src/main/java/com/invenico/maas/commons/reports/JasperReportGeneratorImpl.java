package com.invenico.maas.commons.reports;

import com.invenico.maas.commons.exceptions.InvalidRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.engine.fill.JRSwapFileVirtualizer;
import net.sf.jasperreports.engine.util.JRSwapFile;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.*;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;

import static java.util.Objects.nonNull;

@Slf4j
@Service
@RequiredArgsConstructor
public class JasperReportGeneratorImpl implements JasperReportGenerator {

    private final DataSource dataSource;

    @Override
    public InputStream getLogo() throws IOException {
        ClassPathResource resource = new ClassPathResource("reports/logofile.jpeg");
        return resource.getInputStream();
    }

    @Override
    public Resource generateReport(JasperReportDTO request) {

        try {
            val fileExtension = request.getReportType().getFileExtension();
            val bytes = compileReport(request);
            val tempFile = Files.createTempFile("report", fileExtension);
            try (OutputStream outputStream = new FileOutputStream(tempFile.toFile())) {
                outputStream.write(bytes);
            }
            Resource resource = new UrlResource(tempFile.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new FileNotFoundException("File not found");
            }
        } catch (IOException | JRException e) {
            log.error("#### Failed to generate report due to : {}", e.getMessage());
            throw new InvalidRequestException("Failed to report due to : " + e.getMessage());
        }
    }

    private byte[] compileReport(JasperReportDTO reportRequest) throws IOException, JRException {
        val reportName = reportRequest.getReportName();
        val parameters = reportRequest.getParameters();

        JRSwapFile swapFile = new JRSwapFile("/tmp", 1024, 100);
        JRSwapFileVirtualizer visualizer = new JRSwapFileVirtualizer(100, swapFile, true);
        parameters.put(JRParameter.REPORT_VIRTUALIZER, visualizer);

        val connection = reportRequest.getConnection();
        val jrBeanCollectionDataSource = reportRequest.getDataSource();
        val reportFormat = reportRequest.getReportType();
        ClassPathResource resource = new ClassPathResource("reports/" + reportName + ".jrxml");
        InputStream file = resource.getInputStream();
        JasperReport jasperReport = JasperCompileManager.compileReport(file);
        JasperPrint jasperPrint;
        if (nonNull(connection)) {
            jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);
        } else if (nonNull(jrBeanCollectionDataSource)) {
            jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, jrBeanCollectionDataSource);
        } else {
            throw new InvalidRequestException("Datasource should be provided");
        }
        return exportReport(jasperPrint, reportFormat);
    }

    private byte[] exportReport(JasperPrint jasperPrint, ReportType reportType) throws JRException, IOException {
        return switch (reportType) {
            case PDF -> JasperExportManager.exportReportToPdf(jasperPrint);
            case XLSX -> exportToExcel(jasperPrint);
            default -> throw new InvalidRequestException("Report format not supported");
        };
    }

    private byte[] exportToExcel(JasperPrint jasperPrint) throws JRException, IOException {
        val tempFile = File.createTempFile("report", ".xlsx");
        JRXlsxExporter exporter = new JRXlsxExporter();
        exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(tempFile));
        SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
        configuration.setRemoveEmptySpaceBetweenColumns(true);
        configuration.setRemoveEmptySpaceBetweenRows(true);
        configuration.setIgnoreCellBackground(false);
        configuration.setDetectCellType(true);
        configuration.setIgnoreCellBorder(true);
        configuration.setOnePagePerSheet(false);

        configuration.setWhitePageBackground(false); // lighter memory footprint
        configuration.setIgnoreGraphics(true);       // skip borders/lines
        configuration.setMaxRowsPerSheet(1048576);   // Excel sheet limit

        exporter.setConfiguration(configuration);
        exporter.exportReport();
        return Files.readAllBytes(tempFile.toPath());
    }

    public ResponseEntity<Resource> generate(JasperReportDTO jasperReportDTO) {
        try (Connection connection = dataSource.getConnection()) {
            jasperReportDTO.setConnection(connection);
            val resource = generateReport(jasperReportDTO);
            log.info("----> File name {}", resource.getFilename());
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(jasperReportDTO.getReportType().getMediaType()))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" +
                            jasperReportDTO.getReportName().concat(jasperReportDTO.getReportType().getFileExtension()) + "\"")
                    .body(resource);
        } catch (SQLException e) {
            throw new InvalidRequestException(e.getMessage());
        }
    }
}
