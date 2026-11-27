package com.example.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiKitchenAssistant
import com.example.data.ai.DemoOcrProvider
import com.example.data.ai.GeminiVisionOcrProvider
import com.example.model.OcrReceiptResult
import com.example.model.PantryItem
import com.example.model.QadrRecipe
import com.example.model.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AiAssistantViewModel : ViewModel() {
    private val geminiOcr = GeminiVisionOcrProvider()
    private val demoOcr = DemoOcrProvider()
    private val assistant = AiKitchenAssistant()

    private val _ocrState = MutableStateFlow<UiState<OcrReceiptResult>?>(null)
    val ocrState: StateFlow<UiState<OcrReceiptResult>?> = _ocrState.asStateFlow()

    private val _parsedRecipeState = MutableStateFlow<UiState<QadrRecipe>?>(null)
    val parsedRecipeState: StateFlow<UiState<QadrRecipe>?> = _parsedRecipeState.asStateFlow()

    private val _chatResponse = MutableStateFlow<UiState<String>?>(null)
    val chatResponse: StateFlow<UiState<String>?> = _chatResponse.asStateFlow()

    fun runDemoOcr(isArabic: Boolean) {
        viewModelScope.launch {
            _ocrState.value = UiState.Loading
            val res = demoOcr.extractReceipt(null, isArabic)
            _ocrState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Demo OCR failed") }
            )
        }
    }

    fun runGeminiOcr(bitmap: Bitmap, isArabic: Boolean) {
        viewModelScope.launch {
            _ocrState.value = UiState.Loading
            val res = geminiOcr.extractReceipt(bitmap, isArabic)
            _ocrState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Receipt scan failed") }
            )
        }
    }

    fun clearOcrState() {
        _ocrState.value = null
    }

    fun parseRecipeText(rawText: String) {
        viewModelScope.launch {
            _parsedRecipeState.value = UiState.Loading
            val res = assistant.parseRecipeText(rawText)
            _parsedRecipeState.value = res.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Could not parse recipe") }
            )
        }
    }

    fun clearParsedRecipe() {
        _parsedRecipeState.value = null
    }

    fun askKitchen(question: String, pantryItems: List<PantryItem>, isArabic: Boolean) {
        if (question.isBlank()) return
        viewModelScope.launch {
            _chatResponse.value = UiState.Loading
            try {
                assistant.askKitchenStream(question, pantryItems, isArabic).collect { partial ->
                    _chatResponse.value = UiState.Success(partial)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _chatResponse.value = UiState.Error(e.localizedMessage ?: "AI request failed")
            }
        }
    }
}
