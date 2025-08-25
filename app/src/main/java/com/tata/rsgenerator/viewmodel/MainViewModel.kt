package com.tata.rsgenerator.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tata.rsgenerator.data.RandomStringModel
import com.tata.rsgenerator.data.RandomStringRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(private val repo: RandomStringRepository) : ViewModel() {

    private val _strings = MutableLiveData<List<RandomStringModel>>(emptyList())
    val strings: LiveData<List<RandomStringModel>> get() = _strings

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    @RequiresApi(Build.VERSION_CODES.O)
    fun generateString(maxLength: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = repo.fetchRandomString(maxLength)
            withContext(Dispatchers.Main) {
                result.onSuccess {
                    _strings.value = _strings.value!! + it
                }.onFailure {
                    _error.value = it.localizedMessage ?: "Unknown error"
                }
            }
        }
    }

    fun deleteAll() {
        _strings.value = emptyList()
    }

    fun deleteItem(item: RandomStringModel) {
        _strings.value = _strings.value?.filter { it != item }
    }
}
