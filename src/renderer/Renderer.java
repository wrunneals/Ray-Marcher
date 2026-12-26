package renderer;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.stream.IntStream;

import sceneobjects.*;
import maths.*;

public class Renderer{
	
	// Config
	public static final double screenGamma = 2.2;
	private static final int MAXSTEPS = 500;
	private static final int SAMPLES = 3;
	private final int RESX = 1920;
	private final int RESY = 1080;
	private final double DOLLY_ZOOM = 0.35; // 0.35 is the wide framing, 1.0 the close one, higher moves in further
	// a lit point on the surface, so the camera can keep closing in on it
	private final Vector3 TARGET = new Vector3(1.39026978157402, 1.8165743640338372, 0.2211875300829603);

	// Scene objects
	private final Light[] lights = {
		new Light( 6.0,  0.8, -0.2, new Vector3(1.0, 0.55, 0.2), 307.2),  // orange, far left
		new Light(-6.0,  0.8, -0.2, new Vector3(0.2, 0.55, 1.0), 307.2),  // blue, far right
		new Light( 0.0, -4.8,  0.2, new Vector3(1.0, 0.2, 0.7), 153.6),  // magenta, far below
	};
	PseudoKleinian boxy = new PseudoKleinian(new Vector3(1, 1, 1));
	
	public Renderer(){}// nothing

	// Rough structure for a scene based DE that finds the closest object (might make this it's own class later...)
	private double sceneDE(Vector3 point){
		return boxy.DE(point);
	}

	// Helps get the specific object that was hit, may be move with the above function later...
	private Hit getHitObject(Vector3 point, double hitThreshold){
		return new Hit(point, boxy.getNormal(point, hitThreshold), boxy.getColor());
	}

	/** Calculates the color for the point with Blinn-Phong shading, adding up every light.
	 * @param h The surface hit to calculate the lighting for.
	 * @param eye The position of the camera.
	 * @param lightPositions Where each light is for this frame.
	 * @param hitThreshold The hit distance used for this point, also used for its shadows.
	 * @param ambientOcclusion Scale factor for the ambient light.
	 * @return The color of the surface point with lighting.
	 */
	private Vector3 calculateColor(Hit h, Vector3 eye, Vector3[] lightPositions, double hitThreshold, double ambientOcclusion){
		Vector3 surfaceSpecColor = new Vector3(0.2, 0.2, 0.2); // this should be apart of a surface material class later...
		double shininess = 16.0;
		Vector3 norm = h.getNormal();
		Vector3 viewDir = eye.subtract(h.getPoint()).normalize();
		// grows with the square of the distance, to cancel the falloff as the camera closes in
		double reach = Math.pow(TARGET.subtract(eye).magnitude(), 2);
		Vector3 linearColor = h.getColor().scale(0.02 * Math.pow(ambientOcclusion, 3));

		for(int i = 0; i < lights.length; i ++){
			Vector3 lightDir = lightPositions[i].subtract(h.getPoint());
			double distance = lightDir.magnitude();
			lightDir = lightDir.normalize();
			double lambertian = Math.max(lightDir.dot(norm), 0.0);
			if(lambertian <= 0.0){
				continue; // facing away, so no need to march a shadow
			}
			Vector3 halfDir = lightDir.add(viewDir).normalize();
			double specular = Math.pow(Math.max(halfDir.dot(norm), 0.0), shininess);
			double falloff = lights[i].power * reach / (distance * distance);
			Vector3 diffuseColor = h.getColor().scale(lambertian * 0.5);
			Vector3 specularColor = surfaceSpecColor.scale(specular * 0.5);
			double shadowVal = shadowMarch(h.getPoint(), norm, lightPositions[i], hitThreshold);
			linearColor = linearColor.add(diffuseColor.add(specularColor).multiply(lights[i].color).scale(falloff * shadowVal));
		}
		return linearColor.pow(1.0 / screenGamma);
	}

