package com.pcos.vault

import android.content.Context
import java.io.File
import java.util.UUID

class VaultManager(private val context: Context) {
    private val cryptoHelper = CryptoHelper(context)
    private val vaultDir = File(context.filesDir, "vault").apply { mkdirs() }

    fun importToVault(sourceFile: File): String {
        val fileId = UUID.randomUUID().toString()
        val encryptedFile = File(vaultDir, "$fileId.enc")
        
        cryptoHelper.encryptFile(sourceFile, encryptedFile)
        
        // Return a reference ID to store in the DB
        return fileId
    }

    fun exportFromVault(fileId: String, destinationFile: File) {
        val encryptedFile = File(vaultDir, "$fileId.enc")
        if (encryptedFile.exists()) {
            cryptoHelper.decryptFile(encryptedFile, destinationFile)
        } else {
            throw Exception("Vault file not found")
        }
    }

    fun listVaultFiles(): List<String> {
        return vaultDir.listFiles()?.map { it.nameWithoutExtension } ?: emptyList()
    }
}
