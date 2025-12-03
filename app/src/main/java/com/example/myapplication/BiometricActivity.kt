package com.example.myapplication

import android.os.Bundle
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.nio.charset.Charset
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class BiometricActivity : AppCompatActivity() {

    // ZMIANA NA 5.0: Nowa nazwa, żeby wymusić wygenerowanie nowego klucza
    private val KEY_NAME = "SuperTajnyKluczNa50"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_biometric)

        val btnAction = findViewById<Button>(R.id.btnBioLogcat)

        // 1. Konfiguracja Biometrii
        val executor = ContextCompat.getMainExecutor(this)

        val biometricPrompt = BiometricPrompt(this, executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)

                    try {
                        // Tutaj dostajemy Cipher, który został "odblokowany" przez odcisk palca
                        val cipher = result.cryptoObject?.cipher
                        if (cipher != null) {
                            val tekstDoSzyfrowania = "To jest rozwiązanie na ocenę 5.0!"
                            val encryptedBytes = cipher.doFinal(tekstDoSzyfrowania.toByteArray(Charset.defaultCharset()))

                            // Wyświetlenie w LogCat
                            val encryptedString = Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
                            val ivString = Base64.encodeToString(cipher.iv, Base64.DEFAULT)

                            Log.i("LAB_04", "=== ZADANIE 5.0 (SECURE) ===")
                            Log.i("LAB_04", "Tekst jawny: $tekstDoSzyfrowania")
                            Log.i("LAB_04", "IV: $ivString")
                            Log.i("LAB_04", "Szyfrogram: $encryptedString")

                            Toast.makeText(applicationContext, "Zadanie 5.0 Zaliczone! Sprawdź LogCat.", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Log.e("LAB_04", "Błąd 5.0: ${e.message}")
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(applicationContext, "Błąd: $errString", Toast.LENGTH_SHORT).show()
                }
            })

        // 2. Konfiguracja PromptInfo (API 28 Safe)
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Zadanie 5.0")
            .setSubtitle("Autoryzacja klucza kryptograficznego") // Zmiana opisu
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText("Anuluj")
            .build()

        // 3. Obsługa przycisku
        btnAction.setOnClickListener {
            try {
                // Generowanie bezpiecznego klucza (Logika 5.0)
                generateKey50()

                // Pobranie Ciphera
                val cipher = getCipher()

                if (cipher != null) {
                    // Przekazanie Ciphera do biometrii - to jest moment,
                    // gdzie system sprawdza, czy klucz wymaga autoryzacji
                    biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
                }
            } catch (e: Exception) {
                Log.e("LAB_04", "Critical Error: ${e.message}")
                e.printStackTrace()
                Toast.makeText(this, "Błąd startu: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- KLUCZOWA ZMIANA DLA 5.0 ---
    private fun generateKey50() {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        // Sprawdzamy czy klucz istnieje. Jeśli zmieniliśmy nazwę KEY_NAME, to wejdzie w if-a.
        if (!keyStore.containsAlias(KEY_NAME)) {
            val keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"
            )

            val builder = KeyGenParameterSpec.Builder(
                KEY_NAME,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                .setKeySize(256)
                .setUserAuthenticationRequired(true) // Wymaga biometrii do każdego użycia klucza
                .setInvalidatedByBiometricEnrollment(true) // Nowy palec = klucz traci ważność (bezpieczeństwo)

            keyGenerator.init(builder.build())
            keyGenerator.generateKey()
        }
    }

    private fun getCipher(): Cipher? {
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            val secretKey = keyStore.getKey(KEY_NAME, null) as SecretKey

            val cipher = Cipher.getInstance(
                KeyProperties.KEY_ALGORITHM_AES + "/"
                        + KeyProperties.BLOCK_MODE_CBC + "/"
                        + KeyProperties.ENCRYPTION_PADDING_PKCS7
            )
            // Tutaj inicjalizujemy Cipher. Ponieważ klucz wymaga autoryzacji,
            // ten Cipher będzie "zablokowany" dopóki nie przejdzie przez BiometricPrompt.
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            cipher
        } catch (e: Exception) {
            // Częsty błąd: KeyPermanentlyInvalidatedException (gdy zmienisz palce w ustawieniach)
            Log.e("LAB_04", "Cipher init error: ${e.message}")
            null
        }
    }
}