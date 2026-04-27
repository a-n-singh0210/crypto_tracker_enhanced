package com.crypto.tracker.controller;

import com.crypto.tracker.model.AnalyticsResponse;
import com.crypto.tracker.model.PredictionResponse;
import com.crypto.tracker.service.AnalyticsService;
import com.crypto.tracker.service.PdfReportService;
import com.crypto.tracker.service.PredictionService;
import com.crypto.tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/report")
@CrossOrigin
public class ReportController {

    private static final Logger logger = LoggerFactory.getLogger(ReportController.class);

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private PredictionController predictionController;

    @Autowired
    private PdfReportService pdfReportService;

    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public String test() {
        return "Report Controller is working";
    }

    @GetMapping("/download/{username}")
    public ResponseEntity<byte[]> downloadReport(
            @PathVariable String username,
            @RequestParam String accountPassword) {

        logger.info("Report download request for user: {}", username);

        // 1. Verify User Identity
        if (!userService.verifyPassword(username, accountPassword)) {
            logger.warn("Invalid credentials for user: {}", username);
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        try {
            // 2. Calculate PDF Password
            String lastThree = accountPassword.length() >= 3 ? accountPassword.substring(accountPassword.length() - 3) : accountPassword;
            String pdfPassword = username + lastThree;
            logger.info("Generating report for {} with password protection", username);

            // 3. Fetch Data
            AnalyticsResponse analytics = analyticsService.getAnalytics(username);
            if (analytics == null) {
                logger.error("Analytics data is null for user: {}", username);
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }

            List<PredictionResponse> predictions = predictionController.predict(username);
            if (predictions == null) {
                logger.error("Predictions data is null for user: {}", username);
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }

            // 4. Generate PDF
            byte[] pdfContent = pdfReportService.generatePortfolioReport(username, analytics, predictions, pdfPassword);
            if (pdfContent == null || pdfContent.length == 0) {
                logger.error("Generated PDF content is empty for user: {}", username);
                return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
            }

            // 5. Return Response
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "Crypto_Portfolio_Report.pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            logger.info("Report successfully generated for user: {}", username);
            return new ResponseEntity<>(pdfContent, headers, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Critical error generating report for user {}: {}", username, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
