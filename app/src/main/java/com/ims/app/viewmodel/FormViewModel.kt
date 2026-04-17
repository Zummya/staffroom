package com.ims.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ims.app.IMSApplication
import com.ims.app.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

class FormViewModel(application: Application) : AndroidViewModel(application) {

    private val formFieldDao = (application as IMSApplication).database.formFieldDao()
    private val employeeDataDao = (application as IMSApplication).database.employeeDataDao()

    /* ── Current form type being managed / viewed ──────────── */
    private val _currentFormType = MutableStateFlow(FormType.ADMISSION)
    val currentFormType: StateFlow<FormType> = _currentFormType.asStateFlow()

    val fields: StateFlow<List<FormFieldEntity>> = _currentFormType.flatMapLatest { type ->
        formFieldDao.getFieldsByFormType(type)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    /* ── Admin: form builder ops ───────────────────────────── */

    fun setFormType(type: FormType) {
        _currentFormType.value = type
    }

    fun addField(
        formType: FormType,
        label: String,
        inputType: InputType,
        isRequired: Boolean,
        dropdownOptions: String = ""
    ) {
        viewModelScope.launch {
            val order = formFieldDao.getNextOrder(formType)
            formFieldDao.insert(
                FormFieldEntity(
                    formType = formType,
                    label = label.trim(),
                    inputType = inputType,
                    isRequired = isRequired,
                    dropdownOptions = dropdownOptions.trim(),
                    displayOrder = order
                )
            )
        }
    }

    fun updateField(field: FormFieldEntity) {
        viewModelScope.launch {
            formFieldDao.update(field)
        }
    }

    fun deleteField(fieldId: Int) {
        viewModelScope.launch {
            formFieldDao.deleteById(fieldId)
        }
    }

    /* ── Employee: form submission ops ─────────────────────── */

    private val _submittedData = MutableStateFlow<Map<String, String>>(emptyMap())
    val submittedData: StateFlow<Map<String, String>> = _submittedData.asStateFlow()

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    fun loadSubmittedData(employeeId: Int, formType: FormType) {
        viewModelScope.launch {
            val entity = employeeDataDao.getByEmployeeAndType(employeeId, formType)
            _submittedData.value = if (entity != null) {
                jsonToMap(entity.formDataJson)
            } else emptyMap()
        }
    }

    fun submitFormData(employeeId: Int, formType: FormType, data: Map<String, String>) {
        viewModelScope.launch {
            val json = mapToJson(data)
            // Check if existing record to preserve its ID for REPLACE
            val existing = employeeDataDao.getByEmployeeAndType(employeeId, formType)
            employeeDataDao.upsert(
                EmployeeDataEntity(
                    id = existing?.id ?: 0,
                    employeeId = employeeId,
                    formType = formType,
                    formDataJson = json
                )
            )
            _submitSuccess.value = true
        }
    }

    fun resetSubmitSuccess() {
        _submitSuccess.value = false
    }

    /* ── JSON helpers (org.json – no extra deps) ──────────── */

    companion object {
        fun mapToJson(map: Map<String, String>): String {
            val obj = JSONObject()
            map.forEach { (k, v) -> obj.put(k, v) }
            return obj.toString()
        }

        fun jsonToMap(json: String): Map<String, String> {
            if (json.isBlank()) return emptyMap()
            return try {
                val obj = JSONObject(json)
                val map = mutableMapOf<String, String>()
                obj.keys().forEach { key -> map[key] = obj.optString(key, "") }
                map
            } catch (e: Exception) {
                emptyMap()
            }
        }
    }
}
