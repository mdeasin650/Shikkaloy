package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.core.AppLanguage
import com.example.model.EducationBoard
import com.example.model.PageOrientation
import com.example.model.PageSizeOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_question_bd_prefs")

data class UserSettings(
    val appLanguage: AppLanguage = AppLanguage.BANGLA,
    val darkTheme: Boolean = false,
    val teacherName: String = "শিক্ষক / প্রশ্ন প্রণেতা",
    val institutionName: String = "আদর্শ উচ্চ বিদ্যালয় ও কলেজ, ঢাকা",
    val institutionLogoUri: String = "",
    val defaultBoard: EducationBoard = EducationBoard.DHAKA,
    val defaultClassLevel: Int = 9,
    val defaultPageSize: PageSizeOption = PageSizeOption.A4,
    val defaultOrientation: PageOrientation = PageOrientation.PORTRAIT,
    val defaultFontSizeSp: Int = 11,
    val localAccountEmail: String = "",
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val TEACHER_NAME = stringPreferencesKey("teacher_name")
        val INSTITUTION_NAME = stringPreferencesKey("institution_name")
        val INSTITUTION_LOGO_URI = stringPreferencesKey("institution_logo_uri")
        val DEFAULT_BOARD = stringPreferencesKey("default_board")
        val DEFAULT_CLASS = intPreferencesKey("default_class")
        val DEFAULT_PAGE_SIZE = stringPreferencesKey("default_page_size")
        val DEFAULT_ORIENTATION = stringPreferencesKey("default_orientation")
        val DEFAULT_FONT_SIZE = intPreferencesKey("default_font_size")
        val LOCAL_ACCOUNT_EMAIL = stringPreferencesKey("local_account_email")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val langCode = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.BANGLA.code
        UserSettings(
            appLanguage = AppLanguage.entries.firstOrNull { it.code == langCode } ?: AppLanguage.BANGLA,
            darkTheme = prefs[Keys.DARK_THEME] ?: false,
            teacherName = prefs[Keys.TEACHER_NAME] ?: "শিক্ষক / প্রশ্ন প্রণেতা",
            institutionName = prefs[Keys.INSTITUTION_NAME] ?: "আদর্শ উচ্চ বিদ্যালয় ও কলেজ, ঢাকা",
            institutionLogoUri = prefs[Keys.INSTITUTION_LOGO_URI] ?: "",
            defaultBoard = EducationBoard.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_BOARD] }
                ?: EducationBoard.DHAKA,
            defaultClassLevel = prefs[Keys.DEFAULT_CLASS] ?: 9,
            defaultPageSize = PageSizeOption.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_PAGE_SIZE] }
                ?: PageSizeOption.A4,
            defaultOrientation = PageOrientation.entries.firstOrNull { it.name == prefs[Keys.DEFAULT_ORIENTATION] }
                ?: PageOrientation.PORTRAIT,
            defaultFontSizeSp = prefs[Keys.DEFAULT_FONT_SIZE] ?: 11,
            localAccountEmail = prefs[Keys.LOCAL_ACCOUNT_EMAIL] ?: "",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.APP_LANGUAGE] = language.code }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun updateProfileAndDefaults(
        teacherName: String,
        institutionName: String,
        institutionLogoUri: String,
        defaultBoard: EducationBoard,
        defaultClassLevel: Int,
        defaultPageSize: PageSizeOption,
        defaultOrientation: PageOrientation,
        defaultFontSizeSp: Int,
        localAccountEmail: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TEACHER_NAME] = teacherName
            prefs[Keys.INSTITUTION_NAME] = institutionName
            prefs[Keys.INSTITUTION_LOGO_URI] = institutionLogoUri
            prefs[Keys.DEFAULT_BOARD] = defaultBoard.name
            prefs[Keys.DEFAULT_CLASS] = defaultClassLevel
            prefs[Keys.DEFAULT_PAGE_SIZE] = defaultPageSize.name
            prefs[Keys.DEFAULT_ORIENTATION] = defaultOrientation.name
            prefs[Keys.DEFAULT_FONT_SIZE] = defaultFontSizeSp
            prefs[Keys.LOCAL_ACCOUNT_EMAIL] = localAccountEmail
        }
    }
}
