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

import gtnhqol.smartmoving.compat.MathHelper;

/**
 * Smart Render's player model: the hierarchy of nodes and the 1.7.10 animations on it. The animations a standing or
 * walking player shows are left to the game, so only the ones Smart Moving's own animations still need are here.
 */
public class SmartRenderModel extends SmartRenderUtilities
{
	public final ModelRotationRenderer bipedOuter = new ModelRotationRenderer(null);
	public final ModelRotationRenderer bipedTorso = new ModelRotationRenderer(bipedOuter);
	public final ModelRotationRenderer bipedBody = new ModelRotationRenderer(bipedTorso);
	public final ModelRotationRenderer bipedBreast = new ModelRotationRenderer(bipedTorso);
	public final ModelRotationRenderer bipedNeck = new ModelRotationRenderer(bipedBreast);
	public final ModelRotationRenderer bipedHead = new ModelRotationRenderer(bipedNeck);
	public final ModelRotationRenderer bipedRightShoulder = new ModelRotationRenderer(bipedBreast);
	public final ModelRotationRenderer bipedRightArm = new ModelRotationRenderer(bipedRightShoulder);
	public final ModelRotationRenderer bipedLeftShoulder = new ModelRotationRenderer(bipedBreast);
	public final ModelRotationRenderer bipedLeftArm = new ModelRotationRenderer(bipedLeftShoulder);
	public final ModelRotationRenderer bipedPelvic = new ModelRotationRenderer(bipedTorso);
	public final ModelRotationRenderer bipedRightLeg = new ModelRotationRenderer(bipedPelvic);
	public final ModelRotationRenderer bipedLeftLeg = new ModelRotationRenderer(bipedPelvic);

	public double horizontalDistance;
	public float totalVerticalDistance;
	public float currentVerticalSpeed;
	public float totalDistance;
	public float currentSpeed;
	public float currentCameraAngle;
	public float currentVerticalAngle;
	public float currentHorizontalAngle;

	/** Degrees: the way the body faces. */
	public float actualRotation;
	/** Degrees: the way the player looks. */
	public float forwardRotation;
	/** Radians: where the arm that swings or aims points while the body lies or climbs. */
	public float workingAngle;

	/** The arm swing's progress, 0 to 1. */
	public float onGround;
	public boolean leftSwing;
	public int heldItemRight;
	public int heldItemLeft;
	public boolean aimedBow;
	public boolean isRiding;
	public boolean isRidingPig;

	public void reset()
	{
		bipedOuter.reset();
		bipedTorso.reset();
		bipedBody.reset();
		bipedBreast.reset();
		bipedNeck.reset();
		bipedHead.reset();
		bipedRightShoulder.reset();
		bipedRightArm.reset();
		bipedLeftShoulder.reset();
		bipedLeftArm.reset();
		bipedPelvic.reset();
		bipedRightLeg.reset();
		bipedLeftLeg.reset();

		bipedRightShoulder.setRotationPoint(-5F, 2.0F, 0.0F);
		bipedLeftShoulder.setRotationPoint(5F, 2.0F, 0.0F);
		bipedPelvic.setRotationPoint(0.0F, 12.0F, 0.0F);
		bipedRightLeg.setRotationPoint(-2F, 0.0F, 0.0F);
		bipedLeftLeg.setRotationPoint(2.0F, 0.0F, 0.0F);
	}

	public void animateHeadRotation(float viewHorizontalAngelOffset, float viewVerticalAngelOffset)
	{
		bipedNeck.ignoreBase = true;
		bipedHead.rotateAngleY = (actualRotation + viewHorizontalAngelOffset) / RadiantToAngle;
		bipedHead.rotateAngleX = viewVerticalAngelOffset / RadiantToAngle;
	}

	public void animateItemHolding()
	{
		if(heldItemLeft != 0)
			bipedLeftArm.rotateAngleX = bipedLeftArm.rotateAngleX * 0.5F - 0.3141593F * heldItemLeft;
		if(heldItemRight != 0)
			bipedRightArm.rotateAngleX = bipedRightArm.rotateAngleX * 0.5F - 0.3141593F * heldItemRight;
	}

	public void animateWorkingBody()
	{
		float angle = MathHelper.sin(MathHelper.sqrt_float(onGround) * Whole) * 0.2F;
		if(leftSwing)
			angle = -angle;
		bipedBreast.rotateAngleY = bipedBody.rotateAngleY += angle;
		bipedBreast.rotationOrder = bipedBody.rotationOrder = ModelRotationRenderer.YXZ;
		bipedLeftArm.rotateAngleX += angle;
	}

	/** The swinging arm; the source only had the right one, the left is its mirror image. */
	public void animateWorkingArms()
	{
		ModelRotationRenderer arm = leftSwing ? bipedLeftArm : bipedRightArm;
		float side = leftSwing ? -1F : 1F;

		float f6 = 1.0F - onGround;
		f6 = 1.0F - f6 * f6 * f6;
		float f7 = MathHelper.sin(f6 * Half);
		float f8 = MathHelper.sin(onGround * Half) * -(bipedHead.rotateAngleX - 0.7F) * 0.75F;
		arm.rotateAngleX -= f7 * 1.2D + f8;
		arm.rotateAngleY += side * MathHelper.sin(MathHelper.sqrt_float(onGround) * Whole) * 0.4F;
		arm.rotateAngleZ -= side * MathHelper.sin(onGround * Half) * 0.4F;
	}

	public void animateArms(float totalTime)
	{
		bipedRightArm.rotateAngleZ += MathHelper.cos(totalTime * 0.09F) * 0.05F + 0.05F;
		bipedLeftArm.rotateAngleZ -= MathHelper.cos(totalTime * 0.09F) * 0.05F + 0.05F;
		bipedRightArm.rotateAngleX += MathHelper.sin(totalTime * 0.067F) * 0.05F;
		bipedLeftArm.rotateAngleX -= MathHelper.sin(totalTime * 0.067F) * 0.05F;
	}

	public void animateBowAiming(float totalTime)
	{
		bipedRightArm.rotateAngleZ = 0.0F;
		bipedLeftArm.rotateAngleZ = 0.0F;
		bipedRightArm.rotateAngleY = -0.1F + bipedHead.rotateAngleY - bipedOuter.rotateAngleY;
		bipedLeftArm.rotateAngleY = 0.1F + bipedHead.rotateAngleY + 0.4F - bipedOuter.rotateAngleY;
		bipedRightArm.rotateAngleX = -1.570796F + bipedHead.rotateAngleX;
		bipedLeftArm.rotateAngleX = -1.570796F + bipedHead.rotateAngleX;
		bipedRightArm.rotateAngleZ += MathHelper.cos(totalTime * 0.09F) * 0.05F + 0.05F;
		bipedLeftArm.rotateAngleZ -= MathHelper.cos(totalTime * 0.09F) * 0.05F + 0.05F;
		bipedRightArm.rotateAngleX += MathHelper.sin(totalTime * 0.067F) * 0.05F;
		bipedLeftArm.rotateAngleX -= MathHelper.sin(totalTime * 0.067F) * 0.05F;
	}
}
