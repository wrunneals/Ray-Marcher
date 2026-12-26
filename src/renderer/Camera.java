package renderer;

import maths.Vector3;

public class Camera{
	
	private int resx;
	private int resy;
	
	private Vector3 forward;
	private Vector3 up;
	private Vector3 left;
	
	private double aspectRatio;
	private double viewHeight;
	private double viewWidth;

	private Vector3 position;

	/**
	 * @param resx Image width in pixels.
	 * @param resy Image height in pixels.
	 * @param target Point the camera looks at, shown in the center of the image.
	 * @param lensZoom Narrows the field of view. 1.0 is the default 90 degrees, larger values magnify.
	 * @param dollyZoom Moves the camera towards the target. 1.0 is the default distance, 2.0 is half as far.
	 */
	public Camera(int resx, int resy, Vector3 target, double lensZoom, double dollyZoom){
		this.resx = resx;
		this.resy = resy;
		aspectRatio = (double) resx / (double) resy;
		viewHeight = 2.0 / lensZoom;
		viewWidth = viewHeight * aspectRatio;

		forward = Vector3.I;
		left = Vector3.J;
		up = Vector3.K;

		Vector3 start = new Vector3(-12, 10, 0);
		position = target.add(start.subtract(target).scale(1.0 / dollyZoom));
		lookAt(target);
	}

	private void lookAt(Vector3 target){
		forward = target.subtract(position).normalize();
		left = target.cross(Vector3.K, forward).normalize();
		up = target.cross(forward, left);
	}
	
	public Vector3 pixelToScreenCoord(int x, int y){
		Vector3 horizon = left.scale(viewWidth / 2.0).add(left.scale(-viewWidth * (double) x / (double) resx));
		Vector3 vert = up.scale(viewHeight / 2.0).add(up.scale(-viewHeight * (double) y / (double) resy));
		return forward.add(horizon).add(vert).normalize();
	}
	
	private void setPosition(Vector3 newPos){
		position = newPos;
	}

	public Vector3 getPos(){
		return position;
	}

	/** Height of the virtual screen, which sits 1 unit in front of the camera. */
	public double getViewHeight(){
		return viewHeight;
	}
}