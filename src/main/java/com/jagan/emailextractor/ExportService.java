package com.jagan.emailextractor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.stereotype.Component;

@Component
public class ExportService {

    public byte[] toTxt(ExtractResult r) {
        return String.join("\n", r.emails()).getBytes(StandardCharsets.UTF_8);
    }

    public byte[] toCsv(ExtractResult r) {
        StringBuilder sb = new StringBuilder("No,Email\n");
        int n = 1;
        for (String e : r.emails()) {
            sb.append(n++).append(',').append(e).append('\n');
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] toDocx(ExtractResult r) throws IOException {
        try (XWPFDocument doc = new XWPFDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            XWPFParagraph title = doc.createParagraph();
            XWPFRun t = title.createRun();
            t.setBold(true);
            t.setFontSize(16);
            t.setText("Extracted emails (" + r.emails().size() + ")");

            XWPFParagraph src = doc.createParagraph();
            src.createRun().setText("Source: " + r.sourceName());

            int n = 1;
            for (String e : r.emails()) {
                doc.createParagraph().createRun().setText((n++) + ". " + e);
            }
            doc.write(out);
            return out.toByteArray();
        }
    }

    public byte[] toPdf(ExtractResult r) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("Extracted emails (" + r.emails().size() + ")");
        lines.add("Source: " + r.sourceName());
        lines.add("");
        int n = 1;
        for (String e : r.emails()) {
            lines.add((n++) + ". " + e);
        }

        try (PDDocument doc = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            int perPage = 45;
            int i = 0;
            do {
                PDPage page = new PDPage(PDRectangle.A4);
                doc.addPage(page);
                try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                    cs.beginText();
                    cs.setFont(font, 12);
                    cs.setLeading(16);
                    cs.newLineAtOffset(50, 780);
                    for (int k = 0; k < perPage && i < lines.size(); k++, i++) {
                        cs.showText(ascii(lines.get(i)));
                        cs.newLine();
                    }
                    cs.endText();
                }
            } while (i < lines.size());

            doc.save(out);
            return out.toByteArray();
        }
    }

    // The built-in PDF font only supports basic characters, so replace the rest.
    private String ascii(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            sb.append(c >= 32 && c <= 126 ? c : '?');
        }
        return sb.toString();
    }
}