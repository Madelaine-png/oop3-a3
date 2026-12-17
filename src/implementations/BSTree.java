package implementations;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.NoSuchElementException;
import java.util.Stack;
import utilities.*;

/**
 * A concrete Binary Search Tree (BST) implementation for use in CPRG 304
 * at SAIT.
 * <p>
 * This class implements {@link BSTreeADT} and provides full functionality
 * for all standard BST operations, including insertion, search, removal of
 * minimum and maximum nodes, and three styles of tree traversal via
 * iterators. Elements are ordered using the natural lexicographic ordering
 * of {@link String} via {@link String#compareTo(String)}.
 * </p>
 *
 * <p><strong>Design Note – String-Specific Implementation:</strong><br>
 * This class is intentionally designed to store {@link String} elements only.
 * A fully reusable, type-safe design would use Java generics (e.g.,
 * {@code BSTree<E extends Comparable<? super E>>}), allowing any
 * {@link Comparable} type to be stored in the tree. Generic programming is
 * outside the scope of CPRG 304 and has therefore been omitted. All element
 * fields, parameters, and return types are fixed as {@link String} throughout
 * this class and its implementations.
 * </p>
 */
public class BSTree implements BSTreeADT, Serializable
{
	private static final long serialVersionUID = 1L;
	
	private BSTreeNode root;
	private int size = 0;
	private int height = 0;
	
	public BSTree() {
		this.root = null;
	}
	
	public BSTree(String element) {
		this.root = new BSTreeNode(element, null, null);
		this.size ++;
		this.height ++;
	}
	
	@Override
	public BSTreeNode getRoot() throws NullPointerException {
		if(this.root == null) {
			throw new NullPointerException();
		}
		return this.root;
	}

	@Override
	public int getHeight() {
		if(this.root == null) {
			return 0;
		}
		int height = 1;
		BSTreeNode place = this.root;
		int tempHeight = 1;
		
		
		while(place.getLeft() != null) {
			place = place.getLeft();
			tempHeight ++;
		}
		while(place.getRight() != null) {
			place = place.getRight();
			tempHeight ++;
		}
		
		if(tempHeight > height) {
			height = tempHeight;
		}
		tempHeight = 1;
		place = this.root;
		
		while(place.getRight() != null) {
			place = place.getRight();
			tempHeight ++;
		}
		while(place.getLeft() != null) {
			place = place.getLeft();
			tempHeight ++;
		}
		
		if(tempHeight > height) {
			height = tempHeight;
		}
	
		return height;
	}

	@Override
	public int size() {
		return this.size;
	}

	@Override
	public boolean isEmpty() {
		if(root == null) {
			return true;
		}
		return false;
	}

	@Override
	public void clear() {
		this.root = null;
		this.size = 0;
	}

	@Override
	public boolean contains(String entry) throws NullPointerException {
		if(entry == null) {
			throw new NullPointerException();
		}
		
		BSTreeNode place = root;
		
		for(int i = 0; i < size; i++) {
			if(entry.compareTo(place.getElement()) < 0) {
				place = place.getLeft();
			} else if(entry.compareTo(place.getElement()) > 0) {
				place = place.getRight();
			} else {
				return true;
			}
			if(place == null) {
				return false;
			}
		}
		return false;
	}

	@Override
	public BSTreeNode search(String entry) throws NullPointerException {
		if(entry == null) {
			throw new NullPointerException();
		}
		
		BSTreeNode place = root;
		
		for( int i = 0; i < size; i++) {
			if(entry.compareTo(place.getElement()) < 0) {
				place = place.getLeft();
			} else if(entry.compareTo(place.getElement()) > 0) {
				place = place.getRight();
			} else {
				return place;
			}
			if(place == null) {
				return null;
			}
		}
		return null;
	}

