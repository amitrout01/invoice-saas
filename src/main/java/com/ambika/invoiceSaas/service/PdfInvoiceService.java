package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.Company;
import com.ambika.invoiceSaas.entity.Invoice;
import com.ambika.invoiceSaas.entity.InvoiceItem;
import com.ambika.invoiceSaas.repository.CompanyRepository;
import com.ambika.invoiceSaas.repository.InvoiceRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

@Service
public class PdfInvoiceService {

    private static final Logger logger = LoggerFactory.getLogger(PdfInvoiceService.class);
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("₹#,##0.00");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public byte[] generateInvoicePdf(Long invoiceId) throws Exception {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isEmpty()) {
            throw new IllegalArgumentException("Invoice not found with id: " + invoiceId);
        }

        Invoice invoice = invoiceOpt.get();
        Company company = invoice.getUser() != null ? companyRepository.findByUser(invoice.getUser()).orElse(null) : null;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, out);

        document.open();

        // Fonts
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.NORMAL);
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL);
        Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
        Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL);

        // Header Table (Company info on left, Invoice info on right)
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{60, 40});

        PdfPCell leftHeaderCell = new PdfPCell();
        leftHeaderCell.setBorder(Rectangle.NO_BORDER);

        // Render Company Logo if available
        if (company != null && company.getLogoUrl() != null && !company.getLogoUrl().isBlank()) {
            try {
                String logoData = company.getLogoUrl();
                if (logoData.contains(",")) {
                    logoData = logoData.split(",")[1];
                }
                byte[] imgBytes = Base64.getDecoder().decode(logoData.trim());
                Image logoImg = Image.getInstance(imgBytes);
                logoImg.scaleToFit(110, 48);
                leftHeaderCell.addElement(logoImg);
                leftHeaderCell.addElement(new Paragraph(" "));
            } catch (Exception e) {
                logger.warn("Could not load logo into invoice PDF: {}", e.getMessage());
            }
        }

        String compName = company != null && company.getCompanyName() != null ? company.getCompanyName() : "Ambika InvoicePro";
        String compAddress = company != null && company.getAddress() != null ? company.getAddress() : "Corporate Office";
        String compGst = company != null && company.getGstNumber() != null ? "GSTIN: " + company.getGstNumber() : "";
        String compMobile = company != null && company.getMobileNumber() != null ? "Phone: " + company.getMobileNumber() : "";

        leftHeaderCell.addElement(new Paragraph(compName, titleFont));
        leftHeaderCell.addElement(new Paragraph(compAddress, subTitleFont));
        if (!compGst.isEmpty()) leftHeaderCell.addElement(new Paragraph(compGst, subTitleFont));
        if (!compMobile.isEmpty()) leftHeaderCell.addElement(new Paragraph(compMobile, subTitleFont));

        PdfPCell rightHeaderCell = new PdfPCell();
        rightHeaderCell.setBorder(Rectangle.NO_BORDER);
        rightHeaderCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph invTitle = new Paragraph("TAX INVOICE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Font.NORMAL));
        invTitle.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(invTitle);

        Paragraph invNum = new Paragraph("Invoice #: " + invoice.getInvoiceNumber(), boldFont);
        invNum.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(invNum);

        Paragraph invDate = new Paragraph("Date: " + invoice.getInvoiceDate().format(DATE_FORMAT), regularFont);
        invDate.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(invDate);

        Paragraph dueDate = new Paragraph("Due Date: " + invoice.getDueDate().format(DATE_FORMAT), regularFont);
        dueDate.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(dueDate);

        Paragraph statusPara = new Paragraph("Status: " + invoice.getStatus().toUpperCase(), boldFont);
        statusPara.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(statusPara);

        headerTable.addCell(leftHeaderCell);
        headerTable.addCell(rightHeaderCell);
        document.add(headerTable);

        document.add(new Paragraph(" "));

        // Bill To Section
        PdfPTable billToTable = new PdfPTable(1);
        billToTable.setWidthPercentage(100);

        PdfPCell billToCell = new PdfPCell();
        billToCell.setBorder(Rectangle.BOX);
        billToCell.setPadding(8);

        billToCell.addElement(new Paragraph("BILL TO:", boldFont));
        if (invoice.getCustomer() != null) {
            billToCell.addElement(new Paragraph(invoice.getCustomer().getCustomerName(), boldFont));
            if (invoice.getCustomer().getEmail() != null) billToCell.addElement(new Paragraph("Email: " + invoice.getCustomer().getEmail(), regularFont));
            if (invoice.getCustomer().getMobile() != null) billToCell.addElement(new Paragraph("Mobile: " + invoice.getCustomer().getMobile(), regularFont));
            if (invoice.getCustomer().getGstNumber() != null && !invoice.getCustomer().getGstNumber().isEmpty()) {
                billToCell.addElement(new Paragraph("GSTIN: " + invoice.getCustomer().getGstNumber(), regularFont));
            }
            if (invoice.getCustomer().getBillingAddress1() != null) {
                billToCell.addElement(new Paragraph(invoice.getCustomer().getBillingAddress1() + ", " + (invoice.getCustomer().getBillingCity() != null ? invoice.getCustomer().getBillingCity() : ""), regularFont));
            }
        }
        billToTable.addCell(billToCell);
        document.add(billToTable);

        document.add(new Paragraph(" "));

        // Items Table
        PdfPTable itemsTable = new PdfPTable(6);
        itemsTable.setWidthPercentage(100);
        itemsTable.setWidths(new float[]{8, 42, 12, 14, 10, 14});

        addTableHeader(itemsTable, "#", tableHeaderFont);
        addTableHeader(itemsTable, "Item & Description", tableHeaderFont);
        addTableHeader(itemsTable, "Qty", tableHeaderFont);
        addTableHeader(itemsTable, "Rate", tableHeaderFont);
        addTableHeader(itemsTable, "GST %", tableHeaderFont);
        addTableHeader(itemsTable, "Amount", tableHeaderFont);

        int itemIdx = 1;
        if (invoice.getItems() != null && !invoice.getItems().isEmpty()) {
            for (InvoiceItem item : invoice.getItems()) {
                itemsTable.addCell(new Phrase(String.valueOf(itemIdx++), regularFont));
                String desc = (item.getProduct() != null ? item.getProduct().getProductName() + " - " : "") + item.getDescription();
                itemsTable.addCell(new Phrase(desc, regularFont));
                itemsTable.addCell(new Phrase(String.valueOf(item.getQuantity()), regularFont));
                itemsTable.addCell(new Phrase(CURRENCY_FORMAT.format(item.getUnitPrice()), regularFont));
                itemsTable.addCell(new Phrase(item.getGstPercentage() + "%", regularFont));
                itemsTable.addCell(new Phrase(CURRENCY_FORMAT.format(item.getTotalAmount()), regularFont));
            }
        } else {
            PdfPCell emptyCell = new PdfPCell(new Phrase("No items specified", regularFont));
            emptyCell.setColspan(6);
            itemsTable.addCell(emptyCell);
        }

        document.add(itemsTable);

        document.add(new Paragraph(" "));

        // Totals & Bank Details Summary
        PdfPTable footerTable = new PdfPTable(2);
        footerTable.setWidthPercentage(100);
        footerTable.setWidths(new float[]{55, 45});

        PdfPCell bankCell = new PdfPCell();
        bankCell.setBorder(Rectangle.NO_BORDER);
        if (company != null && company.getAccountNo() != null && !company.getAccountNo().isEmpty()) {
            bankCell.addElement(new Paragraph("BANK PAYMENT DETAILS:", boldFont));
            bankCell.addElement(new Paragraph("Bank: " + (company.getBankName() != null ? company.getBankName() : "N/A"), regularFont));
            bankCell.addElement(new Paragraph("Account No: " + company.getAccountNo(), regularFont));
            bankCell.addElement(new Paragraph("IFSC Code: " + (company.getIfsc() != null ? company.getIfsc() : "N/A"), regularFont));
            if (company.getUpiId() != null && !company.getUpiId().isBlank()) {
                bankCell.addElement(new Paragraph("UPI ID: " + company.getUpiId(), boldFont));
            }
        }
        if (invoice.getNotes() != null && !invoice.getNotes().isEmpty()) {
            bankCell.addElement(new Paragraph("Terms & Conditions: " + invoice.getNotes(), subTitleFont));
        }

        PdfPCell totalCell = new PdfPCell();
        totalCell.setBorder(Rectangle.NO_BORDER);

        PdfPTable sumTable = new PdfPTable(2);
        sumTable.setWidthPercentage(100);
        sumTable.setWidths(new float[]{50, 50});

        addSummaryRow(sumTable, "Sub Total:", CURRENCY_FORMAT.format(invoice.getSubTotal() != null ? invoice.getSubTotal() : 0.0), regularFont);
        addSummaryRow(sumTable, "GST Tax:", CURRENCY_FORMAT.format(invoice.getTaxAmount() != null ? invoice.getTaxAmount() : 0.0), regularFont);
        if (invoice.getDiscountAmount() != null && invoice.getDiscountAmount() > 0) {
            addSummaryRow(sumTable, "Discount:", "-" + CURRENCY_FORMAT.format(invoice.getDiscountAmount()), regularFont);
        }
        addSummaryRow(sumTable, "Grand Total:", CURRENCY_FORMAT.format(invoice.getTotalAmount() != null ? invoice.getTotalAmount() : 0.0), boldFont);
        addSummaryRow(sumTable, "Amount Paid:", CURRENCY_FORMAT.format(invoice.getPaidAmount() != null ? invoice.getPaidAmount() : 0.0), regularFont);
        addSummaryRow(sumTable, "Balance Due:", CURRENCY_FORMAT.format(invoice.getBalanceAmount() != null ? invoice.getBalanceAmount() : 0.0), boldFont);

        totalCell.addElement(sumTable);

        footerTable.addCell(bankCell);
        footerTable.addCell(totalCell);
        document.add(footerTable);

        document.add(new Paragraph(" "));

        // Signatory & Stamp Section
        PdfPTable sigTable = new PdfPTable(2);
        sigTable.setWidthPercentage(100);
        sigTable.setWidths(new float[]{60, 40});

        PdfPCell termsCell = new PdfPCell();
        termsCell.setBorder(Rectangle.NO_BORDER);
        termsCell.addElement(new Paragraph("Thank you for your business!", FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Font.NORMAL)));

        PdfPCell sigCell = new PdfPCell();
        sigCell.setBorder(Rectangle.NO_BORDER);
        sigCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph forCompany = new Paragraph("For " + compName, boldFont);
        forCompany.setAlignment(Element.ALIGN_RIGHT);
        sigCell.addElement(forCompany);

        if (company != null && company.getSignatureUrl() != null && !company.getSignatureUrl().isBlank()) {
            try {
                String sigData = company.getSignatureUrl();
                if (sigData.contains(",")) {
                    sigData = sigData.split(",")[1];
                }
                byte[] sigBytes = Base64.getDecoder().decode(sigData.trim());
                Image sigImg = Image.getInstance(sigBytes);
                sigImg.setAlignment(Element.ALIGN_RIGHT);
                sigImg.scaleToFit(100, 40);
                sigCell.addElement(sigImg);
            } catch (Exception e) {
                logger.warn("Could not load signature into invoice PDF: {}", e.getMessage());
            }
        } else {
            Paragraph blankSpace = new Paragraph("\n \n");
            blankSpace.setAlignment(Element.ALIGN_RIGHT);
            sigCell.addElement(blankSpace);
        }

        Paragraph authSign = new Paragraph("Authorized Signatory", regularFont);
        authSign.setAlignment(Element.ALIGN_RIGHT);
        sigCell.addElement(authSign);

        sigTable.addCell(termsCell);
        sigTable.addCell(sigCell);
        document.add(sigTable);

        document.close();
        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String headerTitle, Font font) {
        PdfPCell header = new PdfPCell();
        header.setBackgroundColor(new java.awt.Color(240, 240, 240));
        header.setBorderWidth(1);
        header.setPhrase(new Phrase(headerTitle, font));
        header.setPadding(6);
        table.addCell(header);
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font font) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, font));
        c1.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(3);
        PdfPCell c2 = new PdfPCell(new Phrase(value, font));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c2.setPadding(3);
        table.addCell(c1);
        table.addCell(c2);
    }
}
