public class WalletPayment implements PaymentMethod {
    private String phoneNumber;
    private double balance;

    public WalletPayment(String phoneNumber, double balance) {
        if (phoneNumber == null || phoneNumber.length() != 11
                || !phoneNumber.startsWith("01")) {
            throw new IllegalArgumentException("Phone number must be 11 digits and start with 01.");
        }

        for (int i = 0; i < phoneNumber.length(); i++) {
            if (!Character.isDigit(phoneNumber.charAt(i))) {
                throw new IllegalArgumentException("Phone number must contain digits only.");
            }
        }

        if (balance < 0) {
            throw new IllegalArgumentException("Wallet balance cannot be negative.");
        }

        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    @Override
    public String getName() {
        return "Wallet " + phoneNumber;
    }

    @Override
    public double calculateFee(double orderTotal) {
        return 0.00;
    }

    @Override
    public boolean pay(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}