package com.aiyakuaile.clonespace.util.independent

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.android.apksig.ApkSigner
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate
import java.util.Calendar
import javax.security.auth.x500.X500Principal

/**
 * Dedicated signing identity for independent copies.
 *
 * The RSA key lives in AndroidKeyStore under its own alias and never leaves
 * it; apksig signs through JCA, which AndroidKeyStore backs. Every
 * independent copy (all spaces, all originals) shares this one identity, so
 * updates of an independent copy verify against the previous install.
 * Losing the key (app data cleared / reinstall) means existing independent
 * copies can no longer be updated in place and must be uninstalled first.
 */
internal object IndependentSigningKey {

    private const val KEY_ALIAS = "clonespace_independent_signing"
    private const val SIGNER_NAME = "CLONESPACE"

    private val lock = Any()

    /** Signs [unsignedApk] into [signedApk] with APK Signature Scheme v2+v3. */
    fun sign(unsignedApk: File, signedApk: File) {
        val (privateKey, certificate) = keyAndCertificate()
        val signerConfig = ApkSigner.SignerConfig.Builder(
            SIGNER_NAME, privateKey, listOf(certificate)
        ).build()
        ApkSigner.Builder(listOf(signerConfig))
            .setInputApk(unsignedApk)
            .setOutputApk(signedApk)
            // Independent copies only ever install on this device
            // (minSdk 33), so v1/JAR signing is unnecessary weight.
            .setV1SigningEnabled(false)
            .setV2SigningEnabled(true)
            .setV3SigningEnabled(true)
            .setMinSdkVersion(24)
            .build()
            .sign()
    }

    /**
     * The existing signing certificate without generating a key, or null if
     * no key has been created yet (fresh install or cleared app data).
     */
    fun existingCertificate(): X509Certificate? = synchronized(lock) {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
        entry?.certificate as? X509Certificate
    }

    private fun keyAndCertificate(): Pair<PrivateKey, X509Certificate> =
        synchronized(lock) {
            val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val existing = keyStore.getEntry(KEY_ALIAS, null)
                as? KeyStore.PrivateKeyEntry
            if (existing != null) {
                val cert = existing.certificate as? X509Certificate
                if (cert != null) return@synchronized existing.privateKey to cert
            }
            generate(keyStore)
        }

    private fun generate(keyStore: KeyStore): Pair<PrivateKey, X509Certificate> {
        val now = Calendar.getInstance()
        val start = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val end = (now.clone() as Calendar).apply { add(Calendar.YEAR, 30) }
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY
        )
            .setKeySize(2048)
            .setDigests(KeyProperties.DIGEST_SHA256, KeyProperties.DIGEST_SHA512)
            .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
            .setCertificateSubject(
                X500Principal("CN=CloneSpace Independent, O=CloneSpace")
            )
            .setCertificateSerialNumber(BigInteger.valueOf(now.timeInMillis))
            .setCertificateNotBefore(start.time)
            .setCertificateNotAfter(end.time)
            .build()
        val generator = KeyPairGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_RSA, "AndroidKeyStore"
        )
        generator.initialize(spec)
        generator.generateKeyPair()
        val entry = keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.PrivateKeyEntry
            ?: throw IllegalStateException("generated signing key not found in AndroidKeyStore")
        val cert = entry.certificate as? X509Certificate
            ?: throw IllegalStateException("generated signing certificate missing")
        return entry.privateKey to cert
    }
}
