import java.util.Scanner;

public class MyProgram
{
    public static void main(String[] args)
    {
        Scanner input = new Scanner(System.in);
        boolean running = true;
        boolean inBar = false;
        Player player1 = new Player();
        
        Bar vodka = new Bar("vodka", 40.0);
        Bar whiskey = new Bar("whiskey", 30.0);
        Bar rum = new Bar("rum", 20.0);
        Bar redWine = new Bar("red wine", 15.0);
        Bar whiteWine = new Bar("white wine", 12.0);
        Bar beer = new Bar("beer", 4.0);
        
        while(running){
            System.out.println("====CASINO OF DOOM AND DESPAIR====");
            System.out.println("CHOOSE AN OPTION:");
            System.out.println("1: Deposit money");
            System.out.println("2: Enter the casino");
            System.out.println("3: Enter the bar");
            System.out.println("4: Exit");
            System.out.println("\nChoose (input a number): ");
            int choice = input.nextInt();
            
            switch(choice){
                case 1:
                    System.out.println("How much money do you want to deposit?");
                    double amount = input.nextDouble();
                    if(amount > 0){
                        player1.addBalance(amount);
                        System.out.println("Deposited $" + amount + ". New balance is $" + player1.getBalance() +".");
                    } else {
                        System.out.println("Invalid. Deposit should be more than 0.");
                    }
                    break;
                case 2:
                    System.out.println("CHOOSE WHICH GAME YOU WANT TO PLAY:");
                    /* 
                    1. roulette
                    2. blackjack
                    3. plinko (idea)
                    4. Slot machine
                    5. Dice rolls
                    6. coin flip
                    */
                    System.out.println("1: ");
                    break;
                case 3:
                    inBar = true;
                    while(inBar){
                        System.out.println("=====welcome to the bar=====");
                        System.out.println("CHOOSE WHAT YOU WOULD LIKE TO ORDER:");
                        System.out.println("1: Vodka\n2: Whiskey\n3: Rum\n4: Red Wine\n5: White Wine\n6: Beer\n7: Leave bar");
                        int drinkChoice = input.nextInt();
                        switch(drinkChoice){
                            case 1:
                                player1.increaseIntoxicationLevel(vodka.getIntoxicationIncrease());
                                break;
                            case 2:
                                player1.increaseIntoxicationLevel(whiskey.getIntoxicationIncrease());
                                break;
                            case 3:
                                player1.increaseIntoxicationLevel(rum.getIntoxicationIncrease());
                                break;
                            case 4:
                                player1.increaseIntoxicationLevel(redWine.getIntoxicationIncrease());
                                break;
                            case 5:
                                player1.increaseIntoxicationLevel(whiteWine.getIntoxicationIncrease());
                                break;
                            case 6:
                                player1.increaseIntoxicationLevel(beer.getIntoxicationIncrease());
                                break;
                            case 7:
                                inBar = false;
                                break;
                            default:
                                System.out.println("Invalid choice. Input a number.");
                                break;
                        }
                        if(inBar){
                            if(player1.calcIntoxication()){
                                System.out.println("You died.");
                                return;
                            }
                            else {
                                System.out.println("You're still alive!");
                            }
                        }
                    }
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
            
        }
        input.close(); 
    }
}