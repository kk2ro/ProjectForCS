public class Bar {
    private String drinkName;
    private double intoxicationIncrease;
    
    public Bar(String name, double intoxicationIncrease){
        drinkName = name;
        this.intoxicationIncrease = intoxicationIncrease;
    }
    
    public double getIntoxicationIncrease(){
        return intoxicationIncrease;
    }

    public String getDrinkName() {
        return drinkName;
    }
}