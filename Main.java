import java.util.List;
import java.util.Scanner;

public class Main {
    private static Scanner scanner = new Scanner(System.in);
    private static Store store = new Store();

    public static void main(String[] args) {
        boolean running = true;

        while (running) {
            showMenu();

            try {
                int choice = readInt("Choose an option: ");

                switch (choice) {
                    case 1:
                        viewProducts();
                        break;
                    case 2:
                        createOrder();
                        break;
                    case 3:
                        addProductToOrder();
                        break;
                    case 4:
                        removeProductFromOrder();
                        break;
                    case 5:
                        viewOrderDetails();
                        break;
                    case 6:
                        payForOrder();
                        break;
                    case 7:
                        shipOrder();
                        break;
                    case 8:
                        deliverOrder();
                        break;
                    case 9:
                        cancelOrder();
                        break;
                    case 10:
                        viewAllOrders();
                        break;
                    case 0:
                        System.out.println("Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Error: Invalid option. Please choose a number from the menu.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("===== ShopEase Order Manager =====");
        System.out.println("1. View products");
        System.out.println("2. Create new order");
        System.out.println("3. Add product to order");
        System.out.println("4. Remove product from order");
        System.out.println("5. View order details");
        System.out.println("6. Pay for order");
        System.out.println("7. Ship order");
        System.out.println("8. Mark order as delivered");
        System.out.println("9. Cancel order");
        System.out.println("10. View all orders");
        System.out.println("0. Exit");
    }

    private static String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine();
    }

    private static int readInt(String message) {
        String value = readLine(message);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static double readDouble(String message) {
        String value = readLine(message);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid number.");
        }
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }

    private static void viewProducts() {
        System.out.println("--- Product Catalog ---");
        System.out.printf("%-5s %-20s %-10s %s%n", "ID", "Name", "Price", "Pricing");
        for (Product product : store.getCatalog()) {
            System.out.printf("%-5s %-20s %-10s %s%n",
                    product.getId(), product.getName(),
                    money(product.getBasePrice()), product.getPricingNote());
        }
    }

    private static void createOrder() {
        String customerName = readLine("Customer name: ");
        Order order = store.createOrder(customerName);
        System.out.println("Order " + order.getOrderId() + " created for "
                + order.getCustomerName() + ". Status: " + order.getStatus());
    }

    private static void addProductToOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);

        String productId = readLine("Product ID: ");
        Product product = store.findProduct(productId);

        int quantity = readInt("Quantity: ");
        OrderItem item = order.addItem(product, quantity);

        System.out.println("Added " + quantity + " x " + product.getName()
                + " to " + order.getOrderId() + ". Now: quantity "
                + item.getQuantity() + ", line total " + money(item.getTotal()));
    }

    private static void removeProductFromOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);

        String productId = readLine("Product ID: ");
        order.removeItem(productId);

        System.out.println("Removed " + productId + " from " + order.getOrderId()
                + ". New total: " + money(order.calculateTotal()));
    }

    private static void viewOrderDetails() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);

        System.out.println("----------------------------------------------");
        System.out.println("Order: " + order.getOrderId()
                + "        Customer: " + order.getCustomerName());
        System.out.println("Status: " + order.getStatus()
                + " (" + order.getStatus().getLabel() + ")");
        System.out.println("----------------------------------------------");

        List<OrderItem> items = order.getItems();
        if (items.isEmpty()) {
            System.out.println("(no items yet)");
        } else {
            System.out.printf("%-3s %-20s %-5s %s%n", "#", "Product", "Qty", "Line Total");
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                System.out.printf("%-3d %-20s %-5d %s%n",
                        i + 1, item.getProduct().getName(),
                        item.getQuantity(), money(item.getTotal()));
            }
        }

        System.out.println("----------------------------------------------");
        System.out.println("Order Total: " + money(order.calculateTotal()));

        if (!order.getPaymentMethodName().isEmpty()) {
            System.out.println("Paid with: " + order.getPaymentMethodName());
            System.out.println("Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
        }
    }

    private static void payForOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);

        System.out.println("Order total: " + money(order.calculateTotal()));
        System.out.println("Payment method: 1. Cash on Delivery 2. Card 3. Wallet");
        int choice = readInt("Choose method: ");

        PaymentMethod method;

        switch (choice) {
            case 1:
                method = new CashOnDelivery();
                break;
            case 2:
                String holder = readLine("Card holder name: ");
                String cardNumber = readLine("Card number: ");
                double limit = readDouble("Available limit: ");
                method = new CardPayment(holder, cardNumber, limit);
                break;
            case 3:
                String phone = readLine("Phone number: ");
                double balance = readDouble("Balance: ");
                method = new WalletPayment(phone, balance);
                break;
            default:
                throw new IllegalArgumentException("Invalid payment method.");
        }

        boolean paid = order.pay(method);
        if (paid) {
            System.out.println("Payment successful with " + method.getName() + ".");
            System.out.println("Order total: " + money(order.calculateTotal())
                    + " | Fee: " + money(order.getPaymentFee())
                    + " | Amount charged: " + money(order.getAmountPaid()));
            System.out.println("Order " + order.getOrderId() + " is now " + order.getStatus() + ".");
        } else {
            System.out.println("Payment declined by " + method.getName()
                    + ". Order " + order.getOrderId() + " is still PENDING.");
        }
    }

    private static void shipOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);
        order.ship();
        System.out.println("Order " + order.getOrderId() + " is now SHIPPED.");
    }

    private static void deliverOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);
        order.deliver();
        System.out.println("Order " + order.getOrderId() + " is now DELIVERED.");
    }

    private static void cancelOrder() {
        String orderId = readLine("Order ID: ");
        Order order = store.findOrder(orderId);

        double refund = order.cancel();
        System.out.println("Order " + order.getOrderId() + " is now CANCELLED.");

        if (refund > 0) {
            System.out.println("Refund: " + money(refund)
                    + " (the payment fee of " + money(order.getPaymentFee())
                    + " is not refunded)");
        } else {
            System.out.println("No refund is needed.");
        }
    }

    private static void viewAllOrders() {
        List<Order> orders = store.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("No orders yet.");
            return;
        }

        System.out.println("--- All Orders ---");
        System.out.printf("%-12s %-20s %-7s %-12s %s%n",
                "Order ID", "Customer", "Lines", "Total", "Status");

        for (Order order : orders) {
            System.out.printf("%-12s %-20s %-7d %-12s %s%n",
                    order.getOrderId(), order.getCustomerName(),
                    order.getItems().size(), money(order.calculateTotal()),
                    order.getStatus());
        }
    }
}