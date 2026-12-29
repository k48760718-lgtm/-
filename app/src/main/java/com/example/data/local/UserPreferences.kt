package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.Major
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "darsyar_prefs")

data class UserProfileState(
    val isGradeSelected: Boolean = false,
    val gradeNumber: Int = 7,
    val major: Major = Major.NONE,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_GRADE_SELECTED = booleanPreferencesKey("is_grade_selected")
        val GRADE_NUMBER = intPreferencesKey("grade_number")
        val MAJOR_ID = stringPreferencesKey("major_id")
    }

    val userProfile: Flow<UserProfileState> = context.dataStore.data.map { prefs ->
        UserProfileState(
            isGradeSelected = prefs[Keys.IS_GRADE_SELECTED] ?: false,
            gradeNumber = prefs[Keys.GRADE_NUMBER] ?: 7,
            major = Major.fromId(prefs[Keys.MAJOR_ID]),
        )
    }

    suspend fun saveGradeSelection(gradeNumber: Int, major: Major) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_GRADE_SELECTED] = true
            prefs[Keys.GRADE_NUMBER] = gradeNumber.coerceIn(1, 12)
            prefs[Keys.MAJOR_ID] = if (gradeNumber >= 10) major.id else Major.NONE.id
        }
    }
}
