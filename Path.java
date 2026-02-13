import java.util.ArrayList;
//Not sure how the arraylist is somehow faster, but it is.
//Class to basically hold a path of boxes to go through. No longer keeps track of distance.
public class Path {
    ArrayList<Box> Steps = new ArrayList<Box>();
    //int Distance;
    public Path (Box Input) {
        Steps.add(Input);
        //Distance = 0;
    }
    public Path (int size) {
        Steps = new ArrayList<Box>(size);
        //Distance = 0;
    }
    public Path (Path RecursePath) {
        Steps = (ArrayList<Box>) RecursePath.Steps.clone();
        //Distance = RecursePath.Distance;
    }
    //First step is obviously the starting tile, so distance of 0.
    public void AddStep (Box InputBox) {
        Steps.add(InputBox);
        //Distance++;
    }
    public void Print() {
        for (int i = 0; i < Steps.size(); i++) {
            System.out.println(Steps.get(i).row+", "+Steps.get(i).col);
        }
    }
}
