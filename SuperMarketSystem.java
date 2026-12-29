import java.io.*;
import java.util.*;

// Interface ➤ ডিসকাউন্টের জন্য কনট্রাক্ট
interface Discountable {
    double getDiscount(double total);
}

// Abstract Class ➤ কাস্টমারের সাধারণ বৈশিষ্ট্য ও Abstraction
abstract class Customer implements Discountable {
    protected String name;
    Customer(String name) { this.name = name; }
    public String getName() { return this.name; }
}

// RegularCustomer ➤ সাধারণ গ্রাহক
class RegularCustomer extends Customer {
    RegularCustomer(String name) { super(name); }

    // Method Overriding ➤ Polymorphism (Runtime)
    public double getDiscount(double total) {
        return (total >= 150) ? 0.05 : 0.0; // ৫% ডিসকাউন্ট
    }
}

// PremiumCustomer ➤ প্রিমিয়াম গ্রাহক
class PremiumCustomer extends Customer {
    PremiumCustomer(String name) { super(name); }

    // Method Overriding ➤ Polymorphism (Runtime)
    public double getDiscount(double total) {
        return (total >= 150) ? 0.15 : 0.0; // ১৫% ডিসকাউন্ট
    }
}

// Product Class ➤ পণ্যের তথ্য, হিসাব ও ফাইল থেকে লোড করা
class Product {
    String name;
    double availableQty, pricePerUnit;
    String unit = "pcs";

    Product(String name, double qty, double price) {
        this.name = name;
        this.availableQty = qty;
        this.pricePerUnit = price;
    }

    // Method Overloading ➤ একই নাম, ভিন্ন প্যারামিটার (Compile-time Polymorphism)
    double calculateCost(double qty) throws ArithmeticException {
        if (qty > availableQty) throw new ArithmeticException("Stock নেই!");
        if (qty <= 0) throw new ArithmeticException("ভুল পরিমাণ!");
        return qty * pricePerUnit;
    }

    double calculateCost(int qty) throws ArithmeticException {
        return calculateCost((double) qty);
    }

    // File থেকে Product তৈরি
    public static Product fromString(String line) {
        String[] parts = line.split(",");
        return new Product(parts[0].trim(), Double.parseDouble(parts[1].trim()), Double.parseDouble(parts[2].trim()));
    }

    // File এ Product লেখা
    public String toFileString() {
        return name + "," + availableQty + "," + pricePerUnit;
    }
}

// Utility Class ➤ static + final method (Good practice)
final class Utility {
    static void line() { System.out.println("-------------------------------------------------------------"); }
    static void error(String msg) { System.out.println("[Error] " + msg); }
}

// মূল প্রোগ্রাম ➤ SuperMarketSystem
public class SuperMarketSystem {
    private Customer customer;
    private Map<String, Product> inventory = new LinkedHashMap<>(); // ইনভেন্টরি সংরক্ষণ
    private static Scanner sc = new Scanner(System.in);

    // Constructor ➤ ইনভেন্টরি লোড
    public SuperMarketSystem() {
        loadInventory();
    }

