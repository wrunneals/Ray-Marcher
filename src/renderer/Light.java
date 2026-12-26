package renderer;

import maths.Vector3;

/** A colored point light that travels with the camera. */
public class Light{

	// Offsets from the camera, as fractions of the distance to the target
	public final double side; // positive is left
	public final double rise;
	public final double ahead;
	public final Vector3 color;
	public final double power;

	public Light(double side, double rise, double ahead, Vector3 color, double power){
		this.side = side;
		this.rise = rise;
		this.ahead = ahead;
		this.color = color;
		this.power = power;
	}
}
