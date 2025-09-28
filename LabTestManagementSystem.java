package javaprogram;
import java.util.*;

// Patient class
class Patient {
    private String patientId;
    private String name;
    private String contact;

    public Patient(String patientId, String name, String contact) {
        this.patientId = patientId;
        this.name = name;
        this.contact = contact;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    @Override
    public String toString() {
        return "Patient[ID=" + patientId + ", Name=" + name + ", Contact=" + contact + "]";
    }
}

// LabTest class
class LabTest {
    private String testId;
    private String testName;
    private double cost;

    public LabTest(String testId, String testName, double cost) {
        this.testId = testId;
        this.testName = testName;
        this.cost = cost;
    }

    public String getTestId() {
        return testId;
    }

    public String getTestName() {
        return testName;
    }

    public double getCost() {
        return cost;
    }

    @Override
    public String toString() {
        return "LabTest[ID=" + testId + ", Name=" + testName + ", Cost=" + cost + "]";
    }
}

// TestOrderItem class
class TestOrderItem {
    private LabTest labTest;
    private Sample sample;
    private TestResult result;
    private boolean sampleCollected;

    public TestOrderItem(LabTest labTest) {
        this.labTest = labTest;
        this.sampleCollected = false;
    }

    public LabTest getLabTest() {
        return labTest;
    }

    public Sample getSample() {
        return sample;
    }

    public void collectSample(String sampleId) {
        if (!sampleCollected) {
            sample = new Sample(sampleId, this);
            sampleCollected = true;
        }
    }

    public boolean isSampleCollected() {
        return sampleCollected;
    }

    public void recordResult(String resultData) {
        if (sampleCollected) {
            result = new TestResult(resultData, this);
        }
    }

    public TestResult getResult() {
        return result;
    }

    @Override
    public String toString() {
        String status = sampleCollected ? "Sample Collected" : "Pending Sample";
        if (result != null) status = "Result Recorded";
        return labTest.getTestName() + " (" + status + ")";
    }

    public double getCost() {
        return labTest.getCost();
    }
}

// TestOrder class
class TestOrder {
    private String orderId;
    private Patient patient;
    private List<TestOrderItem> items;
    private Date orderDate;

    public TestOrder(String orderId, Patient patient) {
        this.orderId = orderId;
        this.patient = patient;
        this.items = new ArrayList<>();
        this.orderDate = new Date();
    }

    public String getOrderId() {
        return orderId;
    }

    public Patient getPatient() {
        return patient;
    }

    public List<TestOrderItem> getItems() {
        return items;
    }

    public Date getOrderDate() {
        return orderDate;
    }

    public void addTestOrderItem(TestOrderItem item) {
        items.add(item);
    }

    public boolean isAllSamplesCollected() {
        for (TestOrderItem item : items) {
            if (!item.isSampleCollected()) return false;
        }
        return true;
    }

    public double getTotalCost() {
        double total = 0;
        for (TestOrderItem item : items) {
            total += item.getCost();
        }
        return total;
    }

    // ✅ UPDATED toString() METHOD
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order ID: ").append(orderId).append("\n");
        sb.append("Patient: ").append(patient.getName()).append("\n");
        sb.append("Order Date: ").append(orderDate).append("\n");
        sb.append("Tests:\n");
        for (TestOrderItem item : items) {
            sb.append(" - ").append(item.toString()).append("\n");
        }
        sb.append("Total Cost: ").append(getTotalCost()).append("\n");
        return sb.toString();
    }
}

// Sample class
class Sample {
    private String sampleId;
    private TestOrderItem orderItem;

    public Sample(String sampleId, TestOrderItem orderItem) {
        this.sampleId = sampleId;
        this.orderItem = orderItem;
    }

    public String getSampleId() {
        return sampleId;
    }

    public TestOrderItem getOrderItem() {
        return orderItem;
    }
}

