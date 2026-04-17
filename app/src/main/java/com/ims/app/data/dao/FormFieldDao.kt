package com.ims.app.data.dao

import androidx.room.*
import com.ims.app.data.model.FormFieldEntity
import com.ims.app.data.model.FormType
import kotlinx.coroutines.flow.Flow

@Dao
interface FormFieldDao {
    @Query("SELECT * FROM form_fields WHERE formType = :formType ORDER BY displayOrder ASC")
    fun getFieldsByFormType(formType: FormType): Flow<List<FormFieldEntity>>

    @Query("SELECT * FROM form_fields WHERE formType = :formType ORDER BY displayOrder ASC")
    suspend fun getFieldsByFormTypeOnce(formType: FormType): List<FormFieldEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(field: FormFieldEntity)

    @Update
    suspend fun update(field: FormFieldEntity)

    @Query("DELETE FROM form_fields WHERE fieldId = :fieldId")
    suspend fun deleteById(fieldId: Int)

    @Query("SELECT COALESCE(MAX(displayOrder), 0) + 1 FROM form_fields WHERE formType = :formType")
    suspend fun getNextOrder(formType: FormType): Int
}
