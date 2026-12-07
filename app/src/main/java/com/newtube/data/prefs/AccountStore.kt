package com.newtube.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.newtube.domain.model.Account
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.emptySet

@Singleton
class AccountStore @Inject constructor(
    @ApplicationContext
    private val context: Context
) {

    private val store
        get() = context.accountDatastore


    val accounts: Flow<List<Account>> = store.data.map { data ->
        (data[KEY_LOGINS] ?: emptySet()).sorted().mapNotNull { login ->

            val name = data[nameKey(login)] ?: return@mapNotNull null

            Account(
                login = login,
                name = name,
                salt = data[saltKey(login)].orEmpty(),
                passwordHash = data[passwordHashKey(login)].orEmpty(),
                avatarPath = data[avatarPathKey(login)].orEmpty(),
            )
        }
    }

    val sessions: Flow<String?> = store.data.map { preferences -> preferences[KEY_SESSIONS] }

    suspend fun find(
        login: String
    ): Account? = accounts.first().firstOrNull { account ->
        account.login == login
    }

    suspend fun setAvatar(
        login: String,
        path: String
    ) {
        store.edit { mutablePreferences ->
            mutablePreferences[avatarKey(login)] = path
        }
    }

    suspend fun add(
        account: Account
    ) {
        store.edit { mutablePreferences ->

            mutablePreferences[KEY_LOGINS] =
                (mutablePreferences[KEY_LOGINS] ?: emptySet()) + account.login
            mutablePreferences[nameKey(account.login)] = account.name
            mutablePreferences[saltKey(account.salt)] = account.salt
            mutablePreferences[passwordHashKey(account.passwordHash)] = account.passwordHash
        }

    }

    suspend fun renameAccount(
        oldLogin: String,
        newLogin: String,
        newName: String
    ) {

        store.edit { mutablePreferences ->
            val logins = (mutablePreferences[KEY_LOGINS] ?: emptySet())
            val salt = mutablePreferences[saltKey(oldLogin)].orEmpty()
            val hash = mutablePreferences[passwordHashKey(oldLogin)].orEmpty()
            val avatar = mutablePreferences[avatarKey(oldLogin)].orEmpty()

            mutablePreferences.remove(saltKey(oldLogin))
            mutablePreferences.remove(passwordHashKey(oldLogin))
            mutablePreferences.remove(nameKey(oldLogin))
            mutablePreferences.remove(avatarKey(oldLogin))

            mutablePreferences[KEY_LOGINS] = logins
            mutablePreferences[saltKey(newLogin)] = salt
            mutablePreferences[passwordHashKey(newLogin)] = hash
            mutablePreferences[nameKey(newLogin)] = newName

            if (avatar.isNotEmpty()) {
                mutablePreferences[avatarKey(newLogin)] = avatar
            }

            if (mutablePreferences[KEY_SESSIONS] == oldLogin )  mutablePreferences[KEY_SESSIONS] = newLogin

        }

    }

    suspend fun setSessions(
        login: String?
    ) {
        store.edit { mutablePreferences ->
            if (login == null) mutablePreferences.remove(KEY_SESSIONS)
            else mutablePreferences[KEY_SESSIONS] = login
        }
    }

    private companion object {

        val KEY_SESSIONS = stringPreferencesKey("sessions")

        fun avatarPathKey(login: String) = stringPreferencesKey("name_$login")

        fun avatarKey(login: String) = stringPreferencesKey("name_$login")

        fun passwordHashKey(login: String) = stringPreferencesKey("name_$login")
        fun saltKey(login: String) = stringPreferencesKey("name_$login")

        fun nameKey(login: String) = stringPreferencesKey("name_$login")

        val KEY_LOGINS = stringSetPreferencesKey("logins")

    }

}