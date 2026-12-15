package com.example.render3d

import android.opengl.GLES20
import android.util.Log

internal class ShaderProgram3D {
    private val programId: Int

    val aPosition: Int
    val aNormal: Int
    val aTexCoord: Int
    val uMvpMatrix: Int
    val uModelMatrix: Int
    val uColor: Int
    val uLightDir: Int
    val uCameraPos: Int
    val uFogColor: Int
    val uFogNear: Int
    val uFogFar: Int
    val uSpecular: Int
    val uEmissive: Int
    val uUseTexture: Int
    val uMirrorFlip: Int
    val uTexture: Int
    val uColorFilterMode: Int
    val uAmbientTint: Int

    init {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        programId = GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vs)
            GLES20.glAttachShader(prog, fs)
            GLES20.glLinkProgram(prog)
            val status = IntArray(1)
            GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, status, 0)
            if (status[0] == 0) {
                Log.e("Shader3D", "Link error: ${GLES20.glGetProgramInfoLog(prog)}")
            }
        }
        aPosition = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormal = GLES20.glGetAttribLocation(programId, "aNormal")
        aTexCoord = GLES20.glGetAttribLocation(programId, "aTexCoord")
        uMvpMatrix = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrix = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColor = GLES20.glGetUniformLocation(programId, "uColor")
        uLightDir = GLES20.glGetUniformLocation(programId, "uLightDir")
        uCameraPos = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uFogColor = GLES20.glGetUniformLocation(programId, "uFogColor")
        uFogNear = GLES20.glGetUniformLocation(programId, "uFogNear")
        uFogFar = GLES20.glGetUniformLocation(programId, "uFogFar")
        uSpecular = GLES20.glGetUniformLocation(programId, "uSpecular")
        uEmissive = GLES20.glGetUniformLocation(programId, "uEmissive")
        uUseTexture = GLES20.glGetUniformLocation(programId, "uUseTexture")
        uMirrorFlip = GLES20.glGetUniformLocation(programId, "uMirrorFlip")
        uTexture = GLES20.glGetUniformLocation(programId, "uTexture")
        uColorFilterMode = GLES20.glGetUniformLocation(programId, "uColorFilterMode")
        uAmbientTint = GLES20.glGetUniformLocation(programId, "uAmbientTint")
    }

    fun use() {
        GLES20.glUseProgram(programId)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e("Shader3D", "Compile error: ${GLES20.glGetShaderInfoLog(shader)}")
        }
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec2 aTexCoord;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTexCoord;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                vWorldPos = worldPos.xyz;
                vNormal = normalize(mat3(uModelMatrix) * aNormal);
                vTexCoord = aTexCoord;
                gl_Position = uMvpMatrix * vec4(aPosition, 1.0);
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform vec3 uFogColor;
            uniform float uFogNear;
            uniform float uFogFar;
            uniform float uSpecular;
            uniform float uEmissive;
            uniform float uUseTexture;
            uniform float uMirrorFlip;
            uniform sampler2D uTexture;
            uniform float uColorFilterMode;
            uniform vec3 uAmbientTint;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTexCoord;
            void main() {
                vec3 finalRgb;
                if (uUseTexture > 0.5) {
                    vec2 uv = vTexCoord;
                    if (uMirrorFlip > 0.5) {
                        uv.x = 1.0 - uv.x;
                    }
                    vec3 texRgb = texture2D(uTexture, clamp(uv, 0.01, 0.99)).rgb;
                    // Subtle tinted mirror reflection glass feel
                    finalRgb = mix(texRgb, vec3(0.85, 0.92, 0.98), 0.08);
                } else {
                    vec3 n = normalize(vNormal);
                    vec3 l = normalize(uLightDir);
                    float ndotl = max(dot(n, l), 0.0);
                    float hemi = 0.29 + 0.16 * max(n.y, 0.0);
                    vec3 viewDir = normalize(uCameraPos - vWorldPos);
                    vec3 halfDir = normalize(l + viewDir);
                    float spec = pow(max(dot(n, halfDir), 0.0), 26.0) * uSpecular;
                    vec3 litColor = uColor.rgb * (hemi * uAmbientTint + ndotl * 0.78 * uAmbientTint + uEmissive) + vec3(spec);
                    float dist = length(uCameraPos - vWorldPos);
                    float fogFactor = clamp((dist - uFogNear) / max(uFogFar - uFogNear, 1.0), 0.0, 1.0);
                    finalRgb = mix(litColor, uFogColor, fogFactor);
                }
                // Optional Photo Studio color grading
                if (uColorFilterMode > 0.5) {
                    if (uColorFilterMode < 1.5) {
                        // Cinema: warm highlights & crisp contrast
                        finalRgb = clamp((finalRgb - 0.5) * 1.15 + 0.5 + vec3(0.04, 0.01, -0.03), 0.0, 1.0);
                    } else if (uColorFilterMode < 2.5) {
                        // High contrast
                        finalRgb = clamp((finalRgb - 0.5) * 1.32 + 0.5, 0.0, 1.0);
                    } else if (uColorFilterMode < 3.5) {
                        // Retro film
                        float luma = dot(finalRgb, vec3(0.299, 0.587, 0.114));
                        finalRgb = clamp(mix(vec3(luma), finalRgb, 0.65) + vec3(0.06, 0.03, -0.04), 0.0, 1.0);
                    } else {
                        // Cool night neon
                        finalRgb = clamp(finalRgb * vec3(0.90, 0.98, 1.12), 0.0, 1.0);
                    }
                }
                gl_FragColor = vec4(finalRgb, uColor.a);
            }
        """
    }
}
