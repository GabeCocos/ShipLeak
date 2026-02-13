import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
//Test to see how well a boat that's completely open would do. Not well.
public class TestBoat extends Boat {
    public TestBoat(int Dimension) {
        Graph = new Box[Dimension][Dimension]; 
        Length = Dimension;       
        for (int r = 0; r < Dimension; r++) {
            for (int c = 0; c < Dimension; c++) {
                Graph[r][c] = new Box(r, c);
            }
        }
        OpenList = new ArrayList<Box>(0);
        FireNeighborList = new ArrayList<Box>(0);
        Open();
        super.FirstBurn();
        super.MakeButton();
    }
    private void Open() {   
        for (int r = 0; r < Length; r++) {
            for (int c = 0; c < Length; c++) {
                Graph[r][c] = new Box(r, c);
                Graph[r][c].open = true;
                OpenList.add(Graph[r][c]);
            }
        }
    }
}