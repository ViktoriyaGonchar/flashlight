package com.flashlight

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.os.Build

class FlashlightController(private val context: Context) {
    private val cameraManager: CameraManager by lazy {
        context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    }
    
    private var cameraId: String? = null
    private var isFlashlightOn = false
    
    init {
        try {
            cameraId = cameraManager.cameraIdList[0]
        } catch (e: Exception) {
            cameraId = null
        }
    }
    
    fun isFlashlightAvailable(): Boolean {
        return cameraId != null
    }
    
    fun isFlashlightOn(): Boolean {
        return isFlashlightOn
    }
    
    fun turnOnFlashlight() {
        if (!isFlashlightAvailable()) return
        
        try {
            cameraId?.let { id ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    cameraManager.setTorchMode(id, true)
                    isFlashlightOn = true
                }
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }
    
    fun turnOffFlashlight() {
        if (!isFlashlightAvailable()) return
        
        try {
            cameraId?.let { id ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    cameraManager.setTorchMode(id, false)
                    isFlashlightOn = false
                }
            }
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }
    
    fun toggleFlashlight() {
        if (isFlashlightOn) {
            turnOffFlashlight()
        } else {
            turnOnFlashlight()
        }
    }
}

