package com.example.projetosegurancainfo2

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object SecurePrefs {
    // Nome do arquivo de preferências
    // /data/data/seu.app/shared_prefs/secure_prefs.xml
    private const val FILE_NAME = "secure_prefs"
    // AES algoritmo simétrico
    // GCM modo moderno (seguro + autenticação)
    // NoPadding  não precisa padding nesse modo
    private const val TRANSFORMATION = "AES/GCM/NoPadding"

    @Volatile
    private var instance: SharedPreferences? = null
    private lateinit var secretKey: SecretKey

    fun get(context: Context): SharedPreferences {
        if (!::secretKey.isInitialized) {
            secretKey = generateKey()
        }

        return instance ?: synchronized(this) {
            instance ?: context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
                .also { instance = it }
        }
    }

    private fun generateKey(): SecretKey {
        val keyGenerator = KeyGenerator.getInstance("AES")
        keyGenerator.init(256)
        return keyGenerator.generateKey()
    }

    fun encrypt(value: String): String {
        // cipher responsavel por fazer a critpografia
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // inicializa o cipher para encriptação
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        // vetor de inicialização
        val iv = cipher.iv
        // executa a criptogria
        val encryptedBytes = cipher.doFinal(value.toByteArray())
        // concatena o IV com os bytes criptografados
        val combined = iv + encryptedBytes
        // converte a criptografia para base 64
        return Base64.encodeToString(combined, Base64.DEFAULT)
    }

    fun decrypt(value: String): String {
        // decodifica a string para bytes
        val decoded = Base64.decode(value, Base64.DEFAULT)
        // pegar os 12 primeiros bytes que são o iv
        val iv = decoded.copyOfRange(0, 12)
        // executa a descriptografia
        val encryptedBytes = decoded.copyOfRange(12, decoded.size)
        // cipher responsavel por fazer a critpografia
        val cipher = Cipher.getInstance(TRANSFORMATION)
        // inicializa o cipher para desencriptação
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
        // executa a descriptografia
        val decryptedBytes = cipher.doFinal(encryptedBytes)
        return String(decryptedBytes)
    }
}