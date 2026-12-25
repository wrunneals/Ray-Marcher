package sceneobjects;

import maths.Vector3;

public class Cubebox extends PlatonicBox{

	public Cubebox(Vector3 color){
		super(color, 0, new double[][]{
			{1, 0, 0}, {0, 1, 0}, {0, 0, 1}
		});
	}
}
