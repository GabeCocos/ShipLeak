//Bot class. Only cares for the probability each box has a leak, and if it already found a leak (only to be used for bots 8 & 9).
public class Bot {
    double [][] Probabilities;
    Box FoundLeak;
    //Constructors. None of them should be used except the last one.
    public Bot() {
        Probabilities = new double[50][50];
        FoundLeak = null;
    }
    public Bot(int Dimension) {
        Probabilities = new double[Dimension][Dimension];
        FoundLeak = null;
    }
    public Bot(Bot Input) {
        Probabilities = Input.Probabilities.clone();
        FoundLeak = Input.FoundLeak;
    }
    //Takes a ship and starting location as input and initializes probabilities based off of that.
    public Bot(Ship InputShip, Box Start) {
        int Length = InputShip.Length;
        Probabilities = new double[Length][Length];
        double Probability = 0.0;
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                if (InputShip.Graph[r][c].open) {
                    Probability += 1.0;
                } 
            }
        }
        Probability = 1.0/(Probability-1);
        //Remove one because the bot doesn't start on a leak..
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                if (InputShip.Graph[r][c].open) {
                    Probabilities[r][c] = Probability;
                } 
            }
        }
        //Double should initialize to 0, so we only need to change for open boxes.
        Probabilities[Start.row][Start.col] = 0.0;
        FoundLeak = null;
    }
    //Test method. Not to be used.
    private static void ChangeBot(Bot InputBot) {
        InputBot.Probabilities[0][0] = 5.0;
    }
    //Helper method to easily set the probabilities of the bot's search area. Since it only bothers with areas the bot thinks
    //might have a leak, the bot's current location is safe.
    public void SetArea(Box[][] SearchArea, double InputSet) {
        Box TempBox;
        for (int r = 0; r < SearchArea.length; r++) {
            for (int c = 0; c < SearchArea[r].length; c++) {
                if (SearchArea[r][c] != null) {
                    TempBox = SearchArea[r][c];
                    if (Probabilities[TempBox.row][TempBox.col] > 0.0) {
                        Probabilities[TempBox.row][TempBox.col] = InputSet;
                    }
                }
            }
        }
    }
    //Restores temporary values.
    public void Restore() {
        double PossibleLeaks = 0.0;
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                if (Probabilities[r][c] > Main.IGNORE_THRESHOLD || Probabilities[r][c] < 0.0) {
                    PossibleLeaks += 1.0;
                } 
            }
        }
        double Probability = (1.0/PossibleLeaks);
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                if (Probabilities[r][c] > Main.IGNORE_THRESHOLD || Probabilities[r][c] < 0.0) {
                    Probabilities[r][c] = Probability;
                } 
            }
        }
    }
    //Forcibly resets probabilities back to something sane.
    public void Normalize() {
        double sum = 0;
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                sum += Probabilities[r][c];
            }
        }
        // Normalize each probability by dividing by the total sum
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                Probabilities[r][c] /= sum;
            }
        }
    }
    //Print method. Used to figure out where probability calculations went wrong.
    public void Print() {
        for (int r = 0; r < Probabilities.length; r++) {
            for (int c = 0; c < Probabilities[r].length; c++) {
                System.out.print(Probabilities[r][c]+" ");
                //System.out.print(Ship[y][x].open + "    ");
            }
            System.out.println("");
        }
        System.out.println("");
    }
    //Testing. Ignore this.
    public static void main(String[] args) {
        Bot TestBot = new Bot(5);
        TestBot.Print();
        ChangeBot(TestBot);
        TestBot.Print();
        System.out.println(Main.IGNORE_THRESHOLD);
    }
}
