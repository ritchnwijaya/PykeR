import java.time.LocalDate;

public class Transaction {

    // ATTRIBUTES: name, amount, date, category
    private String name;
    private double amount;
        private String category;  // extra class with categories?
    private LocalDate date;

    public Transaction(LocalDate date) {
        this.date = date;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

}
