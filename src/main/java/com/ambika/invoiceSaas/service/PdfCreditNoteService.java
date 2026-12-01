package com.ambika.invoiceSaas.service;

import com.ambika.invoiceSaas.entity.Company;
import com.ambika.invoiceSaas.entity.CreditNote;
import com.ambika.invoiceSaas.entity.CreditNoteItem;
import com.ambika.invoiceSaas.repository.CompanyRepository;
import com.ambika.invoiceSaas.repository.CreditNoteRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Service
public class PdfCreditNoteService {

    private static final Logger logger = LoggerFactory.getLogger(PdfCreditNoteService.class);
    private static final DecimalFormat CURRENCY_FORMAT = new DecimalFormat("₹#,##0.00");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MMM-yyyy");

    @Autowired
    private CreditNoteRepository creditNoteRepository;

    @Autowired
    private CompanyRepository companyRepository;

    public byte[] generateCreditNotePdf(Long creditNoteId) throws Exception {
        Optional<CreditNote> cnOpt = creditNoteRepository.findById(creditNoteId);
        if (cnOpt.isEmpty()) {
            throw new IllegalArgumentException("Credit Note not found with id: " + creditNoteId);
        }

        CreditNote creditNote = cnOpt.get();
        Company company = creditNote.getUser() != null ? companyRepository.findByUser(creditNote.getUser()).orElse(null) : null;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(document, out);

        document.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Font.NORMAL);
        Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL);
        Font regularFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Font.NORMAL);
        Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Font.NORMAL);

        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setWidths(new float[]{60, 40});

        PdfPCell leftHeaderCell = new PdfPCell();
        leftHeaderCell.setBorder(Rectangle.NO_BORDER);

        String compName = company != null && company.getCompanyName() != null ? company.getCompanyName() : "Ambika InvoicePro";
        String compAddress = company != null && company.getAddress() != null ? company.getAddress() : "Corporate Office";
        String compGst = company != null && company.getGstNumber() != null ? "GSTIN: " + company.getGstNumber() : "";

        leftHeaderCell.addElement(new Paragraph(compName, titleFont));
        leftHeaderCell.addElement(new Paragraph(compAddress, subTitleFont));
        if (!compGst.isEmpty()) leftHeaderCell.addElement(new Paragraph(compGst, subTitleFont));

        PdfPCell rightHeaderCell = new PdfPCell();
        rightHeaderCell.setBorder(Rectangle.NO_BORDER);
        rightHeaderCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph cnTitle = new Paragraph("CREDIT NOTE", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Font.NORMAL));
        cnTitle.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(cnTitle);

        Paragraph cnNum = new Paragraph("Credit Note #: " + creditNote.getCreditNoteNumber(), boldFont);
        cnNum.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(cnNum);

        Paragraph origInv = new Paragraph("Original Inv #: " + creditNote.getInvoice().getInvoiceNumber(), boldFont);
        origInv.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(origInv);

        Paragraph retDate = new Paragraph("Date: " + creditNote.getReturnDate().format(DATE_FORMAT), regularFont);
        retDate.setAlignment(Element.ALIGN_RIGHT);
        rightHeaderCell.addElement(retDate);

        headerTable.addCell(leftHeaderCell);
        headerTable.addCell(rightHeaderCell);
        document.add(headerTable);

        document.add(new Paragraph(" "));

        // Customer Info Table
        PdfPTable custTable = new PdfPTable(1);
        custTable.setWidthPercentage(100);
        PdfPCell custCell = new PdfPCell();
        custCell.setBorder(Rectangle.BOX);
        custCell.setPadding(8);
        custCell.addElement(new Paragraph("CREDITED TO (CUSTOMER):", boldFont));
        if (creditNote.getCustomer() != null) {
            custCell.addElement(new Paragraph(creditNote.getCustomer().getCustomerName(), boldFont));
            if (creditNote.getCustomer().getEmail() != null) custCell.addElement(new Paragraph("Email: " + creditNote.getCustomer().getEmail(), regularFont));
            if (creditNote.getCustomer().getMobile() != null) custCell.addElement(new Paragraph("Mobile: " + creditNote.getCustomer().getMobile(), regularFont));
        }
        custCell.addElement(new Paragraph("Refund Mode: " + creditNote.getRefundType().replace('_', ' '), boldFont));
        if (creditNote.getReason() != null) {
            custCell.addElement(new Paragraph("Reason: " + creditNote.getReason(), subTitleFont));
        }
        custTable.addCell(custCell);
        document.add(custTable);

        document.add(new Paragraph(" "));

        // Returned Items Table
        PdfPTable itemsTable = new PdfPTable(6);
        itemsTable.setWidthPercentage(100);
        itemsTable.setWidths(new float[]{8, 42, 12, 14, 10, 14});

        addTableHeader(itemsTable, "#", tableHeaderFont);
        addTableHeader(itemsTable, "Returned Item", tableHeaderFont);
        addTableHeader(itemsTable, "Return Qty", tableHeaderFont);
        addTableHeader(itemsTable, "Rate", tableHeaderFont);
        addTableHeader(itemsTable, "GST %", tableHeaderFont);
        addTableHeader(itemsTable, "Refund Amount", tableHeaderFont);

        int idx = 1;
        if (creditNote.getItems() != null) {
            for (CreditNoteItem item : creditNote.getItems()) {
                itemsTable.addCell(new Phrase(String.valueOf(idx++), regularFont));
                String desc = (item.getProduct() != null ? item.getProduct().getProductName() + " - " : "") + item.getDescription();
                itemsTable.addCell(new Phrase(desc, regularFont));
                itemsTable.addCell(new Phrase(String.valueOf(item.getReturnQuantity()), regularFont));
                itemsTable.addCell(new Phrase(CURRENCY_FORMAT.format(item.getUnitPrice()), regularFont));
                itemsTable.addCell(new Phrase(item.getGstPercentage() + "%", regularFont));
                itemsTable.addCell(new Phrase(CURRENCY_FORMAT.format(item.getTotalAmount()), regularFont));
            }
        }

        document.add(itemsTable);

        document.add(new Paragraph(" "));

        // Total
        Paragraph totalPara = new Paragraph("TOTAL REFUND / CREDIT AMOUNT: " + CURRENCY_FORMAT.format(creditNote.getRefundAmount()), titleFont);
        totalPara.setAlignment(Element.ALIGN_RIGHT);
        document.add(totalPara);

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
}
