package com.labpro.datahandler.filehandler;
import com.itextpdf.text.pdf.draw.*;
import com.labpro.controller.*;
import com.labpro.controller.components.Date;
import com.labpro.datahandler.*;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.List;

import static com.labpro.controller.components.TimeFormatter.DATE_TIME_FORMATTER;

public class PDFHandler {
    public static void saveCourierReport(List<Courier> courierList, String path){
        // assume path is absolute path
        Document document = new Document(PageSize.A4, 50, 50, 40, 65);
        try {
//            PdfWriter.getInstance(document, new FileOutputStream(path));
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(path));
            writer.setPageEvent(new FooterPageEvent());
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLACK);
            Paragraph title = new Paragraph("COURIER REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);

            // Table with 6 columns
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);
//            table.setWidths(new float[]{1f, 2f, 3f, 2.5f, 1.5f, 1.5f, 2.5f});
            table.setWidths(new float[]{1f, 3f, 3f, 2.5f, 1.5f});

            // Table Header
//            addTableHeader(table, "No", "Username", "Full Name", "Birth Date", "Gender", "Active", "Join Date");
            addTableHeader(table, "No", "Username", "Full Name", "Birth Date", "Gender");
            table.setHeaderRows(1);

            // Rows
            int i = 0;
            for (Courier c : courierList) {
                PdfPCell noCell = new PdfPCell(new Phrase(Integer.toString(++i)));
                noCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                table.addCell(noCell);

                table.addCell(c.getUsername());
                table.addCell(c.getFullName());
                table.addCell(formatCustomDate(c.getBirthDate()));
                table.addCell(c.getGender().toString());
//                table.addCell(c.isActive() ? "Yes" : "No");
//                table.addCell(formatCustomDate(c.getJoinDate()));
            }

            document.add(table);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }

    public static void saveShipmentReport(List<Shipment> shipmentList, String path){
        // assume path is absolute path
        Document document = new Document(PageSize.A4, 50, 50, 40, 60);
        try {
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(path));
            writer.setPageEvent(new FooterPageEvent());
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.BLACK);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            Paragraph title = new Paragraph("SHIPMENT REPORT", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(10f);
            document.add(title);

            LineSeparator ls = new LineSeparator();
            ls.setLineColor(BaseColor.LIGHT_GRAY);
            document.add(new Chunk(ls));

            for (Shipment s : shipmentList) {
                PdfPTable table = new PdfPTable(2);
                table.setWidthPercentage(90);
                table.setSpacingBefore(3f);
                table.setSpacingAfter(3f);
                table.setWidths(new float[]{3f, 7f});

                // First two attributes
                PdfPTable headerRow = new PdfPTable(2);
                headerRow.setWidthPercentage(100);
                headerRow.setWidths(new float[]{3f, 7f}); // 30% and 70%

                PdfPCell idCell = new PdfPCell();
                idCell.setPhrase(new Phrase("Shipment ID: " + s.getShipmentID(), labelFont));
                idCell.setBackgroundColor(new BaseColor(230, 240, 255));
                idCell.setBorder(Rectangle.NO_BORDER);
                idCell.setPadding(5f);
                idCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

                PdfPCell receiptCell = new PdfPCell();
                receiptCell.setPhrase(new Phrase("Receipt: " + s.getReceiptNumber(), labelFont));
                receiptCell.setBackgroundColor(new BaseColor(230, 240, 255));
                receiptCell.setBorder(Rectangle.NO_BORDER);
                receiptCell.setPadding(5f);
                receiptCell.setVerticalAlignment(Element.ALIGN_MIDDLE);

                headerRow.addCell(idCell);
                headerRow.addCell(receiptCell);

                document.add(headerRow);

//                addCellPair(table, "Shipment ID", s.getShipmentID().toString(), labelFont, valueFont);
//                addCellPair(table, "Receipt Number", s.getReceiptNumber(), labelFont, valueFont);
                addCellPair(table, "Origin", s.getOrigin().addresssString(), labelFont, valueFont);
                addCellPair(table, "Destination", s.getDestination().addresssString(), labelFont, valueFont);
                addCellPair(table, "Status", s.getStatus().toString(), labelFont, valueFont);
                addCellPair(table, "Created", s.getCreationDate().format(DATE_TIME_FORMATTER), labelFont, valueFont);
                addCellPair(table, "Updated", s.getUpdateDate().format(DATE_TIME_FORMATTER), labelFont, valueFont);
                addCellPair(table, "Sender", s.getSenderName() + " - " + s.getSenderPhoneNumber(), labelFont, valueFont);
                addCellPair(table, "Receiver", s.getReceiverName() + " - " + s.getReceiverPhoneNumber(), labelFont, valueFont);
                addCellPair(table, "Courier", s.getCourier() != null ? s.getCourier().getFullName() : "-", labelFont, valueFont);

                // International Shipment Extras
                if (s instanceof InternationalShipment international) {
                    addCellPair(table, "Tax Code", international.getCustomsInformation().getTaxCode(), labelFont, valueFont);
                    addCellPair(table, "Tax Document", international.getCustomsInformation().getTaxDocument(), labelFont, valueFont);
                }

                document.add(table);

                // Add separator line
                document.add(new Chunk(ls));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            document.close();
        }
    }

    private static void addTableHeader(PdfPTable table, String... headers) {
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
            cell.setBackgroundColor(new BaseColor(173, 216, 230));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(8);
            table.addCell(cell);
        }
    }

    private static void addCellPair(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setPaddingBottom(5f);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setPaddingBottom(5f);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }

    private static String formatCustomDate(Date date) {
        if (date == null || date.isDefault()) {
            return "-";
        }

        String day = String.format("%02d", date.getDay());
        String month = date.getMonthName();
        String year = date.getYear().toString();

        return day + " " + month + " " + year;
    }
}
