package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	// TODO: add the fields:
	private Collectible[] items;
	private int itemCount;
		

	public NaiveInventory() {
		// TODO: implement
		this.itemCount = 0;
		this.items = new Collectible[INITIAL_CAPACITY];
	 
	}

	@Override
	public void collect(Collectible collectible) {
		// TODO: implement
		if (itemCount == items.length){
			Collectible[] new_items = new Collectible[2*itemCount];
			for (int i=0 ; i<items.length ; i++){
				new_items[i]= items[i];
			}
			items = new_items;
		}
		
		items[itemCount]= collectible;
		itemCount++;	
	}

	@Override
	public float getTotalWeight() {
		// TODO: implement
		float sum = 0;
		for(int i=0 ; i<itemCount ; i++){
			sum += items[i].getWeight();
		}
		return sum;
	}

	@Override
	public int getCurrentCount() {
		// TODO: implement
		return itemCount;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		// TODO: implement
		return items;
	}
}
