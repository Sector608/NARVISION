// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

/** Identidade obtida pelo PackageManager; não carrega nem executa código do APK recebido. */
internal data class UpdatePackageIdentity(
    val packageName: String,
    val versionName: String?,
    val versionCode: Long,
    val signers: Set<String>,
)

/** Atualização no lugar, sem trocar pacote, limpar dados ou aceitar assinatura diferente. */
internal fun verifyUpdateIdentity(installed: UpdatePackageIdentity, incoming: UpdatePackageIdentity, expectedVersion: String) {
    check(incoming.packageName == installed.packageName && incoming.versionName == expectedVersion) {
        "O pacote não corresponde a esta atualização"
    }
    check(incoming.versionCode > installed.versionCode) { "A atualização não é mais recente que o aplicativo instalado" }
    check(installed.signers.isNotEmpty() && installed.signers == incoming.signers) {
        "A assinatura da atualização é diferente do NARVISION instalado"
    }
}
