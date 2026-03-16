package com.contextaware.activitydetector.di

import com.contextaware.activitydetector.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the Google Generative AI (Gemini) model instance.
 *
 * The API key is read from [BuildConfig.GEMINI_API_KEY], which is populated
 * at compile time from local.properties — it is never stored in source code.
 */
@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideGenerativeModel(): GenerativeModel =
        GenerativeModel(
            modelName = "gemini-2.0-flash",   // multimodal, fast, cost-effective
            apiKey = BuildConfig.GEMINI_API_KEY
        )
}
