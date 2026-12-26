package sceneobjects;

import maths.Vector3;

public class PseudoKleinian extends SceneObject{

    public PseudoKleinian(Vector3 color){
        super(new Vector3(0, 0, 0), color);
    }

    @Override
    public double DE(Vector3 p){
        double x = p.x, y = p.y, z = p.z;
        double cx = 0.92436, cy = 0.90756, cz = 0.92436; // fold box
        double dr = 1.0;

        for(int i = 0; i < 30; i ++){
            x = 2.0 * Math.max(-cx, Math.min(x, cx)) - x;
            y = 2.0 * Math.max(-cy, Math.min(y, cy)) - y;
            z = 2.0 * Math.max(-cz, Math.min(z, cz)) - z;

            double k = Math.max(1.0 / (x * x + y * y + z * z), 1.0);
            x *= k;
            y *= k;
            z *= k;
            dr *= k;
        }

        double rxy = Math.sqrt(x * x + y * y);
        double len = Math.sqrt(x * x + y * y + z * z);
        return 0.5 * Math.max(rxy - 0.92784, Math.abs(rxy * z) / len) / dr;
    }
}