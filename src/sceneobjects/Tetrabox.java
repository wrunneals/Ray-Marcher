package sceneobjects;

import maths.Vector3;

public class Tetrabox extends PlatonicBox{

	public Tetrabox(Vector3 color){
		super(color, 3, new double[][]{
			{1, 1, 1}, {-1, -1, 1}, {-1, 1, -1}, {1, -1, -1}
		});
	}
}
