package com.example.render3d

import android.graphics.Color as AndroidColor
import android.opengl.GLES20
import android.opengl.Matrix

internal class DrawContext3D(
    val shader: ShaderProgram3D,
    val boxMesh: Mesh3D,
    val cylZMesh: Mesh3D,
    val cylXMesh: Mesh3D,
    val tankMesh: Mesh3D,
    val rampMesh: Mesh3D,
    val coneMesh: Mesh3D,
    val mirrorQuadMesh: Mesh3D
) {
    val vpMatrix = FloatArray(16)
    val modelMatrix = FloatArray(16)
    val mvpMatrix = FloatArray(16)
    val tempMatrix = FloatArray(16)

    fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        alpha: Float = 1f, spec: Float = 0.15f, emissive: Float = 0f,
        yawDeg: Float = 0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(boxMesh, r, g, b, alpha, spec, emissive)
    }

    fun drawRamp(x: Float, y: Float, z: Float, sx: Float, sy: Float, sz: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(rampMesh, 0.85f, 0.38f, 0.10f, 1f, 0.2f, 0.05f)
    }

    fun drawCone(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(coneMesh, r, g, b, 1f, 0.05f, 0f)
    }

    fun drawBoxOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        alpha: Float = 1f, spec: Float = 0.25f, emissive: Float = 0f,
        rotZDeg: Float = 0f, rotXDeg: Float = 0f, rotYDeg: Float = 0f
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        if (rotYDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotYDeg, 0f, 1f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotZDeg, 0f, 0f, 1f)
        if (rotXDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotXDeg, 1f, 0f, 0f)
        Matrix.scaleM(tempMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)
        commitDraw(boxMesh, r, g, b, alpha, spec, emissive)
    }

    fun drawTankOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        spec: Float = 0.55f,
        rotZDeg: Float = 0f
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        if (rotZDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotZDeg, 0f, 0f, 1f)
        Matrix.scaleM(tempMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)
        commitDraw(tankMesh, r, g, b, 1f, spec, 0f)
    }

    fun drawCylinderZOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        diameter: Float, widthZ: Float,
        r: Float, g: Float, b: Float,
        spec: Float = 0.25f,
        emissive: Float = 0f
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        Matrix.scaleM(tempMatrix, 0, diameter, diameter, widthZ)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)
        commitDraw(cylZMesh, r, g, b, 1f, spec, emissive)
    }

    fun drawCylinderXOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        lengthX: Float, diameter: Float,
        r: Float, g: Float, b: Float,
        spec: Float = 0.55f,
        emissive: Float = 0f,
        rotZDeg: Float = 0f,
        rotYDeg: Float = 0f
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        if (rotYDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotYDeg, 0f, 1f, 0f)
        if (rotZDeg != 0f) Matrix.rotateM(tempMatrix, 0, rotZDeg, 0f, 0f, 1f)
        Matrix.scaleM(tempMatrix, 0, lengthX, diameter, diameter)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)
        commitDraw(cylXMesh, r, g, b, 1f, spec, emissive)
    }

    fun drawConeOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        sx: Float, sy: Float, sz: Float,
        r: Float, g: Float, b: Float,
        emissive: Float = 0f
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        Matrix.rotateM(tempMatrix, 0, 90f, 0f, 0f, 1f)
        Matrix.scaleM(tempMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)
        commitDraw(coneMesh, r, g, b, 1f, 0.1f, emissive)
    }

    fun drawMirrorGlassOn(
        parent: FloatArray,
        lx: Float, ly: Float, lz: Float,
        height: Float, width: Float,
        rotYDeg: Float,
        mirrorTexId: Int
    ) {
        Matrix.setIdentityM(tempMatrix, 0)
        Matrix.translateM(tempMatrix, 0, lx, ly, lz)
        Matrix.rotateM(tempMatrix, 0, rotYDeg, 0f, 1f, 0f)
        Matrix.scaleM(tempMatrix, 0, 1f, height, width)
        Matrix.multiplyMM(modelMatrix, 0, parent, 0, tempMatrix, 0)

        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)

        if (mirrorTexId != 0) {
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mirrorTexId)
            GLES20.glUniform1i(shader.uTexture, 0)
            GLES20.glUniform1f(shader.uUseTexture, 1f)
            GLES20.glUniform1f(shader.uMirrorFlip, 1f)
        } else {
            GLES20.glUniform1f(shader.uUseTexture, 0f)
            GLES20.glUniform1f(shader.uMirrorFlip, 0f)
            GLES20.glUniform4f(shader.uColor, 0.56f, 0.64f, 0.72f, 1f)
            GLES20.glUniform1f(shader.uSpecular, 0.95f)
            GLES20.glUniform1f(shader.uEmissive, 0.18f)
        }
        mirrorQuadMesh.draw(shader)
        GLES20.glUniform1f(shader.uUseTexture, 0f)
        GLES20.glUniform1f(shader.uMirrorFlip, 0f)
    }

    fun commitDraw(
        mesh: Mesh3D,
        r: Float, g: Float, b: Float,
        alpha: Float, spec: Float, emissive: Float
    ) {
        GLES20.glUniform1f(shader.uUseTexture, 0f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uMvpMatrix, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(shader.uModelMatrix, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(shader.uColor, r, g, b, alpha)
        GLES20.glUniform1f(shader.uSpecular, spec)
        GLES20.glUniform1f(shader.uEmissive, emissive)
        mesh.draw(shader)
    }

    companion object {
        fun parseHexRgb(hex: String, fbR: Float, fbG: Float, fbB: Float): FloatArray {
            return try {
                val c = AndroidColor.parseColor(hex)
                floatArrayOf(
                    AndroidColor.red(c) / 255f,
                    AndroidColor.green(c) / 255f,
                    AndroidColor.blue(c) / 255f
                )
            } catch (_: Throwable) {
                floatArrayOf(fbR, fbG, fbB)
            }
        }
    }
}
