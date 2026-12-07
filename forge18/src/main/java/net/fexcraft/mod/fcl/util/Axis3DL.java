package net.fexcraft.mod.fcl.util;

import com.mojang.math.Matrix4f;
import net.fexcraft.lib.common.math.AxisRotator;
import net.fexcraft.lib.common.math.V3F;

import static net.fexcraft.mod.fcl.util.Renderer18.AX;
import static net.fexcraft.mod.fcl.util.Renderer18.AY;
import static net.fexcraft.mod.fcl.util.Renderer18.AZ;

/** "Lite" Version. */
public class Axis3DL implements AxisRotator {
	
	private Matrix4f matrix;
	private float yaw, pitch, roll;

    public Axis3DL(){ matrix = new Matrix4f(); }
    
    @Override public String toString(){ return "[ " + yaw + "y, " + pitch + "p, " + roll + "r ]";  }
    
    public V3F getRelativeVector(V3F vec){
        Matrix4f mat = new Matrix4f();
        mat.m00 = vec.x; mat.m10 = vec.y; mat.m20 = vec.z;
        matrix.multiply(AX.rotationDegrees(roll));
        matrix.multiply(AZ.rotationDegrees(pitch));
        matrix.multiply(AY.rotationDegrees(yaw));
        return new V3F(mat.m00, mat.m10, mat.m20);
    }

    private final void convertMatrixToAngles(){
        yaw = (float)Math.atan2(matrix.m20, matrix.m00) * 180F / 3.14159265F;
        pitch = (float)Math.atan2(-matrix.m10, Math.sqrt(matrix.m12 * matrix.m12 + matrix.m11 * matrix.m11)) * 180F / 3.14159265F;
        roll = (float)Math.atan2(matrix.m12, matrix.m11) * 180F / 3.14159265F;
    }

    private final void convertToMatrix(boolean rad){
        matrix = new Matrix4f();
        matrix.multiply(AX.rotation(rad ? roll : roll * 3.14159265F / 180F));
        matrix.multiply(AZ.rotation(rad ? pitch : pitch * 3.14159265F / 180F));
        matrix.multiply(AY.rotation(rad ? yaw : yaw * 3.14159265F / 180F));
        convertMatrixToAngles();
    }

    public void setAngles(float yaw, float pitch, float roll){
        this.yaw = yaw; this.pitch = pitch; this.roll = roll; convertToMatrix(false);
    }

}
