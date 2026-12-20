package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.homadeDataStore: DataStore<Preferences> by preferencesDataStore(name = "homade_prefs")

class UserPreferencesStore(private val context: Context) {

    private object Keys {
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val UNIVERSITY = stringPreferencesKey("university")
        val FACULTY = stringPreferencesKey("faculty")
        val COHORT = stringPreferencesKey("cohort")
        val MATRIC_ID = stringPreferencesKey("matric_id")
        val IS_VERIFIED = booleanPreferencesKey("is_verified")
        val VERIFICATION_METHOD = stringPreferencesKey("verification_method")
        val IS_HOST_MODE = booleanPreferencesKey("is_host_mode")
        val PAYMENT_LABEL = stringPreferencesKey("payment_label")
    }

    val userProfile: Flow<UserProfile> = context.homadeDataStore.data.map { prefs ->
        UserProfile(
            fullName = prefs[Keys.FULL_NAME] ?: "Tobi Adeyemi",
            email = prefs[Keys.EMAIL] ?: "tobi.adeyemi@alumni.unilag.edu.ng",
            university = prefs[Keys.UNIVERSITY] ?: "University of Lagos (UNILAG)",
            faculty = prefs[Keys.FACULTY] ?: "Mechanical Engineering",
            cohort = prefs[Keys.COHORT] ?: "Class of '19",
            matricOrAlumniId = prefs[Keys.MATRIC_ID] ?: "140404028",
            isVerified = prefs[Keys.IS_VERIFIED] ?: true,
            verificationMethod = prefs[Keys.VERIFICATION_METHOD] ?: ".edu.ng Alumni Email",
            isHostMode = prefs[Keys.IS_HOST_MODE] ?: false,
            paymentLabel = prefs[Keys.PAYMENT_LABEL] ?: "Paystack · Mastercard •••• 4821",
        )
    }

    suspend fun setHostMode(enabled: Boolean) {
        context.homadeDataStore.edit { prefs ->
            prefs[Keys.IS_HOST_MODE] = enabled
        }
    }

    suspend fun updateVerification(
        email: String,
        university: String,
        faculty: String,
        cohort: String,
        matricId: String,
        method: String,
    ) {
        context.homadeDataStore.edit { prefs ->
            prefs[Keys.EMAIL] = email
            prefs[Keys.UNIVERSITY] = university
            prefs[Keys.FACULTY] = faculty
            prefs[Keys.COHORT] = cohort
            prefs[Keys.MATRIC_ID] = matricId
            prefs[Keys.VERIFICATION_METHOD] = method
            prefs[Keys.IS_VERIFIED] = true
        }
    }

    suspend fun updatePaymentLabel(label: String) {
        context.homadeDataStore.edit { prefs ->
            prefs[Keys.PAYMENT_LABEL] = label
        }
    }
}
