package com.labpro.datahandler.filehandler;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class FooterPageEvent extends PdfPageEventHelper {
    private final Font footerFont = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, BaseColor.WHITE);
    private final BaseColor footerColor = new BaseColor(0, 155, 144); // Turquoise
    private final BaseColor brownColor = new BaseColor(102, 51, 0);   // Dark brown
    private final BaseColor blackColor = BaseColor.BLACK;

    @Override
    public void onEndPage(PdfWriter writer, Document document) {
        PdfContentByte canvas = writer.getDirectContent();
        Rectangle rect = document.getPageSize();

        float footerHeight = 30f;
        float stripeHeight = 8f;
        float footerY = rect.getBottom();
        float blackY = footerY + footerHeight;
        float brownY = blackY + stripeHeight;

        canvas.saveState();
        canvas.setColorFill(footerColor);
        canvas.rectangle(rect.getLeft(), footerY, rect.getWidth(), footerHeight);
        canvas.fill();
        canvas.restoreState();

        // 2. Draw brown stripe
        canvas.saveState();
        canvas.setColorFill(brownColor);
        canvas.rectangle(rect.getLeft(), brownY, rect.getWidth(), stripeHeight);
        canvas.fill();
        canvas.restoreState();

        // 3. Draw black stripe
        canvas.saveState();
        canvas.setColorFill(blackColor);
        canvas.rectangle(rect.getLeft(), blackY, rect.getWidth(), stripeHeight);
        canvas.fill();
        canvas.restoreState();

        // Add text table (foreground content)
        PdfPTable footer = new PdfPTable(3);
        try {
            footer.setWidths(new int[]{2, 6, 2});
            footer.setTotalWidth(rect.getWidth()); // Full width
            footer.setLockedWidth(true);

            PdfPCell left = new PdfPCell(new Phrase("XXI", footerFont));
            PdfPCell center = new PdfPCell(new Phrase("O.W.C.A Logistics", footerFont));
            PdfPCell right = new PdfPCell(new Phrase("Page " + writer.getPageNumber(), footerFont));

            for (PdfPCell cell : new PdfPCell[]{left, center, right}) {
                cell.setBorder(Rectangle.NO_BORDER);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setBackgroundColor(footerColor);
                cell.setFixedHeight(footerHeight);
                cell.setPaddingLeft(20f);
                cell.setPaddingRight(20f);
            }

            left.setHorizontalAlignment(Element.ALIGN_LEFT);
            right.setHorizontalAlignment(Element.ALIGN_RIGHT);

            footer.addCell(left);
            footer.addCell(center);
            footer.addCell(right);

            footer.writeSelectedRows(0, -1, rect.getLeft(), footerY + footerHeight + 2f, writer.getDirectContent());
        } catch (DocumentException e) {
            e.printStackTrace();
        }
    }
}

