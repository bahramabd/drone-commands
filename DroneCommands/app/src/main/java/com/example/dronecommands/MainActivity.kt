package com.example.dronecommands

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.dronecommands.ui.theme.DroneCommandsTheme
import java.io.File

class MainActivity : ComponentActivity() {

    private var mediaRecorder: MediaRecorder? = null
    private var outputFilePath: String = ""

    companion object {
        const val TAG = "AudioRecorder"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Define the output file path where the recording will be saved in the Downloads directory
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        outputFilePath = "${downloadsDir?.absolutePath}/audiorecord.3gp"

        setContent {
            DroneCommandsTheme {
                AudioRecorder()
            }
        }
    }

    @Composable
    fun AudioRecorder() {
        var hasPermission by remember { mutableStateOf(false) }
        var isRecording by remember { mutableStateOf(false) }

        // Request microphone and storage permissions
        val requestPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            hasPermission = permissions[Manifest.permission.RECORD_AUDIO] == true &&
                    permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE] == true

            Log.d(TAG, "Permissions result: RECORD_AUDIO = ${permissions[Manifest.permission.RECORD_AUDIO]}, " +
                    "WRITE_EXTERNAL_STORAGE = ${permissions[Manifest.permission.WRITE_EXTERNAL_STORAGE]}")
        }

        // Check if permissions are granted
        LaunchedEffect(Unit) {
            val audioPermissionGranted = ContextCompat.checkSelfPermission(
                this@MainActivity, Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED

            val storagePermissionGranted = ContextCompat.checkSelfPermission(
                this@MainActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED

            hasPermission = audioPermissionGranted && storagePermissionGranted

            if (!hasPermission) {
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.RECORD_AUDIO,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                )
            }
        }

        // UI for controlling audio recording
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (hasPermission) {
                if (isRecording) {
                    Button(onClick = {
                        Log.d(TAG, "Stop Recording button clicked")
                        stopRecording()
                        isRecording = false
                    }) {
                        Text("Stop Recording")
                    }
                } else {
                    Button(onClick = {
                        Log.d(TAG, "Start Recording button clicked")
                        startRecording()
                        isRecording = true
                    }) {
                        Text("Start Recording")
                    }
                }
            } else {
                Text("Please grant microphone and storage permissions to use this feature.")
            }
        }
    }

    private fun startRecording() {
        try {
            Log.d(TAG, "Initializing MediaRecorder for recording")
            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                setOutputFile(outputFilePath)

                prepare()
                start()
            }
            Log.d(TAG, "Recording started successfully")
        } catch (e: Exception) {
            Log.e(TAG, "Error starting MediaRecorder", e)
        }
    }

    private fun stopRecording() {
        try {
            Log.d(TAG, "Stopping MediaRecorder")
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
            Log.d(TAG, "Recording stopped and file saved at: $outputFilePath")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping MediaRecorder", e)
        } finally {
            mediaRecorder = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (mediaRecorder != null) {
            stopRecording()
        }
    }
}
