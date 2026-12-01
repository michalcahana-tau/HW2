package il.ac.tau.cs.software1.inventory;

import java.util.Arrays;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;
	// TODO: add the fields:
	// - an array of Collectibles (it may be larger than the number of items
	// actually stored)
	// - an int that counts how many items are actually stored
	public Collectible[] collectibles =  new Collectible[INITIAL_CAPACITY];
	public int itemCount;

	public NaiveInventory() {// TODO: implement
		collectibles = new Collectible[INITIAL_CAPACITY]; // new iniital inventory
		itemCount = 0;
	}

	@Override
	public void collect(Collectible collectible) { // TODO: implement
		if(itemCount == collectibles.length){ // item over capacity
			Collectible[] copy = Arrays.copyOf(collectibles, collectibles.length * 2);
			collectibles = copy;
	
		}
		// just new item: 
		collectibles[itemCount] = collectible;
		itemCount ++;
	}

	@Override
	public float getTotalWeight() {// TODO: implement
		float totalWeight = 0;
		for(int i = 0; i < itemCount; i++) {
			totalWeight += collectibles[i].getWeight();

		}
		return totalWeight;
	}

	@Override
	public int getCurrentCount() {
		// TODO: implement
		return itemCount;

	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
		// TODO: implement
	
	}
}