	/** Marches a ray based on a distance function. If a colision occurs it will return the color of the surface that was hit, otherwise it will return the background color.
	 * @param r The ray to march, will be advanced by the min distance from the distance field each iteration.
	 * @return Will return the color of the surface if a surface if hit, otherwise the background color will be returned.
	 */
	private Vector3 rayMarch(Ray r, Vector3 eye, Vector3[] lightPositions){
		int maxSteps = MAXSTEPS;
		double maxDistance = 30;
		int steps = 0;
		double t = 0;
		while(steps < maxSteps){
			double distance = sceneDE(r.getPoint(t));
			double hitThreshold = 0.5 * t / (RESY * SAMPLES);
			if(distance < hitThreshold){
				// Hit
				Hit h = getHitObject(r.getPoint(t), hitThreshold);
				double occlusion = 1.0 - (double)steps/(double)maxSteps;
				return calculateColor(h, eye, lightPositions, hitThreshold, occlusion);
			}
			if(t > maxDistance){
				// Return background color
				return new Vector3();
			}
			t += distance;
			steps ++;
		}
		return new Vector3();
	}
	
	/** Marches a ray towards a light source to see if it's obscured. Uses the number of steps to get a idea of how obscured it was to produce soft shadows (penumbra).
	 * @param p The point of the ray intersection.
	 * @param norm The surface normal at the point p.
	 * @return Function returns 0.0 if the point is obscured by some object in the distance field. Otherwise returns 1.0 scaled by the penumbra factor.
	 */
	private double shadowMarch(Vector3 p, Vector3 norm, Vector3 lightPos, double hitThreshold){
		Vector3 lightDir = p.subtract(lightPos).normalize().scale(-1);
		Vector3 orig = p.add(norm.scale(hitThreshold * 2.0));
		Ray r = new Ray(orig, lightDir);
		int maxSteps = MAXSTEPS;
		double lightDistance = lightPos.subtract(orig).magnitude();
		int steps = 0;
		double t = 0.0;

		// Softshadows
		double res = 1.0;
		while(steps < maxSteps && t < lightDistance){
			double distance = sceneDE(r.getPoint(t));
			if(distance < hitThreshold){
				return 0.0; // obscured
			}
			if(t != 0){
				res = Math.min(res, 6.0 * distance / t);
			}
			t += distance;
			
			steps ++;
		}
		return res;
	}

	/** Main function to be called from outside the class. Will return a bufferred image of the rendered scene.
	 * @return The Bufferred image of the rendered scene.
	 */
	public BufferedImage renderScene(){
		Camera view = new Camera(RESX, RESY, TARGET, DOLLY_ZOOM);
		Vector3[] lightPositions = new Vector3[lights.length];
		for(int i = 0; i < lights.length; i ++){
			lightPositions[i] = view.lightAt(TARGET, lights[i].side, lights[i].rise, lights[i].ahead);
		}
		BufferedImage ouputImage = new BufferedImage(RESX, RESY, BufferedImage.TYPE_INT_RGB);
		// Rows are independent, so render them in parallel
		IntStream.range(0, RESY).parallel().forEach(y -> {
			for(int x = 0; x < RESX; x ++){
				// Super Sample each pixel
				Vector3 sum = new Vector3();
				for(int sy = 0; sy < SAMPLES; sy ++){
					for(int sx = 0; sx < SAMPLES; sx ++){
						double px = x + (sx + 0.5) / SAMPLES - 0.5;
						double py = y + (sy + 0.5) / SAMPLES - 0.5;
						Ray r = new Ray(view.getPos(), view.pixelToScreenCoord(px, py));
						Vector3 c = rayMarch(r, view.getPos(), lightPositions);
						// clamp so one bright highlight can't dominate the pixel
						sum = sum.add(new Vector3(Math.min(c.x, 1), Math.min(c.y, 1), Math.min(c.z, 1)));
					}
				}
			Color out = sum.scale(1.0 / (SAMPLES * SAMPLES)).toColor();
			ouputImage.setRGB(x, y, out.getRGB());
			}
		});
		return ouputImage;
	}
}