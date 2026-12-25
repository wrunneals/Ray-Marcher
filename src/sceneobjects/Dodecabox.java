package sceneobjects;

import maths.Vector3;

public class Dodecabox extends PlatonicBox{

	private static final double PHI = (1 + Math.sqrt(5)) / 2;

	public Dodecabox(Vector3 color){
		super(color, 0, new double[][]{
			{0, 1, PHI}, {0, -1, PHI},
			{1, PHI, 0}, {-1, PHI, 0},
			{PHI, 0, 1}, {PHI, 0, -1}
		});
	}
}
