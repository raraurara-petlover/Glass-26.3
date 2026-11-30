package me.ichun.mods.glass.client.portal;

import java.util.HashMap;
import net.minecraft.core.Direction;

public class PortalQuaternion {
   public float x;
   public float y;
   public float z;
   public float w;
   public static final PortalQuaternion NO_ROTATION_QUAT = new PortalQuaternion(0.0F, 0.0F, 0.0F, 1.0F);
   public static final float[] NO_ROTATION_FLOAT = new float[]{0.0F, 0.0F, 0.0F};
   private static final HashMap<Float, PortalQuaternion> horizontalQuats = new HashMap();
   private static final HashMap<Float, PortalQuaternion> verticalQuats = new HashMap();

   public PortalQuaternion() {
   }

   public PortalQuaternion(float x, float y, float z, float w) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.w = w;
   }

   public PortalQuaternion conjugate() {
      return new PortalQuaternion(-this.x, -this.y, -this.z, this.w);
   }

   public PortalQuaternion mul(PortalQuaternion right) {
      PortalQuaternion q = new PortalQuaternion();
      q.x = this.x * right.w + this.w * right.x + this.y * right.z - this.z * right.y;
      q.y = this.y * right.w + this.w * right.y + this.z * right.x - this.x * right.z;
      q.z = this.z * right.w + this.w * right.z + this.x * right.y - this.y * right.x;
      q.w = this.w * right.w - this.x * right.x - this.y * right.y - this.z * right.z;
      return q;
   }

   public PortalQuaternion setFromMatrix(float[] m) {
      float m00 = m[0];
      float m01 = m[1];
      float m02 = m[2];
      float m10 = m[3];
      float m11 = m[4];
      float m12 = m[5];
      float m20 = m[6];
      float m21 = m[7];
      float m22 = m[8];
      float tr = m00 + m11 + m22;
      if (tr >= 0.0F) {
         float mag = (float)Math.sqrt((double)tr + (double)1.0F);
         this.w = mag * 0.5F;
         mag = 0.5F / mag;
         this.x = (m21 - m12) * mag;
         this.y = (m02 - m20) * mag;
         this.z = (m10 - m01) * mag;
      } else {
         float max = Math.max(Math.max(m00, m11), m22);
         if (max == m00) {
            float mag = (float)Math.sqrt((double)(m00 - (m11 + m22)) + (double)1.0F);
            this.x = mag * 0.5F;
            mag = 0.5F / mag;
            this.y = (m01 + m10) * mag;
            this.z = (m20 + m02) * mag;
            this.w = (m21 - m12) * mag;
         } else if (max == m11) {
            float mag = (float)Math.sqrt((double)(m11 - (m22 + m00)) + (double)1.0F);
            this.y = mag * 0.5F;
            mag = 0.5F / mag;
            this.z = (m12 + m21) * mag;
            this.x = (m01 + m10) * mag;
            this.w = (m02 - m20) * mag;
         } else {
            float mag = (float)Math.sqrt((double)(m22 - (m00 + m11)) + (double)1.0F);
            this.z = mag * 0.5F;
            mag = 0.5F / mag;
            this.x = (m20 + m02) * mag;
            this.y = (m12 + m21) * mag;
            this.w = (m10 - m01) * mag;
         }
      }

      return this;
   }

   public static boolean identical(PortalQuaternion a, PortalQuaternion b) {
      return a.x == b.x && a.y == b.y && a.z == b.z && a.w == b.w;
   }

   public static PortalQuaternion getHorizontalQuaternion(Direction in) {
      float horiAngle = in.toYRot() - 0.0125F;
      return (PortalQuaternion)horizontalQuats.computeIfAbsent(horiAngle, (a) -> createQuaternionFromZXYEuler(0.0F, a, 0.0F));
   }

   public static PortalQuaternion getVerticalQuaternion(Direction in) {
      float vertAngle = (float)in.getStepY() * 90.0F * 0.99F;
      return (PortalQuaternion)verticalQuats.computeIfAbsent(vertAngle, (a) -> createQuaternionFromZXYEuler(a, 0.0F, 0.0F));
   }

   public static PortalQuaternion createQuaternionFromZXYEuler(float x, float y, float z) {
      double radX = Math.toRadians((double)x);
      double radY = Math.toRadians((double)y);
      double radZ = Math.toRadians((double)z);
      float cx = (float)Math.cos(radX);
      float sx = (float)Math.sin(radX);
      float cy = (float)Math.cos(radY);
      float sy = (float)Math.sin(radY);
      float cz = (float)Math.cos(radZ);
      float sz = (float)Math.sin(radZ);
      return (new PortalQuaternion()).setFromMatrix(new float[]{cy * cz - sx * sy * sz, -cx * sz, cz * sy + cy * sx * sz, cz * sx * sy + cy * sz, cx * cz, -cy * cz * sx + sy * sz, -cx * sy, sx, cx * cy});
   }

   public static float[] createZXYEulerFromQuaternion(PortalQuaternion q) {
      float xx = q.x * q.x;
      float xy = q.x * q.y;
      float xz = q.x * q.z;
      float xw = q.x * q.w;
      float yy = q.y * q.y;
      float yz = q.y * q.z;
      float yw = q.y * q.w;
      float zz = q.z * q.z;
      float zw = q.z * q.w;
      float m00 = 1.0F - 2.0F * (yy + zz);
      float m01 = 2.0F * (xy - zw);
      float m02 = 2.0F * (xz + yw);
      float m11 = 1.0F - 2.0F * (xx + zz);
      float m20 = 2.0F * (xz - yw);
      float m21 = 2.0F * (yz + xw);
      float m22 = 1.0F - 2.0F * (xx + yy);
      double thetaX;
      double thetaY;
      double thetaZ;
      if (m21 < 1.0F) {
         if (m21 > -1.0F) {
            thetaX = Math.asin((double)m21);
            thetaZ = Math.atan2((double)(-m01), (double)m11);
            thetaY = Math.atan2((double)(-m20), (double)m22);
         } else {
            thetaX = (-Math.PI / 2D);
            thetaZ = -Math.atan2((double)m02, (double)m00);
            thetaY = (double)0.0F;
         }
      } else {
         thetaX = (Math.PI / 2D);
         thetaZ = Math.atan2((double)m02, (double)m00);
         thetaY = (double)0.0F;
      }

      return new float[]{(float)Math.toDegrees(thetaX), (float)Math.toDegrees(thetaY), (float)Math.toDegrees(thetaZ)};
   }

   public static class Formula {
      public static final Formula NO_ROTATION;
      public PortalQuaternion qHI;
      public PortalQuaternion conjQHI;
      public PortalQuaternion qHO;
      public PortalQuaternion conjQHO;
      public PortalQuaternion qVI;
      public PortalQuaternion conjQVI;
      public PortalQuaternion qVO;
      public PortalQuaternion conjQVO;
      public boolean noRotation;

      public Formula(PortalQuaternion inH, PortalQuaternion outH) {
         this.qHI = inH;
         this.conjQHI = this.qHI.conjugate();
         this.qHO = outH;
         this.conjQHO = this.qHO.conjugate();
         this.qVI = this.qVO = PortalQuaternion.NO_ROTATION_QUAT;
         this.conjQVI = this.conjQVO = PortalQuaternion.NO_ROTATION_QUAT.conjugate();
         this.noRotation = PortalQuaternion.identical(this.qHI, this.qHO);
      }

      public Formula(PortalQuaternion inH, PortalQuaternion outH, PortalQuaternion inV, PortalQuaternion outV) {
         this(inH, outH);
         this.qVI = inV;
         this.conjQVI = this.qVI.conjugate();
         this.qVO = outV;
         this.conjQVO = this.qVO.conjugate();
         this.noRotation = PortalQuaternion.identical(this.qVI, this.qVO) && this.noRotation;
      }

      public static Formula createFromFaces(Direction in, Direction inUp, Direction out, Direction outUp) {
         return !in.getAxis().isVertical() && !out.getAxis().isVertical() ? new Formula(PortalQuaternion.getHorizontalQuaternion(in), PortalQuaternion.getHorizontalQuaternion(out)) : new Formula(PortalQuaternion.getHorizontalQuaternion(in.getAxis().isVertical() ? inUp : in), PortalQuaternion.getHorizontalQuaternion(out.getAxis().isVertical() ? outUp : out), PortalQuaternion.getVerticalQuaternion(in), PortalQuaternion.getVerticalQuaternion(out));
      }

      public static Formula createFromPlanes(Direction in, Direction inUp, Direction out, Direction outUp) {
         return createFromFaces(in.getOpposite(), in == Direction.UP ? inUp : inUp.getOpposite(), out, out == Direction.DOWN ? outUp : outUp.getOpposite());
      }

      public float[] applyPositionalRotation(float[] ori) {
         if (this.noRotation) {
            return ori;
         } else {
            float[] applied = new float[3];
            PortalQuaternion qPos = new PortalQuaternion(ori[0], ori[1], ori[2], 0.0F);
            qPos = this.qHI.mul(qPos).mul(this.conjQHI);
            qPos = this.qVI.mul(qPos).mul(this.conjQVI);
            qPos = this.conjQVO.mul(qPos).mul(this.qVO);
            qPos = this.conjQHO.mul(qPos).mul(this.qHO);
            applied[0] = qPos.x;
            applied[1] = qPos.y;
            applied[2] = qPos.z;
            return applied;
         }
      }

      public float[] applyRotationalRotation(float[] ori) {
         if (this.noRotation) {
            return PortalQuaternion.NO_ROTATION_FLOAT;
         } else {
            PortalQuaternion qRot = PortalQuaternion.createQuaternionFromZXYEuler(ori[1], ori[0], ori[2]);
            qRot = qRot.mul(this.conjQHI);
            if (!PortalQuaternion.identical(this.qVI, PortalQuaternion.NO_ROTATION_QUAT)) {
               qRot = qRot.mul(this.qVI);
            }

            if (!PortalQuaternion.identical(this.qVO, PortalQuaternion.NO_ROTATION_QUAT)) {
               qRot = qRot.mul(this.conjQVO);
            }

            qRot = qRot.mul(this.qHO);
            float[] angles = PortalQuaternion.createZXYEulerFromQuaternion(qRot);
            return new float[]{angles[1] - ori[0], angles[0] - ori[1], angles[2] - ori[2]};
         }
      }

      static {
         NO_ROTATION = new Formula(PortalQuaternion.NO_ROTATION_QUAT, PortalQuaternion.NO_ROTATION_QUAT);
      }
   }
}
