package sceneobjects;

import maths.Vector3;

public class Icosabox extends PlatonicBox{

	private static final double PHI = (1 + Math.sqrt(5)) / 2;

	public Icosabox(Vector3 color){
		super(color, 0, new double[][]{
			{1, 1, 1}, {1, 1, -1}, {1, -1, 1}, {-1, 1, 1},
			{0, 1 / PHI, PHI}, {0, -1 / PHI, PHI},
			{1 / PHI, PHI, 0}, {-1 / PHI, PHI, 0},
			{PHI, 0, 1 / PHI}, {PHI, 0, -1 / PHI}
		});
	}
}
