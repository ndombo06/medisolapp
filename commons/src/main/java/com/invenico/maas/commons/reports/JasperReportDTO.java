package com.invenico.maas.commons.reports;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.sql.Connection;
import java.util.Map;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JasperReportDTO {

    private String reportName;

    private Map<String, Object> parameters;

    private ReportType reportType;

    private Connection connection;

    private JRBeanCollectionDataSource dataSource;
}
