package com.invenico.maas.commons.reports;

import lombok.Getter;


@Getter
public enum ReportType {

    CSV(".csv", "text/csv"),
    XLSX(".xlsx", "application/vnd.ms-excel"),
    PDF(".pdf", "application/pdf");

    private final String fileExtension;

    private final String mediaType;

    ReportType(String fileExtension, String mediaType) {
        this.fileExtension = fileExtension;
        this.mediaType = mediaType;
    }

    public String getFileExtension() {
        return fileExtension;
    }
}