// TestResult class
class TestResult {
    private String resultData;
    private TestOrderItem orderItem;

    public TestResult(String resultData, TestOrderItem orderItem) {
        this.resultData = resultData;
        this.orderItem = orderItem;
    }

    public String getResultData() {
        return resultData;
    }

    public TestOrderItem getOrderItem() {
        return orderItem;
    }
}

// Invoice class
class Invoice {
    private String invoiceId;
    private TestOrder order;
    private double taxPercent;
    private boolean paid;

    public Invoice(String invoiceId, TestOrder order, double taxPercent) {
        this.invoiceId = invoiceId;
        this.order = order;
        this.taxPercent = taxPercent;
        this.paid = false;
    }

    public double getTotalAmount() {
        double base = order.getTotalCost();
        return base + (base * taxPercent / 100);
    }

    public void recordPayment() {
        paid = true;
    }

    public boolean isPaid() {
        return paid;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public TestOrder getOrder() {
        return order;
    }

    @Override
    public String toString() {
        return "Invoice ID: " + invoiceId +
                " Order ID: " + order.getOrderId() +
                " Patient: " + order.getPatient().getName() +
                " Amount (including " + taxPercent + "% tax): " + getTotalAmount() +
                " Payment Status: " + (paid ? "Paid" : "Unpaid");
    }
}

// Main class
public class LabTestManagementSystem {
    private static Scanner scanner = new Scanner(System.in);

    private static Map<String, Patient> patients = new HashMap<>();
    private static Map<String, LabTest> labTests = new HashMap<>();
    private static Map<String, TestOrder> orders = new HashMap<>();
    private static Map<String, Invoice> invoices = new HashMap<>();

    private static double TAX_PERCENT = 5.0;

    public static void main(String[] args) {
        boolean running = true;
        showMenu(); // Show menu only once
        while (running) {
            int choice = getIntInput("Choose an option (1-9): ");
            switch (choice) {
                case 1 -> addPatient();
                case 2 -> addLabTest();
                case 3 -> createTestOrder();
                case 4 -> collectSample();
                case 5 -> recordResult();
                case 6 -> generateInvoice();
                case 7 -> recordPayment();
                case 8 -> displayOrders();
                case 9 -> {
                    System.out.println("Exiting Program.");
                    running = false;
                }
                default -> System.out.println("Invalid option, try again.");
            }
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("--- Hospital Lab Test Management System ---");
        System.out.println("1. Add Patient");
        System.out.println("2. Add Lab Test");
        System.out.println("3. Create Test Order");
        System.out.println("4. Collect Sample");
        System.out.println("5. Record Result");
        System.out.println("6. Generate Invoice");
        System.out.println("7. Record Payment");
        System.out.println("8. Display Orders");
        System.out.println("9. Exit");
    }

    private static void addPatient() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine().trim();
        if (patients.containsKey(id)) {
            System.out.println("Patient ID already exists.");
            return;
        }
        System.out.print("Enter Patient Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter Patient Contact: ");
        String contact = scanner.nextLine().trim();

        Patient p = new Patient(id, name, contact);
        patients.put(id, p);
        System.out.println("Patient added successfully.");
    }

    private static void addLabTest() {
        System.out.print("Enter Lab Test ID: ");
        String id = scanner.nextLine().trim();
        if (labTests.containsKey(id)) {
            System.out.println("Lab Test ID already exists.");
            return;
        }
        System.out.print("Enter Lab Test Name: ");
        String name = scanner.nextLine().trim();
        double cost = getDoubleInput("Enter Lab Test Cost: ");

        LabTest test = new LabTest(id, name, cost);
        labTests.put(id, test);
        System.out.println("Lab Test added successfully.");
    }

