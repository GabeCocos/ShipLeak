//Box class. Only cares for own coordinates, opened, and on fire.
public class Box {
    boolean open;
    boolean leak;
    //Note: DO NOT use directly for anything other than checking if the bot is directly on top of a leak. For anything else, only
    //check for the presence of a leak within an area.
    int row;
    int col;
    //Standard constructor. Shouldn't be used.
    public Box() {
        open = false;
        leak = false;
        row = 0;
        col = 0;
    }
    //Constructor for ship cloning.
    public Box(Box Input) {
        open = Input.open;
        leak = Input.leak;
        row = Input.row;
        col = Input.col;
    }
    //Constructor the grid initially uses.
    public Box(int row, int col) {
        open = false;
        leak = false;
        this.row = row;
        this.col = col;
    }
    //Coordinates act as an effective id/traversal. Will need to be replaced with something similar if coordinates go, because
    //equals apparantly checks object values, rather than if it's the same object.
    public Boolean equals(Box Input) {
        return (row == Input.row && col == Input.col);
    }
}
