package com.tracenest.backend.Report.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.tracenest.backend.Report.model.Report;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URI;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
public class PosterService {

    public byte[] generatePoster(Report report) {
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            document.open();

            // Colors
            Color primaryRed = new Color(220, 38, 38);
            Color darkSlate = new Color(15, 23, 42);
            Color textGray = new Color(71, 85, 105);
            Color lightBg = new Color(248, 250, 252);
            Color amberBg = new Color(254, 243, 199);
            Color amberBorder = new Color(217, 119, 6);

            // Fonts
            Font bannerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 28, Color.WHITE);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, darkSlate);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryRed);
            Font sectionHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, darkSlate);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkSlate);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 10, textGray);
            Font descFont = FontFactory.getFont(FontFactory.HELVETICA, 10, darkSlate);
            Font rewardFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, amberBorder);
            Font contactFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
            Font footerFont = FontFactory.getFont(FontFactory.HELVETICA, 8, textGray);

            // 1. TOP BANNER
            String bannerText = "MISSING";
            if (report.getType() != null && report.getType().name().contains("VEHICLE")) {
                bannerText = report.getType().name().contains("STOLEN") ? "STOLEN VEHICLE" : "LOST VEHICLE";
            } else if (report.getType() != null && report.getType().name().equals("PET")) {
                bannerText = "LOST PET";
            }

            PdfPTable bannerTable = new PdfPTable(1);
            bannerTable.setWidthPercentage(100);
            PdfPCell bannerCell = new PdfPCell(new Phrase(bannerText + " ALERT", bannerFont));
            bannerCell.setBackgroundColor(primaryRed);
            bannerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            bannerCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            bannerCell.setPadding(12);
            bannerCell.setBorder(Rectangle.NO_BORDER);
            bannerTable.addCell(bannerCell);
            document.add(bannerTable);

            document.add(new Paragraph(" "));

            // 2. REPORT TITLE
            Paragraph titlePara = new Paragraph(report.getTitle(), titleFont);
            titlePara.setAlignment(Element.ALIGN_CENTER);
            document.add(titlePara);

            String typeStr = report.getType() != null ? report.getType().name().replace("_", " ") : "REPORT";
            Paragraph typePara = new Paragraph("TYPE: " + typeStr + " | STATUS: " + report.getStatus(), subTitleFont);
            typePara.setAlignment(Element.ALIGN_CENTER);
            typePara.setSpacingAfter(10);
            document.add(typePara);

            // 3. IMAGE SECTION (if image available)
            if (report.getImages() != null && !report.getImages().isEmpty()) {
                String firstImageUrl = report.getImages().get(0);
                try {
                    URI uri = URI.create(firstImageUrl);
                    try (InputStream in = uri.toURL().openStream()) {
                        byte[] imgBytes = in.readAllBytes();
                        Image img = Image.getInstance(imgBytes);
                        img.setAlignment(Element.ALIGN_CENTER);
                        img.scaleToFit(280, 220);
                        img.setBorder(Rectangle.BOX);
                        img.setBorderWidth(1);
                        img.setBorderColor(new Color(203, 213, 225));
                        document.add(img);
                        document.add(new Paragraph(" "));
                    }
                } catch (Exception ex) {
                    log.warn("Could not download image for poster: {}", ex.getMessage());
                }
            }

            // 4. DETAILS GRID TABLE
            PdfPTable detailsTable = new PdfPTable(2);
            detailsTable.setWidthPercentage(100);
            detailsTable.setWidths(new float[]{1, 1});

            // Location details
            PdfPCell locCell = new PdfPCell();
            locCell.setBackgroundColor(lightBg);
            locCell.setPadding(10);
            locCell.setBorderColor(new Color(226, 232, 240));

            Paragraph locHeader = new Paragraph("LAST SEEN / LOCATION", sectionHeaderFont);
            locCell.addElement(locHeader);

            if (report.getLastSeen() != null) {
                locCell.addElement(new Paragraph("Date & Time: " + report.getLastSeen().format(DateTimeFormatter.RFC_1123_DATE_TIME), valueFont));
            }
            if (report.getLocation() != null) {
                if (report.getLocation().getAddress() != null) {
                    locCell.addElement(new Paragraph("Address: " + report.getLocation().getAddress(), valueFont));
                }
                String cityState = (report.getLocation().getCity() != null ? report.getLocation().getCity() : "") +
                        (report.getLocation().getState() != null ? ", " + report.getLocation().getState() : "");
                if (!cityState.isBlank()) {
                    locCell.addElement(new Paragraph("City/State: " + cityState, valueFont));
                }
            }
            detailsTable.addCell(locCell);

            // Specific Attributes details
            PdfPCell attrCell = new PdfPCell();
            attrCell.setBackgroundColor(lightBg);
            attrCell.setPadding(10);
            attrCell.setBorderColor(new Color(226, 232, 240));

            Paragraph attrHeader = new Paragraph("IDENTIFYING DETAILS", sectionHeaderFont);
            attrCell.addElement(attrHeader);

            if (report.getDetails() != null) {
                if (report.getDetails().getSpecies() != null) {
                    attrCell.addElement(new Paragraph("Species/Breed: " + report.getDetails().getSpecies() + 
                            (report.getDetails().getBreed() != null ? " / " + report.getDetails().getBreed() : ""), valueFont));
                }
                if (report.getDetails().getColor() != null) {
                    attrCell.addElement(new Paragraph("Color: " + report.getDetails().getColor(), valueFont));
                }
                if (report.getDetails().getAge() != null) {
                    attrCell.addElement(new Paragraph("Age: " + report.getDetails().getAge(), valueFont));
                }
                if (report.getDetails().getGender() != null) {
                    attrCell.addElement(new Paragraph("Gender: " + report.getDetails().getGender(), valueFont));
                }
                if (report.getDetails().getClothing() != null) {
                    attrCell.addElement(new Paragraph("Clothing: " + report.getDetails().getClothing(), valueFont));
                }
                if (report.getDetails().getVehicleNumber() != null) {
                    attrCell.addElement(new Paragraph("Vehicle No: " + report.getDetails().getVehicleNumber(), valueFont));
                }
                if (report.getDetails().getModel() != null) {
                    attrCell.addElement(new Paragraph("Model: " + (report.getDetails().getManufacturer() != null ? report.getDetails().getManufacturer() + " " : "") + report.getDetails().getModel(), valueFont));
                }
                if (report.getDetails().getFirNumber() != null) {
                    attrCell.addElement(new Paragraph("FIR No: " + report.getDetails().getFirNumber(), valueFont));
                }
            }
            detailsTable.addCell(attrCell);
            document.add(detailsTable);

            // 5. DESCRIPTION
            if (report.getDescription() != null && !report.getDescription().isBlank()) {
                document.add(new Paragraph(" "));
                PdfPTable descTable = new PdfPTable(1);
                descTable.setWidthPercentage(100);
                PdfPCell descCell = new PdfPCell();
                descCell.setBackgroundColor(lightBg);
                descCell.setPadding(10);
                descCell.setBorderColor(new Color(226, 232, 240));
                descCell.addElement(new Paragraph("DESCRIPTION", sectionHeaderFont));
                descCell.addElement(new Paragraph(report.getDescription(), descFont));
                descTable.addCell(descCell);
                document.add(descTable);
            }

            // 6. REWARD (if any)
            if (report.getReward() != null && report.getReward() > 0) {
                document.add(new Paragraph(" "));
                PdfPTable rewardTable = new PdfPTable(1);
                rewardTable.setWidthPercentage(100);
                PdfPCell rCell = new PdfPCell();
                rCell.setBackgroundColor(amberBg);
                rCell.setBorderColor(amberBorder);
                rCell.setPadding(8);
                Paragraph rPara = new Paragraph("REWARD OFFERED: ₹" + String.format("%,d", report.getReward()), rewardFont);
                rPara.setAlignment(Element.ALIGN_CENTER);
                rCell.addElement(rPara);
                rewardTable.addCell(rCell);
                document.add(rewardTable);
            }

            // 7. CONTACT ACTION BAR
            document.add(new Paragraph(" "));
            PdfPTable contactTable = new PdfPTable(1);
            contactTable.setWidthPercentage(100);
            PdfPCell contactCell = new PdfPCell();
            contactCell.setBackgroundColor(darkSlate);
            contactCell.setPadding(12);
            contactCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            contactCell.setBorder(Rectangle.NO_BORDER);

            Paragraph cHeader = new Paragraph("IF SEEN OR YOU HAVE INFORMATION, PLEASE CONTACT:", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.LIGHT_GRAY));
            cHeader.setAlignment(Element.ALIGN_CENTER);
            contactCell.addElement(cHeader);

            String contactStr = report.getContact() != null ? report.getContact() : "TraceNest Platform";
            Paragraph cVal = new Paragraph(contactStr, contactFont);
            cVal.setAlignment(Element.ALIGN_CENTER);
            contactCell.addElement(cVal);

            contactTable.addCell(contactCell);
            document.add(contactTable);

            // 8. FOOTER
            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph(
                    "TraceNest Community Safety Network | Report ID: " + report.getId() + " | Visit tracenest.app for live updates",
                    footerFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
        } catch (DocumentException e) {
            log.error("Failed to build PDF poster", e);
            throw new RuntimeException("Error generating PDF poster", e);
        }

        return out.toByteArray();
    }
}