    private static void createTestOrder() {
        System.out.print("Enter Order ID: ");
        String orderId = scanner.nextLine().trim();
        if (orders.containsKey(orderId)) {
            System.out.println("Order ID already exists.");
            return;
        }

        System.out.print("Enter Patient ID: ");
        String patientId = scanner.nextLine().trim();
        Patient patient = patients.get(patientId);
        if (patient == null) {
            System.out.println("Patient not found.");
            return;
        }

        TestOrder order = new TestOrder(orderId, patient);
        while (true) {
            System.out.print("Enter Lab Test ID to add (or type 'done' to finish): ");
            String testId = scanner.nextLine().trim();
            if (testId.equalsIgnoreCase("done")) break;
            LabTest test = labTests.get(testId);
            if (test == null) {
                System.out.println("Lab Test not found.");
            } else {
                order.addTestOrderItem(new TestOrderItem(test));
                System.out.println("Test added.");
            }
        }

        if (order.getItems().isEmpty()) {
            System.out.println("No tests added; order not created.");
            return;
        }

        orders.put(orderId, order);
        System.out.println("Test order created successfully.");
    }

    private static void collectSample() {
        System.out.print("Enter Order ID for sample collection: ");
        String orderId = scanner.nextLine().trim();
        TestOrder order = orders.get(orderId);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        for (TestOrderItem item : order.getItems()) {
            if (!item.isSampleCollected()) {
                System.out.println("Test: " + item.getLabTest().getTestName());
                String sampleId = getStringInput("Enter Sample ID for this test (or 'skip' to skip): ");
                if (!sampleId.equalsIgnoreCase("skip")) {
                    item.collectSample(sampleId);
                    System.out.println("Sample collected for test: " + item.getLabTest().getTestName());
                }
            }
        }
    }

    private static void recordResult() {
        System.out.print("Enter Order ID to record result: ");
        String orderId = scanner.nextLine().trim();
        TestOrder order = orders.get(orderId);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }

        for (TestOrderItem item : order.getItems()) {
            if (item.isSampleCollected() && item.getResult() == null) {
                System.out.println("Test: " + item.getLabTest().getTestName());
                String resultData = getStringInput("Enter Result: ");
                item.recordResult(resultData);
                System.out.println("Result recorded for test: " + item.getLabTest().getTestName());
            }
        }
    }

    private static void generateInvoice() {
        System.out.print("Enter Order ID to generate invoice: ");
        String orderId = scanner.nextLine().trim();
        TestOrder order = orders.get(orderId);
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        if (invoices.containsKey(orderId)) {
            System.out.println("Invoice already generated for this order.");
            System.out.println(invoices.get(orderId));
            return;
        }
        Invoice invoice = new Invoice("INV-" + orderId, order, TAX_PERCENT);
        invoices.put(orderId, invoice);
        System.out.println("Invoice generated: " + invoice);
    }

    private static void recordPayment() {
        System.out.print("Enter Invoice ID to record payment: ");
        String invoiceId = scanner.nextLine().trim();
        Invoice invoice = null;
        for (Invoice inv : invoices.values()) {
            if (inv.getInvoiceId().equals(invoiceId)) {
                invoice = inv;
                break;
            }
        }
        if (invoice == null) {
            System.out.println("Invoice not found.");
            return;
        }
        if (invoice.isPaid()) {
            System.out.println("Invoice already paid.");
            return;
        }
        invoice.recordPayment();
        System.out.println("Payment recorded for Invoice " + invoice.getInvoiceId());
    }

    private static void displayOrders() {
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }
        for (TestOrder order : orders.values()) {
            System.out.println(order);
            System.out.println("Results:");
            for (TestOrderItem item : order.getItems()) {
                TestResult result = item.getResult();
                System.out.println(" - " + item.getLabTest().getTestName() + ": " + (result != null ? result.getResultData() : "Pending"));
            }
            System.out.println();
        }
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input; please enter a number.");
            }
        }
    }

    private static double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException ex) {
                System.out.println("Invalid input; please enter a valid number.");
            }
        }
    }

    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
