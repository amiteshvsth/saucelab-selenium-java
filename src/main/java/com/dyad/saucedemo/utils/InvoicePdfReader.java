package com.dyad.saucedemo.utils;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

/**
 * Reads a generated invoice back from disk so tests assert on the actual file content.
 */
public final class InvoicePdfReader {

    private InvoicePdfReader() {
    }

    public static String readText(Path pdfFile) {
        try (PDDocument document = Loader.loadPDF(pdfFile.toFile())) {
            return new PDFTextStripper().getText(document);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read PDF " + pdfFile, e);
        }
    }

    public static BigDecimal readBillAmount(String pdfText) {
        return pdfText.lines()
                .map(String::trim)
                .filter(line -> line.startsWith(InvoicePdfGenerator.BILL_AMOUNT_LABEL))
                .map(PriceParser::parse)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No '" + InvoicePdfGenerator.BILL_AMOUNT_LABEL + "' line found in the PDF"));
    }
}
