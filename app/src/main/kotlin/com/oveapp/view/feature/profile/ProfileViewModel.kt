package com.oveapp.view.feature.profile

import androidx.lifecycle.viewModelScope
import com.oveapp.view.base.BaseViewModel
import kotlinx.coroutines.launch

class ProfileViewModel : BaseViewModel<ProfileUiState, ProfileUiEvent>() {

    override fun initialState(): ProfileUiState = ProfileUiState()

    fun onEditProfileClick() {
        viewModelScope.launch {
            _uiEvent.emit(ProfileUiEvent.ShowToast("点击编辑资料"))
        }
    }
}
