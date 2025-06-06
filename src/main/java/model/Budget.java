package model;

public class Budget {

    private double amount;
    private Category category;

    public Budget(double amount, Category category) {
        this.amount = amount;
        this.category = category;
    }

    public double getBgAmount(){
        return amount;
    }

    public void setBgAmount(double amount){
        this.amount = amount;
    }
}
