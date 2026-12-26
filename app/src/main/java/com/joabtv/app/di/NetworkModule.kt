// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.di

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.io.File
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideOkHttpClient(@ApplicationContext ctx: Context): OkHttpClient =
        OkHttpClient.Builder()
            // DNS-over-HTTPS Cloudflare: contorna bloqueio de DNS do provedor.
            .dns(com.joabtv.app.data.remote.AppDns.cloudflare)
            .callTimeout(45, TimeUnit.SECONDS)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            // Cache HTTP em disco: reabrir o app (ou trocar de modo, que reinicia o processo)
            // não refaz a chamada — resposta vem do disco quase instantânea.
            .cache(Cache(File(ctx.cacheDir, "api_http_cache"), 20L * 1024 * 1024))
            // Respeitar no-store/private/no-cache definidos pelo servidor.
            // Mesmo BASIC inclui URLs com tokens de addons/Xtream. Não registrar tráfego.
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.NONE
                },
            )
            .build()
}
