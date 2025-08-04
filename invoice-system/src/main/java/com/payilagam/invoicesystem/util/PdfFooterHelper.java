package com.payilagam.invoicesystem.util;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.payilagam.invoicesystem.config.InstituteConfig;

/**
 * Footer class to add institute info and page number neatly at bottom.
 */
public class PdfFooterHelper extends PdfPageEventHelper {

    private static final Font FOOTER_FONT = new Font(Font.FontFamily.HELVETICA, 8, Font.ITALIC, BaseColor.GRAY);

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        try {
            PdfPTable footer = new PdfPTable(1);
            footer.setTotalWidth(520);
            footer.setWidths(new int[]{1});
            footer.setHorizontalAlignment(Element.ALIGN_CENTER);

            // Line 1: Institute name and contact
            String line1 = InstituteConfig.INSTITUTE_NAME + " | " + InstituteConfig.EMAIL +"|";

            // Line 2: Message with page number
            String line2 = "This is a system-generated invoice | Page " + writer.getPageNumber();

            Phrase footerPhrase = new Phrase();
            footerPhrase.add(new Chunk(line1 + "\n", FOOTER_FONT));
            footerPhrase.add(new Chunk(line2, FOOTER_FONT));

            PdfPCell cell = new PdfPCell(footerPhrase);
            cell.setBorder(Rectangle.NO_BORDER);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPaddingTop(10f);

            footer.addCell(cell);
            footer.writeSelectedRows(0, -1,
                    (document.left() + document.right() - footer.getTotalWidth()) / 2,
                    document.bottom() - 20,
                    writer.getDirectContent());
            
            PdfContentByte canvas = writer.getDirectContent();
            canvas.setColorStroke(BaseColor.LIGHT_GRAY);
            canvas.moveTo(document.left(), document.bottom() - 5);
            canvas.lineTo(document.right(), document.bottom() - 5);
            canvas.stroke();

        } catch (DocumentException e) {
            throw new ExceptionConverter(e);
        }
    }
}