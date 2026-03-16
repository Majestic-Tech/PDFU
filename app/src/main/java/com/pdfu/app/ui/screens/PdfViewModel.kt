package com.pdfu.app.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdfu.app.domain.model.AnnotationItem
import com.pdfu.app.domain.model.DrawMode
import com.pdfu.app.data.local.PremiumPreferencesRepository
import com.pdfu.app.data.local.BillingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PdfViewModel @Inject constructor(
    private val premiumRepository: PremiumPreferencesRepository,
    private val billingRepository: BillingRepository
) : ViewModel() {

    val isPremium: StateFlow<Boolean> = premiumRepository.isPremium
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _drawMode = MutableStateFlow(DrawMode.NONE)
    val drawMode: StateFlow<DrawMode> = _drawMode.asStateFlow()

    private val _pageAnnotations = MutableStateFlow<Map<Int, List<AnnotationItem>>>(emptyMap())
    val pageAnnotations: StateFlow<Map<Int, List<AnnotationItem>>> = _pageAnnotations.asStateFlow()

    fun setDrawMode(mode: DrawMode) {
        _drawMode.value = mode
    }

    fun addAnnotation(pageIndex: Int, item: AnnotationItem) {
        _pageAnnotations.update { currentMap ->
            val currentList = currentMap[pageIndex] ?: emptyList()
            currentMap + (pageIndex to (currentList + item))
        }
    }
    
    fun clearAnnotations() {
        _pageAnnotations.value = emptyMap()
    }
    
    fun upgradeToPremium(activity: android.app.Activity) {
        billingRepository.launchBillingFlow(activity)
    }
}
