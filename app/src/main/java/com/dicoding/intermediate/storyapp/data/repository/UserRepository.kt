package com.dicoding.intermediate.storyapp.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.liveData
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.liveData
import com.dicoding.intermediate.storyapp.data.model.UserModel
import com.dicoding.intermediate.storyapp.data.paging.PagingStory
import com.dicoding.intermediate.storyapp.data.preference.UserPreference
import com.dicoding.intermediate.storyapp.data.response.AddStoryResponse
import com.dicoding.intermediate.storyapp.data.response.DetailStoryResponse
import com.dicoding.intermediate.storyapp.data.response.ListStoryItem
import com.dicoding.intermediate.storyapp.data.response.ListStoryResponse
import com.dicoding.intermediate.storyapp.data.response.LoginResponse
import com.dicoding.intermediate.storyapp.data.response.RegisterResponse
import com.dicoding.intermediate.storyapp.data.response.Story
import com.dicoding.intermediate.storyapp.data.retrofit.ApiService
import com.dicoding.intermediate.storyapp.ui.common.MessageState
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.HttpException
import retrofit2.Response
import java.io.File

class UserRepository private constructor(private val apiService: ApiService, private val userPreference: UserPreference) {
    private val _detailStory = MutableLiveData<Story>()
    val detailStory: LiveData<Story> = _detailStory

    private val _listStoryWithLocation = MutableLiveData<List<ListStoryItem>>()
    val listStoryWithLocation: LiveData<List<ListStoryItem>> = _listStoryWithLocation

    fun signUp(name: String, email: String, password: String) = liveData {
        emit(MessageState.Loading)
        try {
            val successResponse = apiService.register(name, email, password)
            val message = successResponse.message
            emit(MessageState.Success(message))
        } catch (e: HttpException) {
            val errorMessage: String
            if (e.code() == 400) {
                errorMessage = "Email already taken"
                emit(MessageState.Error(errorMessage))
            } else {
                val jsonInString = e.response()?.errorBody()?.string()
                val errorBody = Gson().fromJson(jsonInString, RegisterResponse::class.java)
                errorMessage = errorBody.message.toString()
                emit(MessageState.Error(errorMessage))
            }
        }
    }

    fun signIn(email: String, password: String) = liveData {
        emit(MessageState.Loading)
        try {
            val successResponse = apiService.login(email, password)
            val data = successResponse.loginResult?.token
            emit(MessageState.Success(data))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = Gson().fromJson(errorBody, LoginResponse::class.java)
            emit(MessageState.Error(errorResponse.message!!))
        }
    }

    fun getAllStory(token: String): LiveData<PagingData<ListStoryItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 5
            ),
            pagingSourceFactory = {
                PagingStory(apiService,"Bearer $token")
            }
        ).liveData
    }

    fun getDetailStory(token: String, id: String) {
        val client = apiService.detailStory("Bearer $token", id)
        client.enqueue(object : Callback<DetailStoryResponse> {
            override fun onResponse(call: Call<DetailStoryResponse>, response: Response<DetailStoryResponse>) {
                if (response.isSuccessful) {
                    _detailStory.value = response.body()?.story!!
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<DetailStoryResponse>, t: Throwable) {
                Log.e(TAG, "onFailure: ${t.message.toString()}")
            }
        })
    }

    fun uploadStory(token: String, imageFile: File, caption: String) = liveData {
        emit(MessageState.Loading)
        val requestCaption = caption.toRequestBody("text/plain".toMediaType())
        val requestImageFile = imageFile.asRequestBody("image/jpeg".toMediaType())
        val multipartBody = MultipartBody.Part.createFormData("photo", imageFile.name, requestImageFile)
        try {
            val successResponse = apiService.addStory("Bearer $token", multipartBody, requestCaption)
            emit(MessageState.Success(successResponse))
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = Gson().fromJson(errorBody, AddStoryResponse::class.java)
            emit(MessageState.Error(errorResponse.message))
        }
    }

    fun getStoryWithLocation(token: String) {
        val client = apiService.getStoriesWithLocation("Bearer $token")
        client.enqueue(object : Callback<ListStoryResponse> {
            override fun onResponse(call: Call<ListStoryResponse>, response: Response<ListStoryResponse>) {
                if (response.isSuccessful) {
                    _listStoryWithLocation.value = response.body()?.listStory
                } else {
                    Log.e(TAG, "onFailureLocation: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<ListStoryResponse>, t: Throwable) {
                Log.e(TAG, "onFailureLocation: ${t.message.toString()}")
            }
        })
    }

    fun getSession(): Flow<UserModel> {
        return userPreference.getSession()
    }

    suspend fun saveSession(user: UserModel) {
        userPreference.saveSession(user)
    }

    suspend fun signOut() {
        userPreference.signOut()
        instance = null
    }

    companion object {
        private const val TAG = "MainViewModel"

        @Volatile
        private var instance: UserRepository? = null
        fun getInstance(apiService: ApiService, userPreference: UserPreference) =
            instance ?: synchronized(this) {
                instance ?: UserRepository(apiService, userPreference)
            }.also { instance = it }
    }
}