    // File থেকে ইনভেন্টরি লোড ➤ Exception Handling
    private void loadInventory() {
        try (BufferedReader br = new BufferedReader(new FileReader("inventory.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                Product p = Product.fromString(line);
                inventory.put(p.name.toLowerCase(), p);
            }
        } catch (Exception e) {
            Utility.error("Inventory file not found or error reading file!");
        }
    }

    // পণ্য কেনার প্রক্রিয়া
    private void makeReceipt() {
        Map<Product, Double> cart = new LinkedHashMap<>();
        try {
            Utility.line();
            System.out.print("Enter Customer Name: ");
            String name = sc.nextLine().trim();
            if (name.isEmpty()) name = "Guest";

            System.out.print("Customer Type (1=Regular, 2=Premium): ");
            int type = Integer.parseInt(sc.nextLine());

            // Polymorphism (Runtime) ➤ ভিন্ন Customer object same reference
            customer = (type == 2) ? new PremiumCustomer(name) : new RegularCustomer(name);

            Utility.line();
            System.out.println("Available Products:");
            for (Product p : inventory.values()) {
                System.out.printf("%-15s Price: %.2f Tk | Stock: %.2f %s%n",
                                    p.name, p.pricePerUnit, p.availableQty, p.unit);
            }
            // একাধিক পণ্য যোগ করা
            while (true) {
                System.out.print("Enter product name (type 'done' to finish): ");
                String pname = sc.nextLine().trim();
                if (pname.equalsIgnoreCase("done")) break;

                Product p = inventory.get(pname.toLowerCase());
                if (p == null) {
                    Utility.error("Product not found!");
                    continue;
                }
                System.out.print("Enter quantity: ");
                double qty = Double.parseDouble(sc.nextLine());

                double cost = p.calculateCost(qty); // Exception Handling
                cart.merge(p, qty, Double::sum); // same product twice adds up
                p.availableQty -= qty;
            }
            if (cart.isEmpty()) {
                Utility.error("No products purchased!");
                return;
            }
            printBill(cart);

        } catch (Exception e) {
            // The sale failed, so put the items back into stock
            for (Map.Entry<Product, Double> item : cart.entrySet()) {
                item.getKey().availableQty += item.getValue();
            }
            Utility.error("Error: " + e.getMessage());
        }
    }

    // বিল প্রিন্ট ➤ Console এবং File Output
    private void printBill(Map<Product, Double> cart) {
        StringBuilder sb = new StringBuilder();
        sb.append("-------------------------------------------------------------\n");
        sb.append("                  SmartBill\n");
        sb.append("-------------------------------------------------------------\n");

        // Customer Info Header
        sb.append(String.format("%-20s : %s%n", "Customer Name", customer.getName()));
        sb.append(String.format("%-20s : %s%n", "Customer Type", 
                          (customer instanceof PremiumCustomer ? "Premium" : "Regular")));
        double subtotal = cartTotal(cart);
        sb.append(String.format("%-20s : %.0f%%%n", "Applicable Discount", 
                                customer.getDiscount(subtotal) * 100));

        sb.append("-------------------------------------------------------------\n");

        // Product Info Header
        sb.append(String.format("%-20s %-10s %-10s %-10s %-10s%n", 
            "Product Name", "Quantity", "Unit", "Rate", "Amount"));

        // Product Info
        for (Map.Entry<Product, Double> entry : cart.entrySet()) {
            Product p = entry.getKey();
            double qty = entry.getValue();
            double total = p.pricePerUnit * qty;
            sb.append(String.format("%-20s %-10.2f %-10s %-10.2f %-10.2f%n", 
                p.name, qty, p.unit, p.pricePerUnit, total));
        }

        // Totals & Discount
        double discountRate = customer.getDiscount(subtotal);
        double discount = subtotal * discountRate;
        double grandTotal = subtotal - discount;

        sb.append("-------------------------------------------------------------\n");
        sb.append(String.format("%-50s : %-10.2f%n", "Subtotal", subtotal));
        sb.append(String.format("%-50s : %-10.2f%n", "Discount", discount));
        sb.append(String.format("%-50s : %-10.2f%n", "Grand Total", grandTotal));
        sb.append("-------------------------------------------------------------\n");

        // Console Output
        System.out.print(sb.toString());

        // Save receipt to file
        saveReceiptToFile(sb.toString());

        saveInventory();
        System.out.println("Receipt generated successfully!");
    }

    // Cart total calculation
    private double cartTotal(Map<Product, Double> cart) {
        double total = 0;
        for (Map.Entry<Product, Double> e : cart.entrySet()) {
            total += e.getKey().pricePerUnit * e.getValue();
        }
        return total;
    }

    // File Writing ➤ ইনভেন্টরি আপডেট
    private void saveInventory() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("inventory.txt"))) {
            for (Product p : inventory.values()) {
                pw.println(p.toFileString());
            }
        } catch (Exception e) {
            Utility.error("Failed to save inventory!");
        }
    }

    // Save receipt as file
    private void saveReceiptToFile(String receipt) {
        String filename = "receipt_" + System.currentTimeMillis() + ".txt";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.print(receipt);
        } catch (Exception e) {
            Utility.error("Failed to save receipt to file!");
        }
    }

    // মেনু সিস্টেম
    public void start() {
        while (true) {
            Utility.line();
            System.out.println("1. Generate Receipt");
            System.out.println("2. Exit");
            Utility.line();
            System.out.print("Enter choice: ");
            String c = sc.nextLine();

            if (c.equals("1")) makeReceipt();
            else if (c.equals("2")) { System.out.println("Thank you!"); break; }
            else Utility.error("Invalid input!");
        }
    }

    // Main method
    public static void main(String[] args) {
        new SuperMarketSystem().start();
    }
}
