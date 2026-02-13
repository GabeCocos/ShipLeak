public class PairBox {
	private Box cell1;
	private Box cell2;
	
	private double probability;

	public Box getCell1() {
		return cell1;
	}

	public void setCell1(Box cell1) {
		this.cell1 = cell1;
	}

	public Box getCell2() {
		return cell2;
	}

	public void setCell2(Box cell2) {
		this.cell2 = cell2;
	}

	public double getProbability() {
		return probability;
	}

	public void setProbability(double probability) {
		this.probability = probability;
	}
	
	public boolean hasBox(Box cell) {
		return cell1.equals(cell) || cell2.equals(cell);
	}
}
