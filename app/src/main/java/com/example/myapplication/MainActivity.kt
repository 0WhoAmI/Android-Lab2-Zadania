package com.example.myapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKeys
import java.io.File
import java.nio.charset.Charset

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Obsługa nawigacji
        findViewById<Button>(R.id.btnNextLevel).setOnClickListener {
            startActivity(Intent(this, CipherActivity::class.java))
        }

        // --- KOD ZADANIA 3.5 (SD CARD) ---
        val etInput = findViewById<EditText>(R.id.etInput)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnLoad = findViewById<Button>(R.id.btnLoad)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        }
        val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        val secretFileName = "tajne_sd.bin"

        btnSave.setOnClickListener {
            try {
                val file = File(Environment.getExternalStorageDirectory(), secretFileName)
                if (file.exists()) file.delete()

                val encryptedFile = EncryptedFile.Builder(
                    file, this, masterKeyAlias,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
                ).build()

                encryptedFile.openFileOutput().use {
                    it.write(etInput.text.toString().toByteArray())
                }
                Toast.makeText(this, "Zapisano na SD (EncryptedFile)", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) { e.printStackTrace() }
        }

        btnLoad.setOnClickListener {
            try {
                val file = File(Environment.getExternalStorageDirectory(), secretFileName)
                val encryptedFile = EncryptedFile.Builder(
                    file, this, masterKeyAlias,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
                ).build()

                val bytes = encryptedFile.openFileInput().readBytes()
                tvOutput.text = String(bytes, Charset.defaultCharset())
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
}