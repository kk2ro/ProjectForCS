/**
 * Bar is the main class we use to create drinks and their respective intoxication levels
 */
public class Bar {
    private String drinkName;
    private double intoxicationIncrease;
    
    public Bar(String name, double intoxicationIncrease){
        drinkName = name;
        this.intoxicationIncrease = intoxicationIncrease;
    }
    
    public Bar(String name) {
        drinkName = name;
        intoxicationIncrease = 4.0;
    }
    /**
     * it is a getter method to get the intoxication level of a drink 
     * @return the intoxication level
     */
    public double getIntoxicationIncrease(){
        return intoxicationIncrease;
    }

    public String getDrinkName() {
        return drinkName;
    }
}