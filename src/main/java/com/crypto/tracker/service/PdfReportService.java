package com.crypto.tracker.service;

import com.crypto.tracker.model.AnalyticsResponse;
import com.crypto.tracker.model.PredictionResponse;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PdfReportService {

    private static final Logger logger = LoggerFactory.getLogger(PdfReportService.class);

    public byte[] generatePortfolioReport(String username, AnalyticsResponse analytics, List<PredictionResponse> predictions, String pdfPassword) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4);

        try {
            PdfWriter writer = PdfWriter.getInstance(document, out);
            
            // Set password protection
            if (pdfPassword != null && !pdfPassword.isEmpty()) {
                try {
                    writer.setEncryption(pdfPassword.getBytes(), pdfPassword.getBytes(), 
                        PdfWriter.ALLOW_PRINTING, PdfWriter.ENCRYPTION_AES_128);
                } catch (Exception e) {
                    logger.error("Failed to set PDF encryption: {}", e.getMessage());
                    // Fallback to non-encrypted if encryption fails to at least show the data
                }
            }

            document.open();

            // Colors
            Color darkBlue = new Color(0, 51, 102);
            Color headerColor = new Color(52, 73, 94);
            Color successGreen = new Color(39, 174, 96);
            Color dangerRed = new Color(192, 57, 43);

            // Fonts
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, darkBlue);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, headerColor);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            // Title
            Paragraph title = new Paragraph("CryptoTracker Portfolio Analysis", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            document.add(new Paragraph("Client: " + username, subTitleFont));
            document.add(new Paragraph("Generated On: " + new java.util.Date(), normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Summary Section
            document.add(new Paragraph("Performance Overview", subTitleFont));
            document.add(new Paragraph("Total Investment: INR " + String.format("%.2f", analytics.getTotalInvestment()), normalFont));
            document.add(new Paragraph("Current Portfolio Value: INR " + String.format("%.2f", analytics.getCurrentValue()), normalFont));
            
            Paragraph plPara = new Paragraph("Net Profit/Loss: INR " + String.format("%.2f", analytics.getProfitLoss()), 
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, analytics.getProfitLoss() >= 0 ? successGreen : dangerRed));
            document.add(plPara);
            
            document.add(new Paragraph("Primary Asset: " + analytics.getTopAsset(), normalFont));
            document.add(new Paragraph(" ", normalFont));

            // Portfolio Table
            document.add(new Paragraph("Current Holdings", subTitleFont));
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10);
            table.setWidths(new float[]{3, 2, 2, 2, 2});

            String[] headers = {"Asset", "Quantity", "Avg. Buy", "Live Price", "P/L"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                cell.setBackgroundColor(headerColor);
                cell.setPadding(6);
                table.addCell(cell);
            }

            if (analytics.getAssetDetails() != null) {
                for (AnalyticsResponse.AssetDetail asset : analytics.getAssetDetails()) {
                    table.addCell(new Phrase(asset.getName(), normalFont));
                    table.addCell(new Phrase(String.format("%.4f", asset.getQuantity()), normalFont));
                    table.addCell(new Phrase(String.format("%.2f", asset.getAverageBuyPrice()), normalFont));
                    table.addCell(new Phrase(String.format("%.2f", asset.getCurrentPrice()), normalFont));
                    
                    PdfPCell plCell = new PdfPCell(new Phrase(String.format("%.2f", asset.getProfitLoss()), 
                        FontFactory.getFont(FontFactory.HELVETICA, 10, asset.getProfitLoss() >= 0 ? successGreen : dangerRed)));
                    table.addCell(plCell);
                }
            }
            document.add(table);
            document.add(new Paragraph(" ", normalFont));

            // Predictions Section
            document.add(new Paragraph("AI Market Predictions", subTitleFont));
            PdfPTable predTable = new PdfPTable(4);
            predTable.setWidthPercentage(100);
            predTable.setSpacingBefore(10);

            String[] predHeaders = {"Asset", "Current", "Forecast", "Signal"};
            for (String header : predHeaders) {
                PdfPCell cell = new PdfPCell(new Phrase(header, tableHeaderFont));
                cell.setBackgroundColor(new Color(41, 128, 185));
                cell.setPadding(6);
                predTable.addCell(cell);
            }

            if (predictions != null) {
                for (PredictionResponse p : predictions) {
                    predTable.addCell(new Phrase(p.getCrypto(), normalFont));
                    predTable.addCell(new Phrase(String.format("%.2f", p.getCurrentPrice()), normalFont));
                    predTable.addCell(new Phrase(String.format("%.2f", p.getPredictedPrice()), normalFont));
                    
                    Color recColor = Color.GRAY;
                    if ("BUY".equals(p.getRecommendation())) recColor = successGreen;
                    else if ("SELL".equals(p.getRecommendation())) recColor = dangerRed;
                    
                    PdfPCell recCell = new PdfPCell(new Phrase(p.getRecommendation(), 
                        FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, recColor)));
                    predTable.addCell(recCell);
                }
            }
            document.add(predTable);

        } catch (Exception e) {
            logger.error("Error generating PDF: {}", e.getMessage(), e);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }

        return out.toByteArray();
    }
}
