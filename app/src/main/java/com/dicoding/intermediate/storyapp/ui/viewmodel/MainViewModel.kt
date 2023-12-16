package com.dicoding.intermediate.storyapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.dicoding.intermediate.storyapp.data.model.UserModel
import com.dicoding.intermediate.storyapp.data.repository.UserRepository
import com.dicoding.intermediate.storyapp.data.response.ListStoryItem
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(private val repository: UserRepository) : ViewModel() {
    val detailStory = repository.detailStory

    val storyWithLocation = repository.listStoryWithLocation

    fun signIn(email: String, password: String) = repository.signIn(email, password)

    fun signUp(name: String, email: String, password: String) = repository.signUp(name, email, password)

    fun saveSession(user: UserModel) {
        viewModelScope.launch {
            repository.saveSession(user)
        }
    }

    fun getSession(): LiveData<UserModel> {
        return repository.getSession().asLiveData()
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    fun getAllStory(token: String): LiveData<PagingData<ListStoryItem>> = repository.getAllStory(token).cachedIn(viewModelScope)

    fun getDetailStory(token: String, id: String) = repository.getDetailStory(token, id)

    fun uploadStory(token: String, file: File, description: String) = repository.uploadStory(token, file, description)

    fun getStoryWithLocation(token: String) = repository.getStoryWithLocation(token)
}