package renderer;

import maths.Vector3;

public class Camera{
	
	private int resx;
	private int resy;
	
	private Vector3 forward;
	private Vector3 up;
	private Vector3 left;
	
	private double aspectRatio;
	private double viewHeight = 2.0;
	private double viewWidth;
	
	private Vector3 position;
	
	/**
	 * @param resx Image width in pixels.
	 * @param resy Image height in pixels.
	 * @param target Point the camera looks at and zooms towards.
	 * @param dollyZoom Moves the camera towards the target. 1.0 is the starting distance, 2.0 is half as far.
	 */
	public Camera(int resx, int resy, Vector3 target, double dollyZoom){
		this.resx = resx;
		this.resy = resy;
		aspectRatio = (double) resx / (double) resy;
		viewWidth = viewHeight * aspectRatio;
		
		forward = Vector3.I;
		left = Vector3.J;
		up = Vector3.K;
		
		Vector3 start = new Vector3(1.5, 2.2, 0.2);
		position = target.add(start.subtract(target).scale(1.0 / dollyZoom));
		lookAt(target);
	}

	private void lookAt(Vector3 target){
		forward = target.subtract(position).normalize();
		left = target.cross(Vector3.K, forward).normalize();
		up = target.cross(forward, left);
	}
	
	public Vector3 pixelToScreenCoord(double x, double y){
		Vector3 horizon = left.scale(viewWidth / 2.0).add(left.scale(-viewWidth * (double) x / (double) resx));
		Vector3 vert = up.scale(viewHeight / 2.0).add(up.scale(-viewHeight * (double) y / (double) resy));
		return forward.add(horizon).add(vert).normalize();
	}
	
	private void setPosition(Vector3 newPos){
		position = newPos;
	}

	/** A light that travels with the camera. Offsets are fractions of the distance to the target, so zooming doesn't change the lighting. */
	public Vector3 lightAt(Vector3 target, double side, double rise, double ahead){
		double reach = target.subtract(position).magnitude();
		return position.add(left.scale(side * reach)).add(up.scale(rise * reach)).add(forward.scale(ahead * reach));
	}

	public Vector3 getPos(){
		return position;
	}
}