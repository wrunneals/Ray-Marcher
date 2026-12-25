package sceneobjects;

import maths.Vector3;

public class HexPrismbox extends PlatonicBox{

	public HexPrismbox(Vector3 color){
		super(color, 0, new double[][]{
			// three side directions, 60 degrees apart
			{1, 0, 0},
			{0.5, 0, Math.sqrt(3) / 2},
			{-0.5, 0, Math.sqrt(3) / 2},
			// top and bottom
			{0, 1, 0}
		});

		// PlatonicBox weights all directions equally, so correct that
		for(int j = 0; j < 3; j ++){
			for(int i = 0; i < 3; i ++){
				axes[i][j] *= Math.sqrt(8.0 / 9.0);
			}
			axes[3][j] *= 2 / Math.sqrt(3);
		}
	}
}