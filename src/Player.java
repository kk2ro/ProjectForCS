public class Player {
    private double balance;
    private double intoxicationLevel;
    private static final double intoxicationMAX = 100.0;
    
    public Player() {
        balance = 0.0;
        intoxicationLevel = 0;
    }
    
    public void addBalance(double ammount){
       balance += ammount;
    }
    
    public double getBalance(){
        return balance;
    }
    
    public void increaseIntoxicationLevel(double amount){
        intoxicationLevel += amount;
    }
    
    public double getIntoxicationLevel(){
        return intoxicationLevel;
    }
    
    public boolean calcIntoxication() {
        if (intoxicationLevel >= intoxicationMAX) {
            return true;
        }
        else {
            return false;
        }
    }

    public void deductBalance(double amount) {
        balance -= amount;
    }

    public void setZero(){
        if (calcIntoxication()) {
            balance = 0.0;
            intoxicationLevel = 0.0;
        }
    }
}