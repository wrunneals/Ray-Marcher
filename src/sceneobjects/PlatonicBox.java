package sceneobjects;

import maths.Vector3;

/**
 * A 3D slice through an N-dimensional, scale 2 Mandelbox.
 * Each row of "normals" is one pair of opposite faces (or one face, for the tetrahedron).
 * The rows must all have the same length and be spread evenly in space.
 */
public abstract class PlatonicBox extends SceneObject{

	protected final double[][] axes;
	private final double delta;

	protected PlatonicBox(Vector3 color, double delta, double[][] normals){
		super(new Vector3(0, 0, 0), color);
		this.delta = delta;
		int n = normals.length;
		axes = new double[n][3];
		for(int i = 0; i < n; i ++){
			double[] a = normals[i];
			double length = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
			// no stretching, so the cube is exactly the normal Mandelbox
			double k = Math.sqrt(3.0 / n) / length;
			for(int j = 0; j < 3; j ++){
				axes[i][j] = a[j] * k;
			}
		}
	}

	@Override
	public double DE(Vector3 p){
		int n = axes.length;
		double[] c = new double[n];
		double[] v = new double[n];
		for(int j = 0; j < n; j ++){
			c[j] = axes[j][0] * p.x + axes[j][1] * p.y + axes[j][2] * p.z - delta;
		}

		// same starting point, dr and escape test as Mandelbox.java
		System.arraycopy(c, 0, v, 0, n);
		double dr = 1.0;
		for(int i = 0; i < 32; i ++){
			double radius2 = 0.0;
			for(int j = 0; j < n; j ++){
				v[j] = Math.max(-1.0, Math.min(v[j], 1.0)) * 2.0 - v[j];
				radius2 += v[j] * v[j];
			}
			double fold = Math.max(1.0, Math.min(1.0 / radius2, 4.0));
			double length2 = 0.0;
			for(int j = 0; j < n; j ++){
				v[j] = v[j] * fold * 2.0 + c[j];
				length2 += v[j] * v[j];
			}
			dr = dr * fold * 2.0 + 1.0;
			if(length2 > 1e6){
				break;
			}
		}

		double length2 = 0.0;
		for(int j = 0; j < n; j ++){
			length2 += v[j] * v[j];
		}
		return Math.sqrt(length2) / dr;
	}
}