	@Override
	public boolean add(String newEntry) throws NullPointerException {
		if(newEntry == null) {
			throw new NullPointerException();
		}
		
		if(this.size == 0) {
			this.root = new BSTreeNode(newEntry, null, null);
		} else {
			BSTreeNode place = root;
			BSTreeNode newNode = new BSTreeNode(newEntry, null, null);
			
			for( int i = 0; i < size; i++) {
				if(newEntry.compareTo(place.getElement()) < 0) {
					if(place.getLeft() == null) {
						place.setLeft(newNode);
						break;
					}
					place = place.getLeft();
				} else if(newEntry.compareTo(place.getElement()) > 0) {
					if(place.getRight() == null) {
						place.setRight(newNode);
						break;
					}
					place = place.getRight();
				} else {
					return false;
				}
			}
		}
		this.size ++;
		return true;
	}

	@Override
	public BSTreeNode findMin() {
		if(this.root == null) {
			return null;
		}
		
		BSTreeNode place = root;
		
		while(place.getLeft() != null) {
			place = place.getLeft();
		}
		
		return place;
	}

	@Override
	public BSTreeNode findMax() {
		if(this.root == null) {
			return null;
		}
		
		BSTreeNode place = root;
		
		while(place.getRight() != null) {
			place = place.getRight();
		}
		
		return place;
	}

	@Override
	public BSTreeNode removeMin() {
		if(this.root == null) {
			return null;
		}
		if(this.root.getLeft() == null) {
			BSTreeNode min = root;
			this.root = null;
			this.size --;
			return min;
		}
		
		BSTreeNode place = root;
		
		while(place.getLeft().getLeft() != null) {
			place = place.getLeft();
		}
		
		BSTreeNode min = place.getLeft();
		place.setLeft(null);
		this.size --;
		return min;

	}

	@Override
	public BSTreeNode removeMax() {
		if(this.root == null) {
			return null;
		}
		if(this.root.getRight() == null) {
			BSTreeNode min = root;
			this.root = null;
			this.size --;
			return min;
		}
		
		BSTreeNode place = root;
		
		while(place.getRight().getRight() != null) {
			place = place.getRight();
		}
		
		BSTreeNode max = place.getRight();
		place.setRight(null);
		this.size --;
		return max;
	}

	@Override
	public Iterator inorderIterator() {
		Iterator it = new TreeIterator(this, "LVR");
		return it;
	}

	@Override
	public Iterator preorderIterator() {
		Iterator it = new TreeIterator(this, "VLR");
		return it;
	}

	@Override
	public Iterator postorderIterator() {
		Iterator it = new TreeIterator(this, "LRV");
		return it;
	}
    
	class TreeIterator implements Iterator{
		private int itIndex = 0;
		private BSTree tree;
		private ArrayList<BSTreeNode> order = new ArrayList<BSTreeNode>();
		
		public TreeIterator(BSTree t, String type) {
			this.tree = t;
			if(this.tree.isEmpty() == false) {
				
				if(type == "LVR") {
					inOrder(this.tree.getRoot());
				} else if(type == "VLR") {
					preOrder(this.tree.getRoot());
				} else if(type == "LRV") {
					postOrder(this.tree.getRoot());
				}
			}
		}
		
		@Override
		public boolean hasNext() {
			if(tree.size() >=  itIndex + 1) {
				return true;
			}
			return false;
		}
		
		@Override
		public String next() throws NoSuchElementException {
			String output = order.get(itIndex).getElement();
			
			itIndex++;
			return output;
		}
		
		public void inOrder(BSTreeNode node) {
			if(node != null) {
				inOrder(node.getLeft());
				order.add(node);
				inOrder(node.getRight());
			}
		}
		
		public void preOrder(BSTreeNode node) {
			if(node != null) {
				order.add(node);
				preOrder(node.getLeft());
				preOrder(node.getRight());
			}
		}
		
		public void postOrder(BSTreeNode node) {
			if(node != null) {
				postOrder(node.getLeft());
				postOrder(node.getRight());
				order.add(node);
			}
		}
	}
}
