package cn.aurorian.ers.client.animator;

public record KeyframeAnimation(float duration, BoneKeyframes[] boneKeyframes, boolean looping) {

    public BoneKeyframes getBoneKeyframes(String boneName) {
        for (BoneKeyframes kf : boneKeyframes) {
            if (kf.boneName().equals(boneName)) {
                return kf;
            }
        }
        return null;
    }

    public record BoneKeyframes(
            String boneName,
            float[] times,
            float[] rotX,
            float[] rotY,
            float[] rotZ,
            float[] posX,
            float[] posY,
            float[] posZ,
            float[] scaleX,
            float[] scaleY,
            float[] scaleZ) {

        public boolean hasRotX() {
            return rotX != null && rotX.length > 0;
        }

        public boolean hasRotY() {
            return rotY != null && rotY.length > 0;
        }

        public boolean hasRotZ() {
            return rotZ != null && rotZ.length > 0;
        }

        public boolean hasPosX() {
            return posX != null && posX.length > 0;
        }

        public boolean hasPosY() {
            return posY != null && posY.length > 0;
        }

        public boolean hasPosZ() {
            return posZ != null && posZ.length > 0;
        }

        public boolean hasScaleX() {
            return scaleX != null && scaleX.length > 0;
        }

        public boolean hasScaleY() {
            return scaleY != null && scaleY.length > 0;
        }

        public boolean hasScaleZ() {
            return scaleZ != null && scaleZ.length > 0;
        }
    }
}
