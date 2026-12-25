package net.ryuya.dev.galaxyshutter.mute.manager.data.network

import okhttp3.OkHttpClient

internal fun OkHttpClient.Builder.configureLogging(): OkHttpClient.Builder = this
