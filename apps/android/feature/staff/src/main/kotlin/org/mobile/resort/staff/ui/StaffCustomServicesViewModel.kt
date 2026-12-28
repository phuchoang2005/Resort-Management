package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.staff.data.StaffRepository
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem

/** ViewModel quản lý hàng đợi yêu cầu dịch vụ riêng, gửi phương án và từ chối (S4-05 / PB-27). */
class StaffCustomServicesViewModel(private val repository: StaffRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffCustomServicesUiState(isLoading = true))
    val uiState: StateFlow<StaffCustomServicesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.customServiceRequests.collect { list ->
                _uiState.update { it.copy(items = list) }
            }
        }
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadCustomServiceRequests()
                .onSuccess { list ->
                    _uiState.update { it.copy(items = list, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không thể tải danh sách dịch vụ riêng",
                        )
                    }
                }
        }
    }

    fun selectFilter(status: CustomServiceStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun openOfferDialog(item: StaffCustomServiceItem) {
        if (item.status != CustomServiceStatus.PENDING_REVIEW) return
        val preferred = parseVietnamTime(item.preferredAt)?.toVietnamIso().orEmpty()
        _uiState.update {
            it.copy(
                pendingItem = item,
                dialogMode = CustomServiceDialogMode.OFFER,
                offerForm =
                    CustomServiceOfferForm(
                        description = item.description,
                        startsAt = preferred,
                        priceVndText = "",
                        expiresAt = preferred,
                        capacityConfirmed = false,
                    ),
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun openDeclineDialog(item: StaffCustomServiceItem) {
        if (item.status != CustomServiceStatus.PENDING_REVIEW && item.status != CustomServiceStatus.OFFERED) return
        _uiState.update {
            it.copy(
                pendingItem = item,
                dialogMode = CustomServiceDialogMode.DECLINE,
                declineReason = "",
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun updateOfferDescription(value: String) {
        _uiState.update { it.copy(offerForm = it.offerForm.copy(description = value.take(500))) }
    }

    fun updateOfferStartsAt(value: String) {
        _uiState.update { it.copy(offerForm = it.offerForm.copy(startsAt = value)) }
    }

    fun updateOfferPrice(value: String) {
        _uiState.update { it.copy(offerForm = it.offerForm.copy(priceVndText = value.filter { ch -> ch.isDigit() })) }
    }

    fun updateOfferExpiresAt(value: String) {
        _uiState.update { it.copy(offerForm = it.offerForm.copy(expiresAt = value)) }
    }

    fun updateCapacityConfirmed(confirmed: Boolean) {
        _uiState.update { it.copy(offerForm = it.offerForm.copy(capacityConfirmed = confirmed)) }
    }

    fun updateDeclineReason(value: String) {
        _uiState.update { it.copy(declineReason = value.take(500)) }
    }

    fun dismissDialog() {
        _uiState.update {
            it.copy(pendingItem = null, dialogMode = null, declineReason = "", isSubmitting = false)
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    fun confirmOffer() {
        val state = _uiState.value
        val item = state.pendingItem ?: return
        if (state.isSubmitting) return
        val validationError = state.offerForm.validationError
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        val priceVnd = state.offerForm.parsedPriceVnd ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository
                .submitCustomServiceOffer(
                    requestId = item.id,
                    description = state.offerForm.description,
                    startsAt = state.offerForm.startsAt,
                    priceVnd = priceVnd,
                    expiresAt = state.offerForm.expiresAt,
                )
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            pendingItem = null,
                            dialogMode = null,
                            successMessage = "Đã gửi phương án báo giá cho khách",
                        )
                    }
                }
                .onFailure { error ->
                    val message =
                        when ((error as? ApiException)?.code) {
                            "INVALID_STATE" -> "Yêu cầu đã đổi trạng thái, danh sách đã được tải lại."
                            "IDEMPOTENCY_KEY_REUSED" -> "Khóa gửi lại không khớp nội dung trước đó."
                            else -> error.message ?: "Gửi phương án thất bại"
                        }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            pendingItem = null,
                            dialogMode = null,
                            errorMessage = message,
                        )
                    }
                }
        }
    }

    fun confirmDecline() {
        val state = _uiState.value
        val item = state.pendingItem ?: return
        if (state.isSubmitting) return
        val reason = state.declineReason.trim()
        if (reason.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập lý do từ chối") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository
                .declineCustomServiceRequest(item.id, reason)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            pendingItem = null,
                            dialogMode = null,
                            declineReason = "",
                            successMessage = "Đã từ chối yêu cầu dịch vụ riêng",
                        )
                    }
                }
                .onFailure { error ->
                    val message =
                        when ((error as? ApiException)?.code) {
                            "INVALID_STATE" -> "Yêu cầu không thể từ chối ở trạng thái hiện tại."
                            else -> error.message ?: "Từ chối yêu cầu thất bại"
                        }
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            pendingItem = null,
                            dialogMode = null,
                            declineReason = "",
                            errorMessage = message,
                        )
                    }
                }
        }
    }
}
