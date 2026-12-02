package com.dyad.saucedemo.utils;

import com.dyad.saucedemo.models.OrderSummary;
import com.dyad.saucedemo.models.Product;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Builds the proof of purchase PDF. The demo store offers no invoice download,
 * so the invoice is generated from the order exactly as the checkout page showed it.
 */
public final class InvoicePdfGenerator {

    public static final String BILL_AMOUNT_LABEL = "Bill Amount:";

    private static final Logger LOG = LogManager.getLogger(InvoicePdfGenerator.class);
    private static final DateTimeFormatter FILE_TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final DateTimeFormatter DISPLAY_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final float MARGIN = 50f;
    private static final float LINE_HEIGHT = 20f;
    private static final float FONT_SIZE = 12f;

    private InvoicePdfGenerator() {
    }

    public static Path generate(OrderSummary order, Path outputDirectory) {
        LocalDateTime now = LocalDateTime.now();
        Path invoiceFile = outputDirectory.resolve("invoice-" + now.format(FILE_TIMESTAMP) + ".pdf");
        try {
            Files.createDirectories(outputDirectory);
            writePdf(invoiceLines(order, now), invoiceFile);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to generate invoice PDF at " + invoiceFile, e);
        }
        LOG.info("Invoice PDF generated: {}", invoiceFile.toAbsolutePath());
        return invoiceFile;
    }

    private static List<String> invoiceLines(OrderSummary order, LocalDateTime orderTime) {
        List<String> lines = new ArrayList<>();
        lines.add("Sauce Demo - Proof of Purchase");
        lines.add("Order date: " + orderTime.format(DISPLAY_TIMESTAMP));
        lines.add("");
        lines.add("Items purchased:");
        for (Product product : order.products()) {
            lines.add(product.name() + " - $" + product.price());
        }
        lines.add("");
        lines.add("Item total: $" + order.itemTotal());
        lines.add("Tax: $" + order.tax());
        lines.add(BILL_AMOUNT_LABEL + " $" + order.total());
        return lines;
    }

    private static void writePdf(List<String> lines, Path file) throws IOException {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            float startY = page.getMediaBox().getHeight() - MARGIN;
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), FONT_SIZE);
                content.setLeading(LINE_HEIGHT);
                content.beginText();
                content.newLineAtOffset(MARGIN, startY);
                for (String line : lines) {
                    content.showText(line);
                    content.newLine();
                }
                content.endText();
            }
            document.save(file.toFile());
        }
    }
}
