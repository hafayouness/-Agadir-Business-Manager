package com.businessmanager.service.impl;

import com.businessmanager.entity.Sale;
import com.businessmanager.entity.SaleItem;
import com.businessmanager.entity.Tenant;
import com.businessmanager.service.PdfService;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
public class PdfServiceImpl implements PdfService {

    @Override
    public ByteArrayInputStream generateInvoice(Sale sale) {
        Document document = new Document(PageSize.A4);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // 👇 1. En-tête de l'entreprise
            Tenant tenant = sale.getTenant();
            Font companyFont = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(37, 99, 235));
            Paragraph companyName = new Paragraph(tenant.getName(), companyFont);
            companyName.setAlignment(Element.ALIGN_CENTER);
            document.add(companyName);

            Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.GRAY);
            Paragraph companyInfo = new Paragraph(
                (tenant.getAddress() != null ? tenant.getAddress() : "") + "\n" +
                (tenant.getPhone() != null ? "Tél: " + tenant.getPhone() : "") + "\n" +
                (tenant.getIce() != null ? "ICE: " + tenant.getIce() : ""),
                normalFont
            );
            companyInfo.setAlignment(Element.ALIGN_CENTER);
            document.add(companyInfo);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // 2. Titre de la facture
            Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
            Paragraph title = new Paragraph("FACTURE N° " + sale.getInvoiceNumber(), titleFont);
            title.setAlignment(Element.ALIGN_RIGHT);
            document.add(title);

            // 3. Informations client et date
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            Paragraph info = new Paragraph(
                "Date : " + sale.getCreatedAt().format(formatter) + "\n" +
                (sale.getCustomer() != null ? "Client : " + sale.getCustomer().getFullName() : "Client de passage"),
                normalFont
            );
            info.setAlignment(Element.ALIGN_RIGHT);
            document.add(info);

            document.add(new Paragraph(" "));

            // 4. Tableau des produits
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4, 1, 2, 2});

            // En-têtes
            String[] headers = {"Produit", "Qté", "Prix Unit.", "Total"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, new Font(Font.HELVETICA, 10, Font.BOLD, Color.WHITE)));
                cell.setBackgroundColor(new Color(37, 99, 235));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setPadding(5);
                table.addCell(cell);
            }

            // Lignes
            for (SaleItem item : sale.getItems()) {
                table.addCell(new Phrase(item.getProduct().getName(), new Font(Font.HELVETICA, 10)));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), new Font(Font.HELVETICA, 10)));
                table.addCell(new Phrase(item.getUnitPrice() + " MAD", new Font(Font.HELVETICA, 10)));
                table.addCell(new Phrase(item.getTotalPrice() + " MAD", new Font(Font.HELVETICA, 10)));
            }

            document.add(table);
            document.add(new Paragraph(" "));

            // 5. Totaux
            Paragraph total = new Paragraph(
                "Total : " + sale.getTotalAmount() + " MAD\n" +
                "Montant payé : " + sale.getPaidAmount() + " MAD\n" +
                "Monnaie rendue : " + sale.getPaidAmount().subtract(sale.getTotalAmount()) + " MAD",
                new Font(Font.HELVETICA, 12, Font.BOLD)
            );
            total.setAlignment(Element.ALIGN_RIGHT);
            document.add(total);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // 6. Pied de page
            Font footerFont = new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY);
            Paragraph footer = new Paragraph("Merci de votre visite. À bientôt !", footerFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}