package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.charset.Charset
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CipherActivity : AppCompatActivity() {
    private val KEY_ALIAS = "manual_key_4_0"
    private val FILE_NAME = "tajne_manual.txt"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cipher)

        // Zmiana tytułu na górze
        findViewById<TextView>(R.id.tvTitle).text = "Zadanie: 4.0 (Manual Cipher)"

        // Nawigacja do 4.5
        findViewById<Button>(R.id.btnNextLevel).setOnClickListener {
            startActivity(Intent(this, BiometricActivity::class.java))
        }

        val etInput = findViewById<EditText>(R.id.etInput)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnLoad = findViewById<Button>(R.id.btnLoad)

        createKeyIfNotExists()

        btnSave.setOnClickListener {
            try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
                val iv = cipher.iv
                val encrypted = cipher.doFinal(etInput.text.toString().toByteArray())

                FileOutputStream(File(filesDir, FILE_NAME)).use {
                    it.write(iv.size)
                    it.write(iv)
                    it.write(encrypted)
                }
                Toast.makeText(this, "Zapisano Cipherem!", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) { e.printStackTrace() }
        }

        btnLoad.setOnClickListener {
            try {
                FileInputStream(File(filesDir, FILE_NAME)).use { fis ->
                    val ivSize = fis.read()
                    val iv = ByteArray(ivSize)
                    fis.read(iv)
                    val encrypted = fis.readBytes()

                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))

                    tvOutput.text = String(cipher.doFinal(encrypted))
                }
            } catch (e: Exception) { e.printStackTrace() }
        }
    }
    private fun getSecretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        return (ks.getEntry(KEY_ALIAS, null) as KeyStore.SecretKeyEntry).secretKey
    }
    private fun createKeyIfNotExists() {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (!ks.containsAlias(KEY_ALIAS)) {
            val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            kg.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build())
            kg.generateKey()
        }
    }
}