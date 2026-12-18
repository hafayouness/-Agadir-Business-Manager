package com.businessmanager.service.impl;

import com.businessmanager.entity.Sale;
import com.businessmanager.entity.SaleItem;
import com.businessmanager.entity.Tenant;
import com.businessmanager.service.PdfService;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfServiceImpl implements PdfService {

    private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color DARK = new Color(30, 41, 59);
    private static final Color GRAY = new Color(100, 116, 139);
    private static final Color LIGHT_BG = new Color(248, 250, 252);
    private static final Color BORDER = new Color(226, 232, 240);

    @Override
    public ByteArrayInputStream generateInvoice(Sale sale) {
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            Tenant tenant = sale.getTenant();

            // ===================== HEADER =====================
            PdfPTable header = new PdfPTable(2);
            header.setWidthPercentage(100);
            header.setWidths(new float[]{6, 4});

            // Left: Company info
            PdfPCell leftCell = new PdfPCell();
            leftCell.setBorder(Rectangle.NO_BORDER);
            leftCell.setPaddingBottom(10);

            Paragraph companyName = new Paragraph(tenant.getName(),
                    new Font(Font.HELVETICA, 22, Font.BOLD, PRIMARY));
            leftCell.addElement(companyName);

            Font infoFont = new Font(Font.HELVETICA, 9, Font.NORMAL, GRAY);
            if (tenant.getAddress() != null)
                leftCell.addElement(new Paragraph(tenant.getAddress(), infoFont));
            if (tenant.getPhone() != null)
                leftCell.addElement(new Paragraph("Tél : " + tenant.getPhone(), infoFont));
            if (tenant.getEmail() != null)
                leftCell.addElement(new Paragraph("Email : " + tenant.getEmail(), infoFont));
            if (tenant.getIce() != null)
                leftCell.addElement(new Paragraph("ICE : " + tenant.getIce(), infoFont));
            if (tenant.getRc() != null)
                leftCell.addElement(new Paragraph("RC : " + tenant.getRc(), infoFont));
            if (tenant.getPatente() != null)
                leftCell.addElement(new Paragraph("Patente : " + tenant.getPatente(), infoFont));

            header.addCell(leftCell);

            // Right: Invoice title
            PdfPCell rightCell = new PdfPCell();
            rightCell.setBorder(Rectangle.NO_BORDER);
            rightCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            Paragraph title = new Paragraph("FACTURE",
                    new Font(Font.HELVETICA, 26, Font.BOLD, PRIMARY));
            title.setAlignment(Element.ALIGN_RIGHT);
            rightCell.addElement(title);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            Paragraph num = new Paragraph("N° " + sale.getInvoiceNumber(),
                    new Font(Font.HELVETICA, 11, Font.BOLD, DARK));
            num.setAlignment(Element.ALIGN_RIGHT);
            rightCell.addElement(num);

            Paragraph date = new Paragraph(sale.getCreatedAt().format(formatter),
                    new Font(Font.HELVETICA, 10, Font.NORMAL, GRAY));
            date.setAlignment(Element.ALIGN_RIGHT);
            rightCell.addElement(date);

            header.addCell(rightCell);
            document.add(header);

            // Blue separator line
            PdfPTable line = new PdfPTable(1);
            line.setWidthPercentage(100);
            PdfPCell lineCell = new PdfPCell(new Phrase(" "));
            lineCell.setBorder(Rectangle.BOTTOM);
            lineCell.setBorderWidthBottom(2f);
            lineCell.setBorderColorBottom(PRIMARY);
            lineCell.setFixedHeight(4f);
            line.addCell(lineCell);
            document.add(line);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // ===================== CLIENT BOX =====================
            PdfPTable clientTable = new PdfPTable(1);
            clientTable.setWidthPercentage(50);
            clientTable.setHorizontalAlignment(Element.ALIGN_LEFT);

            PdfPCell clientCell = new PdfPCell();
            clientCell.setBackgroundColor(LIGHT_BG);
            clientCell.setBorder(Rectangle.LEFT);
            clientCell.setBorderWidthLeft(4f);
            clientCell.setBorderColorLeft(PRIMARY);
            clientCell.setPadding(12);

            clientCell.addElement(new Paragraph("FACTURÉ À",
                    new Font(Font.HELVETICA, 8, Font.BOLD, GRAY)));

            String clientName = sale.getCustomer() != null
                    ? sale.getCustomer().getFullName() : "Client de passage";
            clientCell.addElement(new Paragraph(clientName,
                    new Font(Font.HELVETICA, 13, Font.BOLD, DARK)));

            if (sale.getCustomer() != null && sale.getCustomer().getPhone() != null)
                clientCell.addElement(new Paragraph("Tél : " + sale.getCustomer().getPhone(),
                        new Font(Font.HELVETICA, 9, Font.NORMAL, GRAY)));

            if (sale.getCustomer() != null && sale.getCustomer().getAddress() != null)
                clientCell.addElement(new Paragraph(sale.getCustomer().getAddress(),
                        new Font(Font.HELVETICA, 9, Font.NORMAL, GRAY)));

            clientTable.addCell(clientCell);
            document.add(clientTable);

            document.add(new Paragraph(" "));

            // ===================== PRODUCTS TABLE =====================
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4.5f, 1.5f, 2f, 2f});

            // Header
            String[] headers = {"Produit", "Qté", "Prix Unit.", "Total"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h,
                        new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE)));
                cell.setBackgroundColor(PRIMARY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(10);
                cell.setBorder(Rectangle.NO_BORDER);
                table.addCell(cell);
            }

            // Rows
            boolean alternate = false;
            for (SaleItem item : sale.getItems()) {
                Color bg = alternate ? LIGHT_BG : Color.WHITE;
                alternate = !alternate;

                table.addCell(makeCell(item.getProduct().getName(),
                        Element.ALIGN_LEFT, Font.BOLD, bg));
                table.addCell(makeCell(String.valueOf(item.getQuantity()),
                        Element.ALIGN_CENTER, Font.NORMAL, bg));
                table.addCell(makeCell(item.getUnitPrice() + " MAD",
                        Element.ALIGN_RIGHT, Font.NORMAL, bg));
                table.addCell(makeCell(item.getTotalPrice() + " MAD",
                        Element.ALIGN_RIGHT, Font.BOLD, bg));
            }

            document.add(table);

            document.add(new Paragraph(" "));

            // ===================== TOTALS BOX =====================
            PdfPTable totalsTable = new PdfPTable(2);
            totalsTable.setWidthPercentage(45);
            totalsTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalsTable.setWidths(new float[]{3, 2});

            addTotalRow(totalsTable, "Total à payer", sale.getTotalAmount() + " MAD", false);
            addTotalRow(totalsTable, "Montant payé", sale.getPaidAmount() + " MAD", false);
            addTotalRow(totalsTable, "Monnaie rendue",
                    sale.getPaidAmount().subtract(sale.getTotalAmount()) + " MAD", true);

            document.add(totalsTable);

            // ===================== FOOTER =====================
            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            PdfPTable footerLine = new PdfPTable(1);
            footerLine.setWidthPercentage(100);
            PdfPCell fcell = new PdfPCell(new Phrase(" "));
            fcell.setBorder(Rectangle.TOP);
            fcell.setBorderWidthTop(1f);
            fcell.setBorderColorTop(BORDER);
            fcell.setFixedHeight(2f);
            footerLine.addCell(fcell);
            document.add(footerLine);

            Paragraph footer = new Paragraph("Merci de votre visite. À bientôt !",
                    new Font(Font.HELVETICA, 9, Font.ITALIC, GRAY));
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(8);
            document.add(footer);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private PdfPCell makeCell(String text, int alignment, int fontWeight, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text,
                new Font(Font.HELVETICA, 10, fontWeight, DARK)));
        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(9);
        cell.setBackgroundColor(bg);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColorBottom(BORDER);
        cell.setBorderWidthBottom(0.5f);
        return cell;
    }

    private void addTotalRow(PdfPTable table, String label, String value, boolean grand) {
        Font labelFont = grand
                ? new Font(Font.HELVETICA, 12, Font.BOLD, PRIMARY)
                : new Font(Font.HELVETICA, 10, Font.NORMAL, GRAY);
        Font valueFont = grand
                ? new Font(Font.HELVETICA, 12, Font.BOLD, PRIMARY)
                : new Font(Font.HELVETICA, 10, Font.BOLD, DARK);

        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(grand ? Rectangle.TOP : Rectangle.NO_BORDER);
        labelCell.setBorderWidthTop(grand ? 1.5f : 0f);
        labelCell.setBorderColorTop(PRIMARY);
        labelCell.setPadding(grand ? 10 : 6);
        labelCell.setHorizontalAlignment(Element.ALIGN_LEFT);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(grand ? Rectangle.TOP : Rectangle.NO_BORDER);
        valueCell.setBorderWidthTop(grand ? 1.5f : 0f);
        valueCell.setBorderColorTop(PRIMARY);
        valueCell.setPadding(grand ? 10 : 6);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}