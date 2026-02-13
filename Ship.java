import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.List;
//Will need increasing lists for opening and planning moves.

public class Ship {
    Box[][] Graph;
    int Length;
    Box BotStart;
    ArrayList<Box> OpenList;
    //Class variables so each instance of the Ship can keep track of things by itself.
    public Ship () {
        Graph = new Box[5][5];
        Length = 5;       
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                Graph[r][c] = new Box(r, c);
            }
        }
    }
    //Standard constructor, makes input-sized Ship and initializes it by opening, setting the bot start locations, and putting
    //the Leak somewhere outside of the bot's start area.
    public Ship (int Dimension) {
        Graph = new Box[Dimension][Dimension]; 
        Length = Dimension;       
        for (int r = 0; r < Dimension; r++) {
            for (int c = 0; c < Dimension; c++) {
                Graph[r][c] = new Box(r, c);
            }
        }
        OpenList = new ArrayList<Box>(0);
        Open();
        Random RNG = new Random();
        int RandNum = RNG.nextInt(OpenList.size());
        BotStart = OpenList.get(RandNum);
        Box[][] BotStartArea = SearchArea(BotStart); 
        for (int r = 0; r < BotStartArea.length; r++) {
            for (int c = 0; c < BotStartArea[r].length; c++) {
                if (BotStartArea[r][c] != null && BotStartArea[r][c].open) {
                    OpenList.remove(BotStartArea[r][c]);
                }
            }
        }
        //Removes the area around the starting bot location as valid candidates for the leak to be.
        MakeLeak();
    }
    //Constructor to allow me to functionally clone Ships. Allows fair testing of bots.
    public Ship (Ship Input) {
        Length = Input.Length;
        Graph = new Box[Length][Length];
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                Graph[r][c] = new Box((Input.Graph[r][c]));
            }
        }
        Box Temp;
        OpenList = new ArrayList<Box>(0);
        for (int i = 0; i < Input.OpenList.size(); i++) {
            Temp = Input.OpenList.get(i);
            OpenList.add(Graph[Temp.row][Temp.col]);
        }
        BotStart = Graph[Input.BotStart.row][Input.BotStart.col];
    }
    //Function to print out the state of the Ship. Only recognizes bot start location, not current.
    public void printShip() {
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                if (Graph[r][c].leak) {
                    System.out.print("L ");
                }
                else if (Graph[r][c].equals(BotStart)) {
                    System.out.print("B ");
                }
                else if (Graph[r][c].open) {
                    System.out.print("O ");
                }
                else {
                    System.out.print("X ");
                }
                //System.out.print(Ship[y][x].open + "    ");
            }
            System.out.println("");
        }
        System.out.println("");
    }
    //Makes the cells of the ship open as specified in instructions.
    private void Open() {
        Random RNG = new Random();
        int RandNum = RNG.nextInt(Length);
        int RandNum2 = RNG.nextInt(Length);
        Graph[RandNum][RandNum2].open = true;
        ArrayList<Box> ToOpenList = new ArrayList<Box>(0);
        ToOpenList = addNeighbors(ToOpenList, Graph[RandNum][RandNum2]);
        //ToOpenList is the list of closed boxes to potentially open. OpenList is the list of boxes currently open.
        //OpenList exists so I can easily spawn things in random open cells.
        int Index = 0;
        while (!ToOpenList.isEmpty()) {
            RandNum = RNG.nextInt(ToOpenList.size());
            ToOpenList.get(RandNum).open = true;
            ToOpenList = addClosedNeighbors(ToOpenList, ToOpenList.get(RandNum));
            OpenList.add(ToOpenList.get(RandNum));
            ToOpenList.remove(RandNum);
            while (Index < ToOpenList.size()) {
                if (OpenNeighborCount(ToOpenList.get(Index)) > 1) {
                    ToOpenList.remove(Index);
                }
                else {
                    Index++;
                }
            }
            Index = 0;
        }
        //Opens the Ship square by square. Each time a box is opened, check that all closed cells in the list only have one open
        //neighbor.
        for (int i = 0; i < OpenList.size(); i++) {
            if (OpenNeighborCount(OpenList.get(i)) == 1) {
                ToOpenList.add(OpenList.get(i));
            }
        }
        int DeadEndCount = ToOpenList.size()/2;
        //System.out.println(ToOpenList.size());
        Index = 0;
        //int Count = 0;
        Box TempBox;
        ArrayList<Box> TempList = new ArrayList<Box>();
        while (ToOpenList.size() > DeadEndCount) {
            TempBox = OpenRandomNeighbor(ToOpenList.get(RNG.nextInt(ToOpenList.size())));
            addOpenNeighbors(TempList, TempBox);
            ToOpenList.removeAll(TempList);
            TempList.clear();
            //Count++;
        }
        //System.out.println(Count);
        //Expands half of the dead ends identified at the end of Ship generation.
    }
    //Used only for the initial open.
    public ArrayList<Box> addNeighbors(ArrayList<Box> InputList, Box InputBox) {
        if (InputBox.col-1 >= 0) {
            InputList.add(Graph[InputBox.row][InputBox.col-1]);
        }
        if (InputBox.col+1 < Length) {
            InputList.add(Graph[InputBox.row][InputBox.col+1]);
        }
        if (InputBox.row+1 < Length) {
            InputList.add(Graph[InputBox.row+1][InputBox.col]);
        }
        if (InputBox.row-1 >= 0) {
            InputList.add(Graph[InputBox.row-1][InputBox.col]);
        }
        return InputList;
    }
    //Adds closed neighbors of the box into the inputted arraylist, ToOpenList.
    public ArrayList<Box> addClosedNeighbors(ArrayList<Box> InputList, Box InputBox) {
        if (InputBox.col-1 >= 0 && !Graph[InputBox.row][InputBox.col-1].open && OpenNeighborCount(Graph[InputBox.row][InputBox.col-1]) == 1) {
            InputList.add(Graph[InputBox.row][InputBox.col-1]);
        }
        if (InputBox.col+1 < Length && !Graph[InputBox.row][InputBox.col+1].open && OpenNeighborCount(Graph[InputBox.row][InputBox.col+1]) == 1) {
            InputList.add(Graph[InputBox.row][InputBox.col+1]);
        }
        if (InputBox.row+1 < Length && !Graph[InputBox.row+1][InputBox.col].open && OpenNeighborCount(Graph[InputBox.row+1][InputBox.col]) == 1) {
            InputList.add(Graph[InputBox.row+1][InputBox.col]);
        }
        if (InputBox.row-1 >= 0 && !Graph[InputBox.row-1][InputBox.col].open && OpenNeighborCount(Graph[InputBox.row-1][InputBox.col]) == 1) {
            InputList.add(Graph[InputBox.row-1][InputBox.col]);
        }
        return InputList;
    }
    //Used to remove boxes that already had a dead end neighbor removed while opening.
    public ArrayList<Box> addOpenNeighbors(ArrayList<Box> InputList, Box InputBox) {
        if (InputBox.col-1 >= 0 && Graph[InputBox.row][InputBox.col-1].open) {
            InputList.add(Graph[InputBox.row][InputBox.col-1]);
        }
        if (InputBox.col+1 < Length && Graph[InputBox.row][InputBox.col+1].open) {
            InputList.add(Graph[InputBox.row][InputBox.col+1]);
        }
        if (InputBox.row+1 < Length && Graph[InputBox.row+1][InputBox.col].open) {
            InputList.add(Graph[InputBox.row+1][InputBox.col]);
        }
        if (InputBox.row-1 >= 0 && Graph[InputBox.row][InputBox.col].open) {
            InputList.add(Graph[InputBox.row-1][InputBox.col]);
        }
        return InputList;
    }
    //Counts open neighbors of the input box. Used for initial opening.
    public int OpenNeighborCount(Box InputBox) {
        int Count = 0;
        if (InputBox.col-1 >= 0 && Graph[InputBox.row][InputBox.col-1].open) {
            Count++;
        }
        if (InputBox.col+1 < Length && Graph[InputBox.row][InputBox.col+1].open) {
            Count++;
        }
        if (InputBox.row+1 < Length && Graph[InputBox.row+1][InputBox.col].open) {
            Count++;
        }
        if (InputBox.row-1 >= 0 && Graph[InputBox.row-1][InputBox.col].open) {
            Count++;
        }
        return Count;
    }
    //Opens random neighbor by making an internal arraylist to randomly access once. Probably inefficient, but fair method
    //that only has to run once each time.
    public Box OpenRandomNeighbor(Box InputBox) {
        ArrayList<Box> ClosedNeighbors = new ArrayList<Box>(0);
        if (InputBox.col-1 >= 0 && !Graph[InputBox.row][InputBox.col-1].open) {
            ClosedNeighbors.add(Graph[InputBox.row][InputBox.col-1]);
        }
        if (InputBox.col+1 < Length && !Graph[InputBox.row][InputBox.col+1].open) {
            ClosedNeighbors.add(Graph[InputBox.row][InputBox.col+1]);
        }
        if (InputBox.row+1 < Length && !Graph[InputBox.row+1][InputBox.col].open) {
            ClosedNeighbors.add(Graph[InputBox.row+1][InputBox.col]);
        }
        if (InputBox.row-1 >= 0 && !Graph[InputBox.row-1][InputBox.col].open) {
            ClosedNeighbors.add(Graph[InputBox.row-1][InputBox.col]);
        }
        Random RNG = new Random();
        int RandNum = RNG.nextInt(ClosedNeighbors.size());
        ClosedNeighbors.get(RandNum).open = true;
        OpenList.add(ClosedNeighbors.get(RandNum));
        return ClosedNeighbors.get(RandNum);
    }
    //Randomly picks a box from OpenList to make the leak.
    protected void MakeLeak() {
        Random RNG = new Random();
        int RandNum = RNG.nextInt(OpenList.size());
        Box LeakBox = OpenList.get(RandNum);
        LeakBox.leak = true;
        OpenList.remove(RandNum);
        //Remove leak from the open list so we don't put a leak on top of a leak. This is important for the sake of the multiple leaks.
    }
    //The following are all helper methods to return a specific direction. They all return null if the direction is invalid.
    public Box BoxLeft(Box InputBox) {
        if (InputBox.col-1 >= 0) {
            return Graph[InputBox.row][InputBox.col-1];
        }
        return null;
    }
    public Box BoxRight(Box InputBox) {
        if (InputBox.col+1 < Length) {
            return Graph[InputBox.row][InputBox.col+1];
        }
        return null;
    }
    public Box BoxUp(Box InputBox) {
        if (InputBox.row-1 >= 0) {
            return Graph[InputBox.row-1][InputBox.col];
        }
        return null;
    }
    public Box BoxDown(Box InputBox) {
        if (InputBox.row+1 < Length) {
            return Graph[InputBox.row+1][InputBox.col];
        }
        return null;
    }
    //Returns the 2D array of boxes that the bot detector can reach. Out of reach and closed areas are null.
    public Box[][] SearchArea (Box StartBox) {
        Box[][] Output = new Box[(2*Main.RADIUS)+1][(2*Main.RADIUS)+1];
        int OutputRow = 0;
        int OutputCol = 0;
        for (int r = StartBox.row - Main.RADIUS; r <= StartBox.row + Main.RADIUS; r++) {
            for (int c = StartBox.col - Main.RADIUS; c <= StartBox.col + Main.RADIUS; c++) {
                if (r >= 0 && r < Length && c >= 0 && c < Length && Graph[r][c].open) {
                    Output[OutputRow][OutputCol] = Graph[r][c];
                }
                else {
                    Output[OutputRow][OutputCol] = null;
                }
                OutputCol++;
            }
            OutputCol = 0;
            OutputRow++;
        }
        return Output;
    }
    //Returns the amount of boxes that the bot thinks might contain a leak in the search area. Mostly used for custom strategy.
    private int PossibleLeakNum (Bot InputBot, Box[][] SearchArea) {
        int Output = 0;
        Box TempBox;
        for (int r = 0; r < SearchArea.length; r++) {
            for (int c = 0; c < SearchArea[r].length; c++) {
                if (SearchArea[r][c] != null) {
                    TempBox = SearchArea[r][c];
                    if (InputBot.Probabilities[TempBox.row][TempBox.col] > 0.0) {
                        Output++;
                    }
                    //Since coordinates are stored in the box, I can access their location in the probability grid directly
                    //this way.
                }
                //There's no point evaluating the most possible leaks for an area when the center of it isn't accessible anyways.
            }
        }
        return Output;
    }
    //Calculates straight distances for places the bot thinks might have a leak.
    private double[][] FindDistances (Box StartBox, Bot InputBot) {
        double[][] Output = new double[Length][Length];
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                if (Graph[r][c].open && InputBot.Probabilities[r][c] > 0.0) {
                    Output[r][c] = BoxDistance(StartBox, Graph[r][c]);
                }
                else {
                    Output[r][c] = Length*3;
                }
            }
        }
        return Output;
    }
    //Standard decision process for bots. Looks for the maximum probability, then minimum distance, in that order. In case of ties,
    //break randomly.
    public Box FindClosest (Box StartBox, Bot InputBot) {
        double ShortestDistance = Length*3;
        //Set the box and distance to well outside the ship so the first valid box inside the ship is now valid.
        double[][] Distances = FindDistances(StartBox, InputBot);
        Box Shortest = new Box(Length*3, Length*3);
        ArrayList<Box> Ties = new ArrayList<Box>();
        //Exists solely so that I can actually randomly break ties.
        double CurrentProbability = 0.0;
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                if (InputBot.Probabilities[r][c] > CurrentProbability) {
                    CurrentProbability = InputBot.Probabilities[r][c];
                    Shortest = Graph[r][c];
                    Ties = new ArrayList<Box>();
                    Ties.add(Graph[r][c]);
                }
                else if (InputBot.Probabilities[r][c] == CurrentProbability && Distances[r][c] < ShortestDistance) {
                    Shortest = Graph[r][c];
                    Ties = new ArrayList<Box>();
                    Ties.add(Graph[r][c]);
                }
                else if (InputBot.Probabilities[r][c] == CurrentProbability && Distances[r][c] == ShortestDistance) {
                    Ties.add(Graph[r][c]);
                }
            }
        }
        Random RNG = new Random();
        Shortest = Ties.get(RNG.nextInt(Ties.size()));
        return Shortest;
    }
    //Custom strategy. Look for places where the bot can strike out the most areas by detecting.
    public Box FindGreedy (Bot InputBot) {
        int NumCanLeak = 0;
        int Maximum = 0;
        Box MaximumBox;
        Box[][] Temp;
        ArrayList<Box> Ties = new ArrayList<Box>();
        //int[][] LeaksInArea = new int[Length][Length];
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                if (InputBot.Probabilities[r][c] > 0.0) {
                    Temp = SearchArea(Graph[r][c]);
                    NumCanLeak = PossibleLeakNum(InputBot, Temp);
                    if (NumCanLeak > Maximum) {
                        Maximum = NumCanLeak;
                        Ties = new ArrayList<Box>();
                        Ties.add(Graph[r][c]);
                    }
                    else if (NumCanLeak == Maximum) {
                        Ties.add(Graph[r][c]);
                    }
                    //LeaksInArea[r][c] = NumCanLeak;
                }
            }
        }
        /*for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                System.out.print(LeaksInArea[r][c]+"    ");
            }
            System.out.println();
        }*/
        Random RNG = new Random();
        MaximumBox = Ties.get(RNG.nextInt(Ties.size()));
        return MaximumBox;
    }
    //Helper method for determinalistic detectors. Only returns whether or not there's a leak in the inputted area.
    private boolean SearchFound (Box[][] SearchArea) {
        for (int r = 0; r < SearchArea.length; r++) {
            for (int c = 0; c < SearchArea[r].length; c++) {
                if (SearchArea[r][c] != null && SearchArea[r][c].leak) {
                    return true;
                }
            }
        }
        return false;
    }
    //Helper method for probalistic detectors. Only returns whether or not there's a leak sometimes.
    private boolean ProbDetector (Box Start) {
        ArrayList<Box> Leak = new ArrayList<Box>(0);
        //Used so that I can run the calculation once for each leak in the area.
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                if (Graph[r][c].leak) {
                    Leak.add(Graph[r][c]);
                }
            }
        }
        if (!Leak.isEmpty()) {
            Random RNG = new Random();
            for (int i = 0; i < Leak.size(); i++) {
                if (RNG.nextDouble() < Math.pow(Math.E, -Main.PROBABILITY*(BoxDistance(Leak.get(i), Start) - 1))) {
                    return true;
                }
                //The higher 2nd part is, the more likely the detector should beep. Therefore, the less likely nextDouble will
                //return a number higher than the 2nd part.
            }
        }
        return false;
    }
    //Helper method for distance calculations.
    private double BoxDistance (Box Box1, Box Box2) {
        return (Math.sqrt(Math.abs(Math.pow((Box1.row-Box2.row), 2) + Math.pow((Box1.col-Box2.col), 2))));
        //c^2 = a^2 + b^2, so c = sqrt(a^2+b^2).
    }
    //Deprecated.
    public void updateBotProbabilities(Box[][] shipGrid, Bot bot, Box botBox, int botStrategy, boolean senseLeak, boolean isSense) {
    	
    	switch (botStrategy) {
         case 1: case 2:
        	 updateDetBotProbabilities(shipGrid, bot, botBox, senseLeak, isSense);       	 
         case 3: case 4: case 7:
        	 updateProbBotProbabilities(bot, botBox, senseLeak, isSense);
         case 5: case 6:  
        	 updateMultiDetBotProbabilities(shipGrid, bot, botBox, senseLeak, isSense);
         case 8: case 9:
        	 updateMultiBotProbabilities(bot, botBox, senseLeak, isSense);
         default:
             throw new IllegalArgumentException("Invalid bot strategy.");
    	} 
    }
	/**
	 * Is a given cell in the vicinity of the bot cell
	 * @param cell
	 * @param botCell
	 * @param k - vicinity factor, where 2k+1 = searchRange
	 * @return
	 */
	private boolean inBotVicinity(Box cell, Box botCell, int k) {
		boolean isInVicinity = false;
		int xBot = botCell.row;
		int yBot = botCell.col;
		
		int xCell = cell.row;
		int yCell = cell.col;
		
		if (xCell>=0 && xCell < Length && yCell>=0 && yCell<Length &&
				(xCell<xBot-k || xCell >xBot+k) && (yCell<yBot-k || yCell >yBot+k)) {
			isInVicinity = true;
		}
		
		
		return isInVicinity;
		
	}
    

	/**
	 * Update deterministic bot probabilities
	 * Works for Bot1 and Bot2 strategies
	 * @param shipGrid
	 * @param bot
	 * @param botBox
	 * @param senseLeak
	 */
	private void updateDetBotProbabilities(Box[][] shipGrid, Bot bot, Box botBox, boolean leakDetected, boolean isSense) {
    	double[][] botProb = bot.Probabilities;

    	int botRange = Main.RADIUS;
     	//update probabilities based on not finding the leak in the bot cell
    	if (!isSense) {
    		
    		List<Box> possibleLeakCells = new ArrayList<Box>();
    		for (int i=0; i< shipGrid.length; i++) {
    			for (int j=0; j< shipGrid[i].length; i++) {
		    		if (botProb[i][j]>0 && (i!=botBox.row || j!= botBox.col)){
		    			possibleLeakCells.add(shipGrid[i][j]);
		    		}
    			}
    		}
    		//make the leak probabilities equally distributed (not necessary, but nice)
    		for (Box possibleLeakCell : possibleLeakCells) {
    			botProb[possibleLeakCell.row][possibleLeakCell.col] = 1/possibleLeakCells.size();
    		}
    		
			botProb[botBox.row][botBox.col] = 0.0;
			
    	}
        else {//update probabilities after sensing/detecting
	    	if (leakDetected) {
	    		//except for the bot cell (prob = 0), assign all cells in the bot vicinity a(n equal) leak probability. 
	    		//Cells outside of vicinity have a 0 leak probability.
	    		for (int i=0; i< shipGrid.length; i++) {
	    			for (int j=0; j< shipGrid[i].length; i++) {
	    				if (botBox.row==i && botBox.col==j) {
	    					botProb[botBox.row][botBox.col] = 0.0;
	    				}else {
	    					if (inBotVicinity(shipGrid[i][j], botBox, botRange) && shipGrid[i][j].open) {
	    						botProb[i][j] = 1.0/((2*botRange+1)*(2*botRange+1) -1 );
	    					}else {
	    						botProb[i][j] = 0.0;
	    					}
	    				}
	    			}
	    		}
	    		
	    	}else {//no leak detected
	    		//assign 0 probability to all cells in the botRange vicinity
	    		List<Box> possibleLeakCells = new ArrayList<Box>();
	    		for (int i=0; i< shipGrid.length; i++) {
	    			for (int j=0; j< shipGrid[i].length; i++) {
			    		if (inBotVicinity(shipGrid[i][j], botBox, botRange)) {
			    			botProb[i][j] = 0.0;
			    		}else if (botProb[i][j]>0){
			    			possibleLeakCells.add(shipGrid[i][j]);
			    		}
	    			}
	    		}
	    		//make the leak probabilities equally distributed (not necessary, but nice)
	    		for (Box possibleLeakCell : possibleLeakCells) {
	    			botProb[possibleLeakCell.row][possibleLeakCell.col] = 1/possibleLeakCells.size();
	    		}
	    	}
    	}
        bot.Normalize();
    }
    
    /**
     * Update probabilistic strategies probabilities
     * Bot 3 | Bot 4 | Bot 7
     * @param shipGrid
     * @param bot
     * @param botBox
     * @param beep  - is a beep heard?
     * @param isSense - are we updating probabilities after sensing or when the bot moves and does not find a leak in its cell?
     */
    public void updateProbBotProbabilities(Bot bot, Box botBox, boolean beep, boolean isSense) {
    	double[][] botProb = bot.Probabilities;
    	//update probabilities based on not finding the leak in the bot cell
    	if (!isSense) {
    		for (int i=0; i< Graph.length; i++) {
    			for (int j=0; j< Graph[i].length; j++) {
    				 if (botProb[i][j] > 0){//open cells but not the bot cell
       					botProb[i][j] = botProb[i][j]/(1-botProb[botBox.row][botBox.col]) ;
    				}
    			}
    		}
    	}
        else {//update probabilities after sensing/detecting
		    // P(no beep in i) = 1 - sumK (P(leak in k)*exp(-a* (d(i,k)-1)))
			double sumPLeak =  0.0;
				for (int i=0; i < Graph.length; i++) {
					for (int j=0; j < Graph[i].length; j++) {
						if (botProb[i][j]>0) {
							sumPLeak += botProb[i][j] *  Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, Graph[i][j])-1));
					}
				}
			}	
		    if (!beep) {
				//no beep is sent
	    		//P(leak in j | no beep in i) = P(leak in j) * (1-exp(-a* (d(i,j)-1)) / P(no beep in i)
	    		// P(no beep in i) = 1 - sumK (P(leak in k)*exp(-a* (d(i,k)-1)))
		    	for (int i=0; i< Graph.length; i++) {
		    			for (int j=0; j< Graph[i].length; j++) {
		    				if (botBox.row==i && botBox.col==j) {
		    					botProb[i][j] = 0.0;
		    				}else if (Graph[i][j].open){
		    					double PnoBeep = 1 - sumPLeak;
		    					botProb[i][j] = botProb[i][j] * (1 - Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, Graph[i][j])-1))) / PnoBeep;
		    			}
		    		}
		    	}
		    }
            else if (beep) {
	    		//beep heard
	    		//P(leak in j |  beep in i) = P(leak in j) * exp(-a* (d(i,j)-1)) / P(beep in i)
                // P(beep in i) = sumK (P(leak in k)*exp(-a* (d(i,k)-1)))
		    	for (int i=0; i< Graph.length; i++) {
		    			for (int j=0; j< Graph[i].length; j++) {
		    				if (botBox.row==i && botBox.col==j) {
		    					botProb[i][j] = 0.0;
		    				}else if (Graph[i][j].open){
		    					botProb[i][j] = botProb[i][j] * Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, Graph[i][j])-1)) / sumPLeak;
		    			}
		    		}
		    	}
			}
    	}
        bot.Normalize();
    }
    
    /**
     * Update bot probabilities for multiple leaks
     * with Deterministic Leak Detection (Bot 5 & Bot 6)
     * @param shipGrid
     * @param bot
     * @param botBox
     * @param senseLeak
     */
    private void updateMultiDetBotProbabilities(Box[][] shipGrid, Bot bot, Box botBox, boolean leakDetected, boolean isSense) {
    	//Bot 5 /6 - similar with Bot 1 /2 but with 2 leaks
    	double[][] botProb = bot.Probabilities;
    	int botRange = Main.RADIUS;
    	List<Box> possibleLeakCells = new ArrayList<Box>();
    	if (!isSense) {
    		//update probabilities based on not finding the leak in the bot cell
    		for (int i=0; i< shipGrid.length; i++) {
    			for (int j=0; j< shipGrid[i].length; j++) {
		    		if (botProb[i][j]>0 && (i!=botBox.row || j!= botBox.col)){
		    			possibleLeakCells.add(shipGrid[i][j]);
		    		}
    			}
    		}
    		//make the leak probabilities equally distributed 
    		int remainingLeaks = 2;
    		if (bot.FoundLeak!=null) {
    			//there was already one leak found
    			remainingLeaks=1;
    		}
    		for (Box possibleLeakCell : possibleLeakCells) {
    			botProb[possibleLeakCell.row][possibleLeakCell.col] = remainingLeaks/possibleLeakCells.size();
    		}
			botProb[botBox.row][botBox.col] = 0.0;
    	}
        else {//update probabilities after sensing/detecting
	    	if (leakDetected) {
	    		//set probabilities for cells inside the detection square
	    		if (bot.FoundLeak!=null) {//there was already one leak found
	    			//all cells that have not been ruled out in the detection square have equal probability
	    			//all cells outside the detection square (except 1st leak) get a 0 probability
	    			for (int i=0; i< shipGrid.length; i++) {
	        			for (int j=0; j< shipGrid[i].length; j++) {
	        				if (botBox.row==i && botBox.col==j) {
	        					botProb[botBox.row][botBox.col] = 0.0;
	        				}
                            else {
	        					if (inBotVicinity(shipGrid[i][j], botBox, botRange) && botProb[i][j]<1 && botProb[i][j]>0) {
	        						possibleLeakCells.add(shipGrid[i][j]);
	        					}
                                else if (botProb[i][j]<1){
	        						botProb[i][j] = 0.0;
	        					}
	        				}
	        			}
	        		}
	    			for (Box possibleLeakCell : possibleLeakCells) {
	        			botProb[possibleLeakCell.row][possibleLeakCell.col] = 1/possibleLeakCells.size();
	        		}
	    		}
                else {
	    			//at least one leak inside detection square
	    			//except for ruled out cells (prob=0) all cells get equal probs
	    			for (int i=0; i< shipGrid.length; i++) {
	        			for (int j=0; j< shipGrid[i].length; j++) {
	        				if (botBox.row==i && botBox.col==j) {
	        					botProb[botBox.row][botBox.col] = 0.0;
	        				}
                            else {
	        					if ( botProb[i][j]<1 && botProb[i][j]>0) {
	        						possibleLeakCells.add(shipGrid[i][j]);
	        					}
	        				}
	        			}
	        		}
	    			for (Box possibleLeakCell : possibleLeakCells) {
	        			botProb[possibleLeakCell.row][possibleLeakCell.col] = 1/possibleLeakCells.size();
	        		}
	    		}
	    	}
            else {//no leak detected
	    		//assign 0 probability to all cells in the botRange vicinity
	    		for (int i=0; i< shipGrid.length; i++) {
	    			for (int j=0; j< shipGrid[i].length; j++) {
			    		if (inBotVicinity(shipGrid[i][j], botBox, botRange)) {
			    			botProb[i][j] = 0.0;
			    		}
                        else if (botProb[i][j]>0){
			    			possibleLeakCells.add(shipGrid[i][j]);
			    		}
	    			}
	    		}
	    		int remainingLeaks = 2;
	    		if (bot.FoundLeak!=null) {
	    			//there was already one leak found
	    			remainingLeaks=1;
	    		}
	    		//make the leak probabilities equally distributed 
	    		for (Box possibleLeakCell : possibleLeakCells) {
	    			botProb[possibleLeakCell.row][possibleLeakCell.col] = remainingLeaks/possibleLeakCells.size();
	    		} 
	    	}
    	}
        bot.Normalize();
    }
    /**
     * Update bot probabilities for multiple leaks 
     * with Probabilistic Leak Detection (Bot 8 & Bot 9)
     * @param shipGrid
     * @param bot
     * @param botBox
     * @param senseLeak
     */
    public void updateMultiBotProbabilities(Bot bot, Box botBox, boolean beep, boolean isSense) {
        double[][] botProb = bot.Probabilities;
    	//update probabilities based on not finding the leak in the bot cell
    	if (!isSense) {
    		for (int i=0; i< Graph.length; i++) {
    			for (int j=0; j< Graph[i].length; j++) {
    				 if (botProb[i][j] > 0.0){//open cells but not the bot cell
       					Math.abs(botProb[i][j] = botProb[i][j]/(1-botProb[botBox.row][botBox.col]));
    				}
    			}
    		}
    	}
        else {//update probabilities after sensing/detecting
    		//first calculate the probabilities of all pairs of cells with leaks
       		List<PairBox> pairBoxes = new ArrayList<PairBox>();
	  		List<Box> openCells = new ArrayList<Box>();
    		for (int i=0; i< Graph.length; i++) {
    			for (int j=0; j< Graph[i].length; j++) {    				   				
    				if (Graph[i][j].open && (botBox.row!=i || botBox.col!=j)){//open cells but not the bot cell
    					openCells.add(Graph[i][j]);   					
    				} 
    			}
    		}
    		//pair all the open cells - except for the bot box
    		for (int i=0; i<openCells.size(); i++) {
    			for (int j = i+1; j<openCells.size(); j++) {
    				PairBox pairBox = new PairBox();
    				pairBox.setCell1(openCells.get(i));
    				pairBox.setCell2(openCells.get(j));
    				//set P(leak in cell1 and leak in cell2)
    				pairBox.setProbability(botProb[openCells.get(i).row][openCells.get(i).col]*botProb[openCells.get(j).row][openCells.get(j).col]);
    				pairBoxes.add(pairBox);
    			}
    		}
    		
    		//calculate P(beep in i - bot cell)
    		// P(beep in i) = sum [P(leak in j and leak in k and beep i) / P (beep in i /  leak in j and leak in k) ]
    		//         = sum [ [P(leak in j and leak in k) * (1 - (1-exp(-a* (d(i,j)-1)))*(1-exp(-a* (d(i,k)-1))  

		    	// P(no beep in i) = 1 - P(beep in i)
    		
			double pBeep =  0.0;
			for (int i=0; i< pairBoxes.size(); i++) {
				PairBox pairBox = pairBoxes.get(i);
				pBeep += pairBox.getProbability() *  (1 - (1 - Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, pairBox.getCell1())-1))) * (1 - Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, pairBox.getCell2())-1))));
			}		
			if (!beep) {
	    		//no beep is sent
	    		//P(leak in j | no beep in i) = P(leak in j) * (1-exp(-a* (d(i,j)-1)) / P(no beep in i)
		    	// P(no beep in i) = 1 - sumK (P(leak in k)*exp(-a* (d(i,k)-1)))
		    	for (int i=0; i< Graph.length; i++) {
		    		for (int j=0; j< Graph[i].length; j++) {
                        if (botProb[i][j] > 0.0){
	    					double PnoBeep = 1 - pBeep;
	    					botProb[i][j] = Math.abs(botProb[i][j] * (1 - Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, Graph[i][j])-1))) / PnoBeep);
		    			}
		    		}
		    	}
		    }
            else {
	       		//beep heard
	    		//P(leak in j |  beep in i) = P(leak in j) * exp(-a* (d(i,j)-1)) / P(beep in i)
		    	// P(beep in i) = sumK (P(leak in k)*exp(-a* (d(i,k)-1)))
		    	for (int i=0; i< Graph.length; i++) {
					for (int j=0; j< Graph[i].length; j++) {
                        if (botProb[i][j] > 0.0){
		    				botProb[i][j] = Math.abs(botProb[i][j] * Math.exp(-Main.PROBABILITY * (BoxDistance(botBox, Graph[i][j])-1)) / pBeep);
		    			}
		    		}
				}
	    	}
    	}
        bot.Normalize();
    }
	
