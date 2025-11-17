package com.enesay.chatapp.di

import android.content.Context
import com.microsoft.signalr.HubConnection
import com.microsoft.signalr.HubConnectionBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SignalRModule {

    @Provides
    @Singleton
    fun provideHubUrl(): String =  "http://10.0.2.2:5211/" // CHANGE: backend hub URL

    @Provides
    @Singleton
    fun provideHubConnection(@ApplicationContext context: Context, hubUrl: String): HubConnection {
        // If you need to pass access_token in query, you can append ?access_token=...
        return HubConnectionBuilder.create(hubUrl)
            //.withAutomaticReconnect()
            .build()
    }
}