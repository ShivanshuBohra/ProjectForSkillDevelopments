package com.enterprise.order.file;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok("Uploaded bytes=" + file.getSize());
    }

    @GetMapping("/download/csv")
    public ResponseEntity<InputStreamResource> downloadCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("orderNumber,customer,total\n");
        sb.append("ORD-1001,John,120.00\n");
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(bytes));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(resource);
    }

    @GetMapping("/download/excel")
    public ResponseEntity<InputStreamResource> downloadExcel() throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("orders");
        Row h = sheet.createRow(0);
        h.createCell(0).setCellValue("orderNumber");
        h.createCell(1).setCellValue("customer");
        h.createCell(2).setCellValue("total");
        Row r = sheet.createRow(1);
        r.createCell(0).setCellValue("ORD-1001");
        r.createCell(1).setCellValue("John");
        r.createCell(2).setCellValue("120.00");

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        workbook.write(out);
        workbook.close();
        InputStreamResource resource = new InputStreamResource(new ByteArrayInputStream(out.toByteArray()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=orders.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }

    @GetMapping(value = "/stream/large", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<InputStreamResource> streamLargeFile() {
        PipedInputStream input = new PipedInputStream();
        try {
            final PipedOutputStream output = new PipedOutputStream(input);
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        for (int i = 1; i <= 50000; i++) {
                            output.write(("line-" + i + "\n").getBytes(StandardCharsets.UTF_8));
                        }
                    } catch (IOException ignored) {
                    } finally {
                        try { output.close(); } catch (IOException ignored) { }
                    }
                }
            }).start();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
        return ResponseEntity.ok().body(new InputStreamResource(input));
    }
}
