import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

import maths.Vector3;
import renderer.Renderer;

public class RayMarcher{
	
	public static void main(String[] args){
		Renderer r = new Renderer();
		double lightHeight = 20;
		for(int i = 0; i < 1; i ++){
			r.setLightPos(new Vector3(-30, 0, lightHeight));
			BufferedImage outputImage = r.renderScene();
			File outputFile = new File("output" + i + ".png");
			try{
				ImageIO.write(outputImage, "png", outputFile);
			}
			catch(IOException e){
				e.printStackTrace();
			}
			lightHeight --;
		}
	}
}