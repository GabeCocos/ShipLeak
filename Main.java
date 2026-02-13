public class Main {
    static final int DIMENSION = 50;
    static final int RADIUS = 15;
    static final int TESTNUM = 100;
    static final int BOT_NUM = 9;
    static final double PROBABILITY = 0.9;
    static final double IGNORE_THRESHOLD = (1.0/(50.0*50.0));
    //If the probability somehow dips to below the chance of picking that box out of the ship, then we can probably ignore it.
    //Constants put up here for easy access and change. Also so that I can dump them in methods without putting them as inputs.
    
    //Bot 1 doing work.
    private static void Bot1Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot1Box = Input_Ship.BotStart;
        Bot Bot1 = new Bot(Input_Ship, Bot1Box);
        Path BotPath = Input_Ship.Bot1Find(Bot1Box, Bot1);
        //System.out.println(Input_Ship.OpenList.size());
        //Input_Ship.printShip();
        while (!Bot1Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot1Box = BotPath.Steps.get(i);
                if (Bot1Box.leak) {
                    break;
                }
                else {
                    Bot1.Probabilities[Bot1Box.row][Bot1Box.col] = 0.0;
                }
                //This is done before the bot steps increment so the increment in the while loop doesn't need an additional check.
                BotStep++;
            }
            BotPath = Input_Ship.Bot1Find(Bot1Box, Bot1);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates] = (EndTime-StartTime);
        BotSteps[Iterates] = BotStep;
        System.out.println("Bot 1: "+BotStep+" steps, time was "+BotTimes[Iterates]+" miliseconds.");
    }
    //Bot 2 doing work.
    private static void Bot2Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot2Box = Input_Ship.BotStart;
        Bot Bot2 = new Bot(Input_Ship, Bot2Box);
        Path BotPath = Input_Ship.Bot2Find(Bot2Box, Bot2);
        //Input_Ship.printShip();
        while (!Bot2Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot2Box = BotPath.Steps.get(i);
                if (Bot2Box.leak) {
                    break;
                }
                else {
                    Bot2.Probabilities[Bot2Box.row][Bot2Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot2Find(Bot2Box, Bot2);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM)] = BotStep;
        System.out.println("Bot 2: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM)]+" miliseconds.");
    }
    //Bot 3 doing work.
    private static void Bot3Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot3Box = Input_Ship.BotStart;
        Bot Bot3 = new Bot(Input_Ship, Bot3Box);
        Path BotPath = Input_Ship.Bot2Find(Bot3Box, Bot3);
        //Input_Ship.printShip();
        while (!Bot3Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot3Box = BotPath.Steps.get(i);
                if (Bot3Box.leak) {
                    break;
                }
                else {
                    if (Bot3.Probabilities[Bot3Box.row][Bot3Box.col] != 0.0) {
                        Bot3.Probabilities[Bot3Box.row][Bot3Box.col] = 0.0;
                        Input_Ship.updateMultiBotProbabilities(Bot3, Bot3Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot3Find(Bot3Box, Bot3);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*2)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*2)] = BotStep;
        System.out.println("Bot 3: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*2)]+" miliseconds.");
    }
    //Bot 4 doing work.
    private static void Bot4Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot4Box = Input_Ship.BotStart;
        Bot Bot4 = new Bot(Input_Ship, Bot4Box);
        //Bot4.Print();
        Path BotPath = Input_Ship.Bot4Find(Bot4Box, Bot4);
        //Input_Ship.printShip();
        while (!Bot4Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot4Box = BotPath.Steps.get(i);
                if (Bot4Box.leak) {
                    break;
                }
                else {
                    if (Bot4.Probabilities[Bot4Box.row][Bot4Box.col] != 0.0) {
                        Bot4.Probabilities[Bot4Box.row][Bot4Box.col] = 0.0;
                        Input_Ship.updateMultiBotProbabilities(Bot4, Bot4Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot4Find(Bot4Box, Bot4);
            //System.out.println("Current coordinates: "+Bot4Box.row+", "+Bot4Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*3)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*3)] = BotStep;
        System.out.println("Bot 4: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*3)]+" miliseconds.");
    }
    //Bot 5 doing work.
    private static void Bot5Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot5Box = Input_Ship.BotStart;
        Bot Bot5 = new Bot(Input_Ship, Bot5Box);
        Path BotPath = Input_Ship.Bot5Find(Bot5Box, Bot5);
        //Input_Ship.printShip();
        while (!Bot5Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot5Box = BotPath.Steps.get(i);
                if (Bot5Box.leak) {
                    break;
                }
                else {
                    Bot5.Probabilities[Bot5Box.row][Bot5Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot5Find(Bot5Box, Bot5);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        Input_Ship.Graph[Bot5Box.row][Bot5Box.col].leak = false;
        Bot5.Probabilities[Bot5Box.row][Bot5Box.col] = 0.0;
        Bot5.Restore();
        //Close the leak and return all of the temp values to normal.
        BotPath = Input_Ship.Bot1Find(Input_Ship.Graph[Bot5Box.row][Bot5Box.col], Bot5);
        while (!Bot5Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot5Box = BotPath.Steps.get(i);
                if (Bot5Box.leak) {
                    break;
                }
                else {
                    Bot5.Probabilities[Bot5Box.row][Bot5Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot1Find(Bot5Box, Bot5);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*4)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*4)] = BotStep;
        System.out.println("Bot 5: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*4)]+" miliseconds.");
    }
    //Bot 6 doing work.
    private static void Bot6Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot6Box = Input_Ship.BotStart;
        Bot Bot6 = new Bot(Input_Ship, Bot6Box);
        Path BotPath = Input_Ship.Bot6Find(Bot6Box, Bot6);
        //Input_Ship.printShip();
        while (!Bot6Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot6Box = BotPath.Steps.get(i);
                if (Bot6Box.leak) {
                    break;
                }
                else {
                    Bot6.Probabilities[Bot6Box.row][Bot6Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot6Find(Bot6Box, Bot6);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        Bot6Box.leak = false;
        Bot6.Probabilities[Bot6Box.row][Bot6Box.col] = 0.0;
        Bot6.Restore();
        BotPath = Input_Ship.Bot2Find(Bot6Box, Bot6);
        //Bot6.Print();
        while (!Bot6Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot6Box = BotPath.Steps.get(i);
                if (Bot6Box.leak) {
                    break;
                }
                else {
                    Bot6.Probabilities[Bot6Box.row][Bot6Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot2Find(Bot6Box, Bot6);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*5)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*5)] = BotStep;
        System.out.println("Bot 6: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*5)]+" miliseconds.");
    }
    //Bot 7 doing work. Since the bot doesn't account for multiple leaks in its probability calculations the bot's basically just
    //Bot 3 doing the same job twice.
    private static void Bot7Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot7Box = Input_Ship.BotStart;
        Bot Bot7 = new Bot(Input_Ship, Bot7Box);
        Path BotPath = Input_Ship.Bot3Find(Bot7Box, Bot7);
        while (!Bot7Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot7Box = BotPath.Steps.get(i);
                if (Bot7Box.leak) {
                    break;
                }
                else {
                    if (Bot7.Probabilities[Bot7Box.row][Bot7Box.col] != 0.0) {
                        Bot7.Probabilities[Bot7Box.row][Bot7Box.col] = 0.0;
                        Input_Ship.updateProbBotProbabilities(Bot7, Bot7Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot3Find(Bot7Box, Bot7);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        Bot7Box.leak = false;
        Bot7.Probabilities[Bot7Box.row][Bot7Box.col] = 0.0;
        BotPath = Input_Ship.Bot3Find(Bot7Box, Bot7);
        //Bot7.Print();
        while (!Bot7Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot7Box = BotPath.Steps.get(i);
                if (Bot7Box.leak) {
                    break;
                }
                else {
                    Bot7.Probabilities[Bot7Box.row][Bot7Box.col] = 0.0;
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot3Find(Bot7Box, Bot7);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*6)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*6)] = BotStep;
        System.out.println("Bot 7: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*6)]+" miliseconds.");
    }
    //Bot 8 doing work.
    private static void Bot8Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot8Box = Input_Ship.BotStart;
        Bot Bot8 = new Bot(Input_Ship, Bot8Box);
        Path BotPath = Input_Ship.Bot8Find(Bot8Box, Bot8);
        //Input_Ship.printShip();
        while (!Bot8Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot8Box = BotPath.Steps.get(i);
                if (Bot8Box.leak) {
                    break;
                }
                else {
                    if (Bot8.Probabilities[Bot8Box.row][Bot8Box.col] != 0.0) {
                        Bot8.Probabilities[Bot8Box.row][Bot8Box.col] = 0.0;
                        Input_Ship.updateMultiBotProbabilities(Bot8, Bot8Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot8Find(Bot8Box, Bot8);
            //System.out.println("Current coordinates: "+Bot8Box.row+", "+Bot8Box.col);
            BotStep++;
        }
        Bot8Box.leak = false;
        Bot8.Probabilities[Bot8Box.row][Bot8Box.col] = 0.0;
        Bot8.Restore();
        BotPath = Input_Ship.Bot3Find(Bot8Box, Bot8);
        while (!Bot8Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot8Box = BotPath.Steps.get(i);
                if (Bot8Box.leak) {
                    break;
                }
                else {
                    if (Bot8.Probabilities[Bot8Box.row][Bot8Box.col] != 0.0) {
                        Bot8.Probabilities[Bot8Box.row][Bot8Box.col] = 0.0;
                        Input_Ship.updateProbBotProbabilities(Bot8, Bot8Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot3Find(Bot8Box, Bot8);
            //System.out.println("Current coordinates: "+Bot8Box.row+", "+Bot8Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*7)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*7)] = BotStep;
        System.out.println("Bot 8: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*7)]+" miliseconds.");
    }
    //Bot 9 doing work.
    private static void Bot9Work (Ship Input_Ship, long[] BotTimes, int[] BotSteps, int Iterates) {
        long StartTime = System.currentTimeMillis();
        int BotStep = 0;
        Box Bot9Box = Input_Ship.BotStart;
        Bot Bot9 = new Bot(Input_Ship, Bot9Box);
        Path BotPath = Input_Ship.Bot9Find(Bot9Box, Bot9);
        //Input_Ship.printShip();
        while (!Bot9Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot9Box = BotPath.Steps.get(i);
                if (Bot9Box.leak) {
                    break;
                }
                else {
                    if (Bot9.Probabilities[Bot9Box.row][Bot9Box.col] != 0.0) {
                        Bot9.Probabilities[Bot9Box.row][Bot9Box.col] = 0.0;
                        Input_Ship.updateMultiBotProbabilities(Bot9, Bot9Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot9Find(Bot9Box, Bot9);
            //System.out.println("Current coordinates: "+Bot9Box.row+", "+Bot9Box.col);
            BotStep++;
        }
        Bot9Box.leak = false;
        Bot9.Probabilities[Bot9Box.row][Bot9Box.col] = 0.0;
        Bot9.Restore();
        BotPath = Input_Ship.Bot4Find(Bot9Box, Bot9);
        while (!Bot9Box.leak) {
            for (int i = 0; i < BotPath.Steps.size(); i++) {
                Bot9Box = BotPath.Steps.get(i);
                if (Bot9Box.leak) {
                    break;
                }
                else {
                    if (Bot9.Probabilities[Bot9Box.row][Bot9Box.col] != 0.0) {
                        Bot9.Probabilities[Bot9Box.row][Bot9Box.col] = 0.0;
                        Input_Ship.updateProbBotProbabilities(Bot9, Bot9Box, false, false);
                    }
                }
                BotStep++;
            }
            BotPath = Input_Ship.Bot4Find(Bot9Box, Bot9);
            //System.out.println("Current coordinates: "+Bot1Box.row+", "+Bot1Box.col);
            BotStep++;
        }
        long EndTime = System.currentTimeMillis();
        BotTimes[Iterates+(TESTNUM*8)] = (EndTime-StartTime);
        BotSteps[Iterates+(TESTNUM*8)] = BotStep;
        System.out.println("Bot 9: "+BotStep+" steps, time was "+BotTimes[Iterates+(TESTNUM*8)]+" miliseconds.");
    }
    public static void main(String[] args) {
        Ship OriginalShip;
        Ship TempShip;
        long[] BotTimes = new long[TESTNUM*BOT_NUM];
        int[] BotSteps = new int[TESTNUM*BOT_NUM];
        for (int i = 0; i < TESTNUM; i++) {
            System.out.println("Iteration "+i+":");
            OriginalShip = new Ship(DIMENSION);
            TempShip = new Ship(OriginalShip);
            //For the sake of fairness, all bots will start in identical ships, leaks, and locations.
            //Would make them all start on the same ship, but I don't know how to do that without sharing computation time.
            //Rather than making several copies so each bot has a ship simultaneously I'm just making a single template and cloning
            //it as needed so I don't have to write as many different ship variables into existence.
            System.out.println("Initial Coordinates: "+TempShip.BotStart.row+", "+TempShip.BotStart.col);
            //TempShip.printShip();
            Bot1Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot2Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot3Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot4Work(TempShip, BotTimes, BotSteps, i);
            OriginalShip.MakeLeak();
            //Make a leak in the original template so that bots 5 and after have identical leak locations.
            //OriginalShip.printShip();
            TempShip = new Ship(OriginalShip);
            Bot5Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot6Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot7Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot8Work(TempShip, BotTimes, BotSteps, i);
            TempShip = new Ship(OriginalShip);
            Bot9Work(TempShip, BotTimes, BotSteps, i);
            //Ship1.printShip();
            //System.gc();
            //System.out.println("Initial Coordinates: "+Bot2Box.row+", "+Bot2Box.col);
        }
        long BotTimeTotals[] = new long[BOT_NUM];
        long BotTimeMax[] = new long[BOT_NUM];
        int[] BotStepTotal = new int[BOT_NUM];
        int[] BotStepMax = new int[BOT_NUM];
        //Same reason as the ship templates. Less need to manage 9 different variables for each bot.
        for (int i = 0; i < BOT_NUM; i ++) {
            for (int j = (i*TESTNUM); j < (i*TESTNUM)+TESTNUM; j++) {
                BotTimeTotals[i] += BotTimes[j];
                BotStepTotal[i] += BotSteps[j];
                if (BotTimes[j] > BotTimeMax[i]) {
                    BotTimeMax[i] = BotTimes[j];
                }
                if (BotSteps[j] > BotStepMax[i]) {
                    BotStepMax[i] = BotSteps[j];
                }
            }
        }
        //Since I changed the recording so that each bot would record in a specific area, I can then get the data from that area
        //to summarize a specific bot.
        //System.out.println(Bot1Times[TestNum]);
        for (int i = 0; i < BOT_NUM; i++) {
            System.out.println("Bot "+(i+1)+ " total time was "+(BotTimeTotals[i])+" miliseconds");
            System.out.println("Bot "+(i+1)+ " average time was "+(BotTimeTotals[i]/TESTNUM)+" miliseconds");
            System.out.println("Bot "+(i+1)+ " max time was "+(BotTimeMax[i])+" miliseconds");
            System.out.println("Bot "+(i+1)+ " total steps was "+(BotStepTotal[i])+" time-steps");
            System.out.println("Bot "+(i+1)+ " average steps was "+(BotStepTotal[i]/TESTNUM)+" time-steps");
            System.out.println("Bot "+(i+1)+ " max steps was "+(BotStepMax[i])+" time-steps");
        }
        long TimeTotal = 0;
        for (int i = 0; i < BOT_NUM; i++) {
            TimeTotal += BotTimeTotals[i];
        }
        System.out.println("Total time was "+TimeTotal+" miliseconds");
        //Report performance statistics.
    }
}
