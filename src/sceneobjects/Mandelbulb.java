package sceneobjects;

import maths.Vector3;

public class Mandelbulb extends SceneObject{

    private static final double POWER = 2.0;
    private static final int MAX_ITERATIONS = 32;
    private static final double BAILOUT = 2.0;

    public Mandelbulb(Vector3 color){
        super(new Vector3(0, 0, 0), color);
    }

    // getNormal is inherited from SceneObject, which samples this DE

    @Override
    public double DE(Vector3 p){
        double x = p.x, y = p.y, z = p.z;
        double r = p.magnitude();
        double dr = 1.0;

        for(int i = 0; i < MAX_ITERATIONS && r <= BAILOUT && r > 1e-12; i ++){
            double theta = Math.acos(z / r) * POWER;
            double phi = Math.atan2(y, x) * POWER;
            double rPow = Math.pow(r, POWER - 1);
            dr = POWER * rPow * dr + 1.0;

            double zr = rPow * r;
            double sinTheta = Math.sin(theta);
            x = zr * sinTheta * Math.cos(phi) + p.x;
            y = zr * sinTheta * Math.sin(phi) + p.y;
            z = zr * Math.cos(theta) + p.z;
            r = Math.sqrt(x * x + y * y + z * z);
        }

        if(r <= 1e-12){
            return 0.0; // avoid log(0) at the center
        }
        return 0.5 * Math.log(r) * r / dr;
    }
}
