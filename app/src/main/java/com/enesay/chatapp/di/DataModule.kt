package com.enesay.chatapp.di

import android.content.Context
import androidx.room.Room
import com.enesay.chatapp.data.repository.SignalRChatRepository
import com.enesay.chatapp.data.local.AppDatabase
import com.enesay.chatapp.data.local.MessageDao
import com.enesay.chatapp.data.repository.ChatRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "chat_db").build()

    @Provides
    fun provideMessageDao(db: AppDatabase): MessageDao = db.messageDao()

    @Provides
    @Singleton
    fun provideChatRepository(repo: SignalRChatRepository): ChatRepository = repo
}
