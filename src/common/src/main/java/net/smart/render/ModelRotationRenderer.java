// ==================================================================
// This file is part of Smart Render.
//
// Smart Render is free software: you can redistribute it and/or
// modify it under the terms of the GNU General Public License as
// published by the Free Software Foundation, either version 3 of the
// License, or (at your option) any later version.
//
// Smart Render is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
// GNU General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with Smart Render. If not, see <http://www.gnu.org/licenses/>.
// ==================================================================
package net.smart.render;

import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * One node of Smart Render's model hierarchy. The source drew its boxes with these; here a node only keeps its
 * transformation, which is then copied onto the game's own model parts.
 */
public class ModelRotationRenderer
{
	public static final int XYZ = 0;
	public static final int XZY = 1;
	public static final int YXZ = 2;
	public static final int YZX = 3;
	public static final int ZXY = 4;
	public static final int ZYX = 5;

	protected final ModelRotationRenderer base;

	public float rotationPointX;
	public float rotationPointY;
	public float rotationPointZ;
	public float rotateAngleX;
	public float rotateAngleY;
	public float rotateAngleZ;
	public float offsetX;
	public float offsetY;
	public float offsetZ;
	public float scaleX = 1F;
	public float scaleY = 1F;
	public float scaleZ = 1F;
	public int rotationOrder = XYZ;

	public boolean ignoreBase;
	/** Turned against the model as a whole instead of against its parents, which only give it its position. */
	public boolean ignoreSuperRotation;

	public boolean fadeRotateAngleX;
	public boolean fadeRotateAngleY;

	public RendererData previous;

	public ModelRotationRenderer(ModelRotationRenderer base)
	{
		this.base = base;
	}

	public void setRotationPoint(float x, float y, float z)
	{
		rotationPointX = x;
		rotationPointY = y;
		rotationPointZ = z;
	}

	public void reset()
	{
		rotationOrder = XYZ;

		scaleX = scaleY = scaleZ = 1F;
		rotationPointX = rotationPointY = rotationPointZ = 0F;
		rotateAngleX = rotateAngleY = rotateAngleZ = 0F;
		offsetX = offsetY = offsetZ = 0F;

		ignoreBase = false;
		ignoreSuperRotation = false;
		fadeRotateAngleX = false;
		fadeRotateAngleY = false;

		previous = null;
	}

	/** This node's place in model space, in blocks. */
	public Matrix4f transformation()
	{
		Matrix4f parent = ignoreBase || base == null ? new Matrix4f() : base.transformation();
		Vector3f point = new Vector3f(rotationPointX / 16F, rotationPointY / 16F, rotationPointZ / 16F);

		if(ignoreSuperRotation)
			parent = new Matrix4f().translation(parent.transformPosition(point));
		else
			parent.translate(point);

		rotate(parent, rotationOrder, rotateAngleX, rotateAngleY, rotateAngleZ);
		return parent.scale(scaleX, scaleY, scaleZ).translate(offsetX, offsetY, offsetZ);
	}

	/** The source's order of glRotate calls for each rotation order. */
	public static void rotate(Matrix4f matrix, int order, float x, float y, float z)
	{
		switch(order)
		{
			case XZY: matrix.rotateY(y).rotateZ(z).rotateX(x); break;
			case YXZ: matrix.rotateZ(z).rotateX(x).rotateY(y); break;
			case YZX: matrix.rotateX(x).rotateZ(z).rotateY(y); break;
			case ZXY: matrix.rotateY(y).rotateX(x).rotateZ(z); break;
			case ZYX: matrix.rotateX(x).rotateY(y).rotateZ(z); break;
			default: matrix.rotateZ(z).rotateY(y).rotateX(x); break;
		}
	}

	public void fadeStore(float totalTime)
	{
		if(previous != null)
		{
			previous.offsetX = offsetX;
			previous.offsetY = offsetY;
			previous.offsetZ = offsetZ;
			previous.rotateAngleX = rotateAngleX;
			previous.rotateAngleY = rotateAngleY;
			previous.rotateAngleZ = rotateAngleZ;
			previous.rotationPointX = rotationPointX;
			previous.rotationPointY = rotationPointY;
			previous.rotationPointZ = rotationPointZ;
			previous.totalTime = totalTime;
		}
	}

	/** Only the outer node fades, and only its turn around X and Y. */
	public void fadeIntermediate(float totalTime)
	{
		if(previous != null && totalTime - previous.totalTime <= 2F)
		{
			rotateAngleX = getIntermediateAngle(previous.rotateAngleX, rotateAngleX, fadeRotateAngleX, previous.totalTime, totalTime);
			rotateAngleY = getIntermediateAngle(previous.rotateAngleY, rotateAngleY, fadeRotateAngleY, previous.totalTime, totalTime);
		}
	}

	private static float getIntermediateAngle(float prevAngle, float shouldAngle, boolean fade, float lastTotalTime, float totalTime)
	{
		if(!fade || shouldAngle == prevAngle)
			return shouldAngle;

		float Whole = SmartRenderUtilities.Whole;
		float Half = SmartRenderUtilities.Half;

		while(prevAngle >= Whole) prevAngle -= Whole;
		while(prevAngle < 0F) prevAngle += Whole;

		while(shouldAngle >= Whole) shouldAngle -= Whole;
		while(shouldAngle < 0F) shouldAngle += Whole;

		if(shouldAngle > prevAngle && (shouldAngle - prevAngle) > Half)
			prevAngle += Whole;

		if(shouldAngle < prevAngle && (prevAngle - shouldAngle) > Half)
			shouldAngle += Whole;

		return prevAngle + (shouldAngle - prevAngle) * (totalTime - lastTotalTime) * 0.2F;
	}
}
