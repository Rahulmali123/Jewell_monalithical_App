package com.jewell.service.impl;

import java.awt.Color;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.jewell.dto.InvoiceDto;
import com.jewell.dto.OrderDto;
import com.jewell.dto.OrderResponseDto;
import com.jewell.entity.Customer;
import com.jewell.entity.Inventory;
import com.jewell.entity.KaragirWork;
import com.jewell.entity.KarigarService;
import com.jewell.entity.Order;
import com.jewell.entity.Product;
import com.jewell.repo.CustomerRepository;
import com.jewell.repo.InventoryRepository;
import com.jewell.repo.KaragirWorkRepository;
import com.jewell.repo.KarigarServiceRepository;
import com.jewell.repo.OrderRepository;
import com.jewell.repo.ProductRepository;
import com.jewell.service.OrderService;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final KarigarServiceRepository karigarServiceRepository;
    private final KaragirWorkRepository karagirWorkRepository;

    private String generateInvoiceNumber(Long orderId) {
        // Format: INV-YYYYMMDD-<orderId>
        String date = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        return "INV-" + date + "-" + (orderId != null ? orderId : System.currentTimeMillis());
    }

    @Override
    @Transactional
    public OrderResponseDto createOrder(OrderDto dto) {

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        KarigarService karigar = karigarServiceRepository.findById(dto.getKarigarId())
                .orElseThrow(() -> new RuntimeException("Karigar not found"));
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        if (inventory.getQuantity() < dto.getQuantity())
            throw new RuntimeException("Not enough stock available");

        inventory.setQuantity(inventory.getQuantity() - dto.getQuantity());
        inventoryRepository.save(inventory);

        // Create order
        Order order = new Order();
        order.setCustomer(customer);
        order.setProduct(product);
        order.setKarigar(karigar);
        order.setCustomerName(customer.getName());
        order.setProductName(product.getName());
        order.setKarigarName(karigar.getName());
        order.setQuantity(dto.getQuantity());
        order.setGoldWeight(product.getWeight());
        order.setGoldRate(product.getPrice());

        double totalGoldWeight = product.getWeight() * dto.getQuantity();
        order.setTotalGoldWeight(totalGoldWeight);

        double goldAmount = totalGoldWeight * product.getPrice();
        double labour = dto.getLabourCharge() != null ? dto.getLabourCharge() : 0.0;
        order.setLabourCharge(labour);

        double gst = dto.getGst() != null ? dto.getGst() : 0.0;
        double discount = dto.getDiscount() != null ? dto.getDiscount() : 0.0;

        double totalAmount = goldAmount + labour + (goldAmount * gst / 100) - discount;
        order.setTotalAmount(totalAmount);
        order.setGst(gst);
        order.setDiscount(discount);

        Order saved = orderRepository.save(order);

        // Generate invoice number after saving to get ID
        saved.setInvoiceNumber(generateInvoiceNumber(saved.getId()));
        orderRepository.save(saved);

        // Karigar work entry
        KaragirWork work = new KaragirWork();
        work.setKarigarService(karigar);
        work.setProductName(product.getName());
        work.setIssueWeight(totalGoldWeight);
        work.setReturnWeight(0.0);
        work.setWastage(0.0);
        work.setLabourCharge(labour);
        work.setIssueDate(LocalDate.now());
        work.setOrderId(saved.getId());
        karagirWorkRepository.save(work);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponseDto updateOrder(Long id, OrderDto dto) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Customer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));
        KarigarService karigar = karigarServiceRepository.findById(dto.getKarigarId())
                .orElseThrow(() -> new RuntimeException("Karigar not found"));
        Inventory inventory = inventoryRepository.findByProduct(product)
                .orElseThrow(() -> new RuntimeException("Inventory not found"));

        // Restore stock
        inventory.setQuantity(inventory.getQuantity() + order.getQuantity());
        if (inventory.getQuantity() < dto.getQuantity())
            throw new RuntimeException("Not enough stock available");
        inventory.setQuantity(inventory.getQuantity() - dto.getQuantity());
        inventoryRepository.save(inventory);

        order.setCustomer(customer);
        order.setProduct(product);
        order.setKarigar(karigar);
        order.setCustomerName(customer.getName());
        order.setProductName(product.getName());
        order.setKarigarName(karigar.getName());
        order.setQuantity(dto.getQuantity());
        order.setGoldWeight(product.getWeight());
        order.setGoldRate(product.getPrice());

        double totalGoldWeight = product.getWeight() * dto.getQuantity();
        order.setTotalGoldWeight(totalGoldWeight);

        double goldAmount = totalGoldWeight * product.getPrice();
        double labour = dto.getLabourCharge() != null ? dto.getLabourCharge() : order.getLabourCharge();
        order.setLabourCharge(labour);

        double gst = dto.getGst() != null ? dto.getGst() : order.getGst();
        double discount = dto.getDiscount() != null ? dto.getDiscount() : order.getDiscount();

        double totalAmount = goldAmount + labour + (goldAmount * gst / 100) - discount;
        order.setTotalAmount(totalAmount);
        order.setGst(gst);
        order.setDiscount(discount);

        Order updated = orderRepository.save(order);

        // Karigar work
        KaragirWork work = karagirWorkRepository.findByOrderId(updated.getId())
                .orElseThrow(() -> new RuntimeException("Karagir work not found"));
        work.setKarigarService(karigar);
        work.setProductName(product.getName());
        work.setIssueWeight(totalGoldWeight);
        work.setWastage(work.getIssueWeight() - work.getReturnWeight());
        work.setLabourCharge(labour);
        karagirWorkRepository.save(work);

        return mapToResponse(updated);
    }

    @Override
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponseDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return mapToResponse(order);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    private OrderResponseDto mapToResponse(Order order) {
        return new OrderResponseDto(
                order.getId(),
                order.getCustomerName(),
                order.getProductName(),
                order.getKarigarName(),
                order.getQuantity(),
                order.getGoldWeight(),
                order.getTotalGoldWeight(),
                order.getGoldRate(),
                order.getLabourCharge(),
                order.getTotalAmount(),
                order.getInvoiceNumber()  // Include invoice number
        );
    }

    @Override
    public InvoiceDto getInvoice(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        KaragirWork work = karagirWorkRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new RuntimeException("Karagir work not found"));

        double returnWeight = work.getReturnWeight() > 0 ? work.getReturnWeight() : work.getIssueWeight();
        double labour = work.getLabourCharge() > 0 ? work.getLabourCharge() : 0.0;
        double wastage = work.getWastage() > 0 ? work.getWastage() : 0.0;
        double goldRate = order.getGoldRate();
        double gst = order.getGst() != null ? order.getGst() : 0.0;
        double discount = order.getDiscount() != null ? order.getDiscount() : 0.0;

        double amount = returnWeight * goldRate + labour;
        double gstAmount = amount * gst / 100;
        double totalAmount = amount + gstAmount - discount;

        return new InvoiceDto(
                order.getId(),
                order.getCustomerName(),
                order.getProductName(),
                order.getKarigarName(),
                work.getIssueWeight(),
                returnWeight,
                wastage,
                goldRate,
                labour,
                gst,
                discount,
                totalAmount,
                order.getInvoiceNumber()  // Include invoice number
        );
    }

    @Override
    public void generateInvoicePdf(Long orderId, HttpServletResponse response) throws IOException {
        InvoiceDto invoice = getInvoice(orderId);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=invoice_" + orderId + ".pdf");

        Document document = new Document(PageSize.A4, 36, 36, 72, 36);

        try {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20);
            Font subTitleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font headFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            // HEADER
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{1f, 3f});

            try {
                Image logo = Image.getInstance("C:\\AshokaIt\\jewell-erp-1\\src\\main\\resources\\static\\images\\logo.png");
                logo.scaleToFit(80, 80);
                PdfPCell logoCell = new PdfPCell(logo);
                logoCell.setBorder(PdfPCell.NO_BORDER);
                logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                headerTable.addCell(logoCell);
            } catch (Exception e) {
                PdfPCell logoCell = new PdfPCell(new Phrase(""));
                logoCell.setBorder(PdfPCell.NO_BORDER);
                headerTable.addCell(logoCell);
            }

            PdfPCell companyInfoCell = new PdfPCell();
            companyInfoCell.setBorder(PdfPCell.NO_BORDER);
            Paragraph companyName = new Paragraph("Jewell Jewelry Pvt. Ltd.", titleFont);
            Paragraph companyDetails = new Paragraph(
                    "123 Main Street, Pune, India\nPhone: +91-1234567890\nEmail: info@jewell.com",
                    normalFont);
            companyInfoCell.addElement(companyName);
            companyInfoCell.addElement(companyDetails);
            headerTable.addCell(companyInfoCell);
            document.add(headerTable);
            document.add(new Paragraph(" "));

            // INVOICE TITLE
            Paragraph invoiceTitle = new Paragraph("INVOICE - " + invoice.getInvoiceNumber(), titleFont);
            invoiceTitle.setAlignment(Element.ALIGN_CENTER);
            invoiceTitle.setSpacingAfter(20f);
            document.add(invoiceTitle);

            // Customer & Order Info
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setWidths(new float[]{1f, 2f});
            infoTable.setSpacingAfter(20f);

            infoTable.addCell(new PdfPCell(new Phrase("Order ID:", headFont)));
            infoTable.addCell(new PdfPCell(new Phrase(String.valueOf(invoice.getOrderId()), normalFont)));
            infoTable.addCell(new PdfPCell(new Phrase("Customer Name:", headFont)));
            infoTable.addCell(new PdfPCell(new Phrase(invoice.getCustomerName(), normalFont)));
            infoTable.addCell(new PdfPCell(new Phrase("Product Name:", headFont)));
            infoTable.addCell(new PdfPCell(new Phrase(invoice.getProductName(), normalFont)));
            infoTable.addCell(new PdfPCell(new Phrase("Karigar Name:", headFont)));
            infoTable.addCell(new PdfPCell(new Phrase(invoice.getKarigarName(), normalFont)));

            document.add(infoTable);

            // Gold Details Table
            PdfPTable goldTable = new PdfPTable(5);
            goldTable.setWidthPercentage(100);
            goldTable.setWidths(new float[]{2f, 2f, 2f, 2f, 2f});
            goldTable.setSpacingAfter(20f);

            String[] headers = {"Issue Weight (g)", "Return Weight (g)", "Wastage (g)", "Rate (per g)", "Amount"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headFont));
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setBackgroundColor(new Color(230, 230, 230));
                goldTable.addCell(cell);
            }

            goldTable.addCell(new PdfPCell(new Phrase(String.format("%.2f", invoice.getIssueWeight()), normalFont)));
            goldTable.addCell(new PdfPCell(new Phrase(String.format("%.2f", invoice.getReturnWeight()), normalFont)));
            goldTable.addCell(new PdfPCell(new Phrase(String.format("%.2f", invoice.getWastage()), normalFont)));
            goldTable.addCell(new PdfPCell(new Phrase(String.format("%.2f", invoice.getGoldRate()), normalFont)));

            double goldAmount = invoice.getReturnWeight() * invoice.getGoldRate();
            PdfPCell amountCell = new PdfPCell(new Phrase(String.format("%.2f", goldAmount), normalFont));
            amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            goldTable.addCell(amountCell);

            document.add(goldTable);

            // Labour, GST, Discount & Total Table
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(40);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setSpacingBefore(10f);

            String[][] totals = {
                    {"Labour Charge:", String.format("%.2f", invoice.getLabourCharge())},
                    {"GST (%):", String.format("%.2f", invoice.getGst())},
                    {"Discount:", String.format("%.2f", invoice.getDiscount())},
                    {"Total Amount:", String.format("%.2f", invoice.getTotalAmount())}
            };

            for (String[] t : totals) {
                PdfPCell label = new PdfPCell(new Phrase(t[0], headFont));
                label.setBorder(PdfPCell.NO_BORDER);
                totalTable.addCell(label);
                PdfPCell value = new PdfPCell(new Phrase(t[1], normalFont));
                value.setBorder(PdfPCell.NO_BORDER);
                value.setHorizontalAlignment(Element.ALIGN_RIGHT);
                totalTable.addCell(value);
            }

            document.add(totalTable);

            Paragraph footer = new Paragraph("Thank you for your business!", subTitleFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(40f);
            document.add(footer);

            document.close();

        } catch (DocumentException e) {
            throw new IOException("Error generating PDF", e);
        }
    }
}