//Returns pathing for bots in general, because all bots need this. Individual bots decide what the destination is.
public Path BotPath(Box Start, Box Destination) {
        Box TempBox;
        Path TempPath;
        //Temporary variables like this are used to make my life easier and keep the code from murdering my eyes.
        Queue<Path> QueueList = new LinkedList<Path>();
        boolean[][] Seen = new boolean[Length][Length];
        Seen[Start.row][Start.col] = true;
        //If Seen list was supposed to help by preventing paths from going to boxes other paths have gone to, the same effect
        //could be achieved through a fake boolean Ship, that should be much faster due to being a 2d array boolean check rather than
        //a list traversal. On a related note, I finally understand the focus on time complexity in previous courses. O(1) indeed.
        TempPath = new Path(Length);
        TempPath.AddStep(Start);
        QueueList.add(TempPath);
        while (!QueueList.isEmpty()) {
            if (QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1).equals(Destination)) {
                return QueueList.peek();
            }
            if (BoxLeft(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1)) != null) {
                TempBox = BoxLeft(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1));
                if (TempBox.open && !Seen[TempBox.row][TempBox.col]) {
                    Seen[TempBox.row][TempBox.col] = true;
                    TempPath = new Path (QueueList.peek());
                    TempPath.AddStep(TempBox);
                    QueueList.add(TempPath);
                }
            }
            if (BoxRight(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1)) != null) {
                TempBox = BoxRight(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1));
                if (TempBox.open && !Seen[TempBox.row][TempBox.col]) {
                    Seen[TempBox.row][TempBox.col] = true;
                    TempPath = new Path (QueueList.peek());
                    TempPath.AddStep(TempBox);
                    QueueList.add(TempPath);
                }
            }
            if (BoxDown(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1)) != null) {
                TempBox = BoxDown(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1));
                if (TempBox.open && !Seen[TempBox.row][TempBox.col]) {
                    Seen[TempBox.row][TempBox.col] = true;
                    TempPath = new Path (QueueList.peek());
                    TempPath.AddStep(TempBox);
                    QueueList.add(TempPath);
                }
            }
            if (BoxUp(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1)) != null) {
                TempBox = BoxUp(QueueList.peek().Steps.get(QueueList.peek().Steps.size()-1));
                if (TempBox.open && !Seen[TempBox.row][TempBox.col]) {
                    Seen[TempBox.row][TempBox.col] = true;
                    TempPath = new Path (QueueList.peek());
                    TempPath.AddStep(TempBox);
                    QueueList.add(TempPath);
                }
            }
            //Each path is a sequence of boxes. The above explores by creating a new path that's a clone of the previous, plus one
            //open neighbor, until the leak is eventually reached.
            //System.out.println(QueueList.peek().Distance);
            //System.out.println(QueueList.size());
            QueueList.remove();
            //Removes current path.
        }
        return null;
        //Absolutely shouldn't happen on account of the fact every cell should be accesible to one another, with no way for areas
        //to be blocked.
    }
    //Returns path for Bot 1.
    public Path Bot1Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            if (InputBot.Probabilities[Start.row][Start.col] == 1.0) {
                InputBot.Probabilities[Start.row][Start.col] = 0.0;
                return BotPath(Start, FindClosest(Start, InputBot));
            }
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            Box[][] SearchLocation = SearchArea(Start);
            if (SearchFound(SearchLocation)) {
                InputBot.SetArea(SearchLocation, 1.0);
                for (int r = 0; r < InputBot.Probabilities.length; r++) {
                    for (int c = 0; c < InputBot.Probabilities[r].length; c++) {
                        if (InputBot.Probabilities[r][c] != 1.0) {
                            InputBot.Probabilities[r][c] = 0.0;
                        }
                    }
                }
                //Set every box inside the search area at a specific chance of having the leak, and set everything outside that to
                //definitely not having the leak.
            }
            else {
                InputBot.SetArea(SearchLocation, 0.0);
            }
            //Set every box within the search area to not have the leak from the bot's perspective, as it didn't detect any.
        }
        return BotPath(Start, FindClosest(Start, InputBot));
    }
    //Returns path for Bot 2.
    public Path Bot2Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            Box[][] SearchLocation = SearchArea(Start);
            if (SearchFound(SearchLocation)) {
                InputBot.SetArea(SearchLocation, 1.0);
                for (int r = 0; r < InputBot.Probabilities.length; r++) {
                    for (int c = 0; c < InputBot.Probabilities[r].length; c++) {
                        if (InputBot.Probabilities[r][c] != 1.0) {
                            InputBot.Probabilities[r][c] = 0.0;
                        }
                    }
                }
            }
            else {
                InputBot.SetArea(SearchLocation, 0.0);
            }
        }
        return BotPath(Start, FindGreedy(InputBot));
    }
    //Returns path for Bot 3.
    public Path Bot3Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            updateProbBotProbabilities(InputBot, Start, false, false);
            //Not running the detector, just updating after the current box isn't a leak.
            if (ProbDetector(Start)) {
                updateProbBotProbabilities(InputBot, Start, true, true);
            }
            else {
                updateProbBotProbabilities(InputBot, Start, false, true);
            }
        }
        return BotPath(Start, FindClosest(Start, InputBot));
    }
    //Returns path for Bot 4.
    public Path Bot4Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            updateProbBotProbabilities(InputBot, Start, false, false);
            if (ProbDetector(Start)) {
                updateProbBotProbabilities(InputBot, Start, true, true);
            }
            else {
                updateProbBotProbabilities(InputBot, Start, false, true);
            }
        }
        //InputBot.Print();
        return BotPath(Start, FindGreedy(InputBot));
    }
    //Returns path for Bot 5.
    public Path Bot5Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            if (InputBot.Probabilities[Start.row][Start.col] == 1.0) {
                InputBot.Probabilities[Start.row][Start.col] = 0.0;
                return BotPath(Start, FindClosest(Start, InputBot));
            }
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            Box[][] SearchLocation = SearchArea(Start);
            if (SearchFound(SearchLocation)) {
                InputBot.SetArea(SearchLocation, 1.0);
                for (int r = 0; r < InputBot.Probabilities.length; r++) {
                    for (int c = 0; c < InputBot.Probabilities[r].length; c++) {
                        if (InputBot.Probabilities[r][c] != 1.0 && InputBot.Probabilities[r][c] != 0.0) {
                            InputBot.Probabilities[r][c] = -1.0;
                        }
                    }
                }
                //Set every box inside the search area at a specific chance of having the leak, but do not set the area outside
                //to not having anything.
            }
            else {
                InputBot.SetArea(SearchLocation, 0.0);
            }
            //Set every box within the search area to not have the leak from the bot's perspective.
        }
        return BotPath(Start, FindClosest(Start, InputBot));
    }
    //Returns path for Bot 6.
    public Path Bot6Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            Box[][] SearchLocation = SearchArea(Start);
            if (SearchFound(SearchLocation)) {
                InputBot.SetArea(SearchLocation, 1.0);
                for (int r = 0; r < InputBot.Probabilities.length; r++) {
                    for (int c = 0; c < InputBot.Probabilities[r].length; c++) {
                        if (InputBot.Probabilities[r][c] != 1.0 && InputBot.Probabilities[r][c] != 0.0) {
                            InputBot.Probabilities[r][c] = -1.0;
                        }
                    }
                }
                //Set every box not inside the search area to a temp value that will be restored so I know which boxes
                //definately don't contain the leak, as opposed to not being tested yet.
            }
            else {
                InputBot.SetArea(SearchLocation, 0.0);
            }
        }
        return BotPath(Start, FindGreedy(InputBot));
    }
    //Returns path for Bot 8.
    public Path Bot8Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            updateMultiBotProbabilities(InputBot, Start, false, false);
            if (ProbDetector(Start)) {
                updateMultiBotProbabilities(InputBot, Start, true, true);
            }
            else {
                updateMultiBotProbabilities(InputBot, Start, false, true);
            }
        }
        //InputBot.Print();
        return BotPath(Start, FindClosest(Start, InputBot));
    }
    //Returns path for Bot 9.
    public Path Bot9Find(Box Start, Bot InputBot) {
        if (Start.leak) {
            InputBot.FoundLeak = Start;
            return null;
        }
        else {
            InputBot.Probabilities[Start.row][Start.col] = 0.0;
            updateMultiBotProbabilities(InputBot, Start, false, false);
            if (ProbDetector(Start)) {
                updateMultiBotProbabilities(InputBot, Start, true, true);
            }
            else {
                updateMultiBotProbabilities(InputBot, Start, false, true);
            }
        }
        //InputBot.Print();
        return BotPath(Start, FindGreedy(InputBot));
    }
}
