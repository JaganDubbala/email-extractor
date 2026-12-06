package com.jagan.emailextractor;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/extract")
public class ExtractorController {

    private static final int MAX_FILES = 10;

    private final ExtractorService service;
    private final FileTextReader reader;
    private final ExportService exporter;

    public ExtractorController(ExtractorService service, FileTextReader reader,
                               ExportService exporter) {
        this.service = service;
        this.reader = reader;
        this.exporter = exporter;
    }

    @PostMapping
    public ExtractResult extract(@Valid @RequestBody ExtractInput input) {
        return service.extract(input);
    }

    @PostMapping("/files")
    public ExtractResult extractFiles(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "sourceName", required = false) String sourceName)
            throws IOException {

        if (files.isEmpty() || files.get(0).isEmpty()) {
            throw new IllegalArgumentException("Please choose at least one file.");
        }
        if (files.size() > MAX_FILES) {
            throw new IllegalArgumentException("You can upload at most " + MAX_FILES + " files at once.");
        }

        StringBuilder all = new StringBuilder();
        for (MultipartFile f : files) {
            try {
                all.append(reader.read(f)).append("\n");
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(f.getOriginalFilename() + ": " + e.getMessage());
            }
        }

        String name = (sourceName == null || sourceName.isBlank())
                ? "Batch of " + files.size() + " file(s)" : sourceName.trim();
        return service.extract(new ExtractInput(name, all.toString()));
    }

    @GetMapping("/{id}")
    public ExtractResult get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(@PathVariable Long id,
            @RequestParam(defaultValue = "csv") String format) throws IOException {

        ExtractResult r = service.get(id);
        byte[] data;
        String type;
        String ext = format.toLowerCase();

        switch (ext) {
            case "txt" -> { data = exporter.toTxt(r); type = "text/plain"; }
            case "csv" -> { data = exporter.toCsv(r); type = "text/csv"; }
            case "docx" -> { data = exporter.toDocx(r);
                type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"; }
            case "pdf" -> { data = exporter.toPdf(r); type = "application/pdf"; }
            default -> throw new IllegalArgumentException("Unsupported format. Use csv, txt, docx or pdf.");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"emails-" + id + "." + ext + "\"")
                .contentType(MediaType.parseMediaType(type))
                .body(data);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}