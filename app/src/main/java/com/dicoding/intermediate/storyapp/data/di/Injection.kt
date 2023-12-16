package com.dicoding.intermediate.storyapp.data.di

import android.content.Context
import com.dicoding.intermediate.storyapp.data.preference.UserPreference
import com.dicoding.intermediate.storyapp.data.preference.dataStore
import com.dicoding.intermediate.storyapp.data.repository.UserRepository
import com.dicoding.intermediate.storyapp.data.retrofit.ApiConfig

object Injection {
    fun provideRepository(context: Context): UserRepository {
        val apiConfig = ApiConfig.getApiService()
        val userPreference = UserPreference.getInstance(context.dataStore)
        return UserRepository.getInstance(apiConfig, userPreference)
    }
}