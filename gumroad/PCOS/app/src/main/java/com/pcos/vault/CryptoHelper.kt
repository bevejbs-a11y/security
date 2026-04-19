package com.pcos.vault

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File

class CryptoHelper(private val context: Context) {

    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    fun encryptFile(sourceFile: File, destinationFile: File) {
        val encryptedFile = EncryptedFile.Builder(
            context,
            destinationFile,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        sourceFile.inputStream().use { input ->
            encryptedFile.openFileOutput().use { output ->
                input.copyTo(output)
            }
        }
    }

    fun decryptFile(encryptedFile: File, destinationFile: File) {
        val encFile = EncryptedFile.Builder(
            context,
            encryptedFile,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        encFile.openFileInput().use { input ->
            destinationFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}
