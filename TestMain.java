//Main class written solely for the bonus part of the project.
import java.util.LinkedList;
import java.util.Random;
public class TestMain {
    static int DIMENSION = 50;
    static double PROBABILITY = 0.9;
    static int TESTNUM = 10000;
    static int BOATTESTNUM = 100;
    //Constants put up here for easy access and change. Also so that I can dump them in methods without putting them as inputs.
    //Bot 1 doing work.
    private static boolean Bot1Work (Boat Input_Boat, Box InputBot) {
        //I consider time start to be after boat generation/initialization, since this is about pathing performance.
        int BotStep = 0;
        Path BotPath = Input_Boat.Bot1Pathing(InputBot);
        if (BotPath == null) {
            return false;
        }
        int BotDone = 0;
        //Input_Boat.printBoat();
        while (BotDone == 0) {
            InputBot = BotPath.Steps.get(BotStep+1);
            BotDone = Input_Boat.Turn(InputBot, PROBABILITY, 1);
            //System.out.println("Current coordinates: "+InputBot.row+", "+InputBot.col);
            BotStep++;
        }
        //Traverses the initial path calculated.
        if (BotDone != 1) {
            return false;
        }
        return true;
    }
    //Bot 2 doing work.
    private static boolean Bot2Work (Boat Input_Boat, Box InputBot) {
        Path BotPath = Input_Boat.Bot1Pathing(InputBot);
        if (BotPath == null) {
            return false;
        }
        int BotDone = 0;
        int PathDistance = 1;
        //Distinct from BotStep because this is used for the actual navigation, and changes if path needs to be reset. Starts at 1
        //because 0 is the starting box.
        //System.out.println(BotPath.Steps.peek().row+", "+BotPath.Steps.peek().col);
        while (BotDone == 0) {
            InputBot = BotPath.Steps.get(PathDistance);
            BotDone = Input_Boat.Turn(InputBot, PROBABILITY, 2);
            //System.out.println(Input_Boat.FireNeighborList.size());
            //System.out.println("Current coordinates: "+InputBot.row+", "+InputBot.col);
            if (!Input_Boat.Bot1Recheck(PathDistance, BotPath) && BotDone == 0) {
                BotPath = Input_Boat.Bot1Pathing(InputBot);
                PathDistance = 0;
                //PathDistance will be incremented at the end of the loop, so this is effectively re-initializing it.
            }
            //The shortest path isn't exactly going to change unless part of that path gets set on fire, which this checks for.
            //So I don't actually need to re-plan the shortest path because that'll still be the same.
            //System.out.println("Current coordinates: "+InputBot.row+", "+InputBot.col);
            if (BotPath == null && BotDone == 0) {
                BotDone = 3;
                return false;
            }
            PathDistance++;
        }
        if (BotDone != 1) {
            return false;
        }
        return true;
    }
    //Bot 3 doing work.
    private static boolean Bot3Work (Boat Input_Boat, Box InputBot) {
        Path BotPath = Input_Boat.Bot3Pathing(InputBot);
        if (BotPath == null) {
            return false;
        }
        int BotDone = 0;
        int PathDistance = 1;
        boolean RiskFree = true;
        //Keeps track of if there's a fire-neighbor free path so that the bot isn't constantly trying to revert back to Strategy 3.
        while (BotDone == 0) {
            InputBot = BotPath.Steps.get(PathDistance);
            BotDone = Input_Boat.Turn(InputBot, PROBABILITY, 3);
            //System.out.println("Current coordinates: "+InputBot.row+", "+InputBot.col);
            if (RiskFree && !Input_Boat.Bot3Recheck(PathDistance, BotPath)) {
                BotPath = Input_Boat.Bot3Pathing(InputBot);
                PathDistance = 0;
            }
            if (!RiskFree && !Input_Boat.Bot1Recheck(PathDistance, BotPath)) {
                BotPath = Input_Boat.Bot1Pathing(InputBot);
                PathDistance = 0;
                if (BotPath == null) {
                    BotDone = 3;
                    return false;
                }
            }
            if (BotPath == null) {
                BotPath = Input_Boat.Bot1Pathing(InputBot);
                PathDistance = 0;
                RiskFree = false;
                if (BotPath == null) {
                    return false;
                }
            }
            //Changes to Bot 2's strategy as specified in the scenario that there is no path that Strategy 3 normally allows. If
            //Bot 2's strategy fails to find something, then no path is possible.
            PathDistance++;
        }
        if (BotDone != 1) {
            return false;
        }
        return true;
    }
    //Bot 4 doing work.
    private static boolean Bot4Work (Boat Input_Boat, Box InputBot) {
        Path BotPath = Input_Boat.Bot4Pathing(InputBot);
        if (BotPath == null) {
            BotPath = Input_Boat.Bot1Pathing(InputBot);
            if (BotPath == null) {
                return false;
            }
        }
        int BotDone = 0;
        int PathDistance = 1;
        while (BotDone == 0) {
            InputBot = BotPath.Steps.get(PathDistance);
            BotDone = Input_Boat.Turn(InputBot, PROBABILITY, 4);
            //System.out.println("Current coordinates: "+InputBot.row+", "+InputBot.col);
            if (BotPath.Steps.isEmpty()) {
                BotPath = Input_Boat.Bot1Pathing(InputBot);
                PathDistance = 1;
            }
            //Resort to strategy 1 if unable to advance.
            if (BotPath == null) {
                return false;
            }
            PathDistance++;
        }
        if (BotDone != 1) {
            return false;
        }
        return true;
    }
    public static void main(String[] args) {
        Boat Boat1;
        Boat Boat2;
        Boat Boat3;
        Boat Boat4;
        Boat TempBoat;
        int TempBoatScore;
        Boat BestBoat = new Boat(10);
        int BestBoatScore = 0;
        Random RNG = new Random();
        int RandNum;
        Box Bot1Box;
        Box Bot2Box;
        Box Bot3Box;
        Box Bot4Box;
        for (int i = 0; i < TESTNUM; i++) {
            System.out.println("Boat "+i+":");
            TempBoat = new Boat(DIMENSION);
            TempBoatScore = 0;
            for (int j = 0; j < BOATTESTNUM; j++) {
                System.out.println("Iteration "+j+":");
                Boat1 = new Boat(TempBoat);
                Boat2 = new Boat(TempBoat);
                Boat3 = new Boat(TempBoat);
                Boat4 = new Boat(TempBoat);
                Boat1.FirstBurn();
                Boat1.MakeButton();
                Boat2.FirstBurn();
                Boat2.MakeButton();
                Boat3.FirstBurn();
                Boat3.MakeButton();
                Boat4.FirstBurn();
                Boat4.MakeButton();
                RandNum = RNG.nextInt(Boat1.OpenList.size());
                //The size of the openlist should remain the same, since it's virtually the same boat but 2 different boxes removed.
                Bot1Box = Boat1.Graph[Boat1.OpenList.get(RandNum).row][Boat1.OpenList.get(RandNum).col];
                Bot2Box = Boat2.Graph[Boat2.OpenList.get(RandNum).row][Boat2.OpenList.get(RandNum).col];
                Bot3Box = Boat3.Graph[Boat3.OpenList.get(RandNum).row][Boat3.OpenList.get(RandNum).col];
                Bot4Box = Boat4.Graph[Boat4.OpenList.get(RandNum).row][Boat4.OpenList.get(RandNum).col];
                if (Bot1Work(Boat1, Bot1Box)) {
                    TempBoatScore++;
                }
                if (Bot2Work(Boat2, Bot2Box)) {
                    TempBoatScore++;
                }
                if (Bot3Work(Boat3, Bot3Box)) {
                    TempBoatScore++;
                }
                if (Bot4Work(Boat4, Bot4Box)) {
                    TempBoatScore++;
                }
            }
            if (TempBoatScore > BestBoatScore) {
                BestBoat = new Boat(TempBoat);
                BestBoatScore = TempBoatScore;
            }
        }
        BestBoat.ButtonBox = new Box(DIMENSION, DIMENSION);
        //Need to make a bogus buttonbox so printBoat works properly.
        BestBoat.printBoat();
        System.out.println(BestBoatScore);
    }
}