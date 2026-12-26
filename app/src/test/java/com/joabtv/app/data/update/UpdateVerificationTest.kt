// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

import org.junit.Assert.assertThrows
import org.junit.Test

class UpdateVerificationTest {
    private val installed = UpdatePackageIdentity("app.cenavium.android", "0.2.0-dev.3", 7, setOf("development-certificate"))
    private val incoming = installed.copy(versionName = "0.2.0", versionCode = 9)

    @Test fun atualizaMesmaInstalacaoComAssinaturaExistente() {
        verifyUpdateIdentity(installed, incoming, "0.2.0")
    }
    @Test fun assinaturaDiferenteOuAusenteNaoSubstituiInstalacao() {
        for (signers in listOf(emptySet(), setOf("another-certificate"), installed.signers + "extra")) {
            assertThrows(IllegalStateException::class.java) { verifyUpdateIdentity(installed, incoming.copy(signers = signers), "0.2.0") }
        }
        assertThrows(IllegalStateException::class.java) { verifyUpdateIdentity(installed.copy(signers = emptySet()), incoming, "0.2.0") }
    }
    @Test fun downgradeMesmoCodigoOuNomeDiferenteSaoRecusados() {
        for (code in listOf(6L, 7L)) {
            assertThrows(IllegalStateException::class.java) { verifyUpdateIdentity(installed, incoming.copy(versionCode = code), "0.2.0") }
        }
        assertThrows(IllegalStateException::class.java) { verifyUpdateIdentity(installed, incoming.copy(versionName = "9.0.0"), "0.2.0") }
    }
    @Test fun pacoteOriginalOuOutroForkNaoViraAtualizacao() {
        for (name in listOf("com.joabtv.app", "app.narvision.other")) {
            assertThrows(IllegalStateException::class.java) { verifyUpdateIdentity(installed, incoming.copy(packageName = name), "0.2.0") }
        }
    }
}
