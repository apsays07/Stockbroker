package com.riseup.report.generator.pdf;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import java.awt.Color;

public class PageFooterEventHandler extends PdfPageEventHelper {

    private final String watermarkText;

    public PageFooterEventHandler(String watermarkText) {
        this.watermarkText = watermarkText;
    }

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        // Add Watermark
        PdfContentByte canvas = writer.getDirectContentUnder();
        Font watermarkFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 42, Color.LIGHT_GRAY);
        Phrase watermark = new Phrase(watermarkText, watermarkFont);
        ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER, watermark, 297, 420, 45);

        // Add Page Footer Numbering
        PdfContentByte footerCanvas = writer.getDirectContent();
        Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY);
        Phrase footer = new Phrase("Page " + writer.getPageNumber() + " | RiseUp Financial Services", footerFont);
        ColumnText.showTextAligned(footerCanvas, Element.ALIGN_CENTER, footer, 297, 20, 0);
    }
}
