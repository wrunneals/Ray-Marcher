package sceneobjects;

import maths.Vector3;

public class Octabox extends PlatonicBox{

	public Octabox(Vector3 color){
		super(color, 0, new double[][]{
			{1, 1, 1}, {-1, -1, 1}, {-1, 1, -1}, {1, -1, -1}
		});
	}
}
