package com.newtube.data.repository

import android.net.Uri
import android.os.Build
import android.os.Message
import androidx.annotation.RequiresApi
import com.newtube.data.library.Owner
import com.newtube.data.library.VideoLibrary
import com.newtube.data.prefs.AccountStore
import com.newtube.data.state.UserState
import com.newtube.domain.model.Account
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Objects.hash
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val store: AccountStore,
    private val videoRepository: VideoRepository,
    private val videoLibrary: VideoLibrary
) : UserRepository {

    override val state: Flow<UserState> = combine(
        store.sessions,
        store.accounts
    ) { sessions, accounts ->
        val account = accounts.firstOrNull { account ->
            account.login == sessions
        }

        if (account != null) {
            UserState.SignedIn(
                login = account.login,
                name = account.name,
                avatarPath = account.avatarPath
            )
        } else {
            UserState.SignedOut
        }
    }

    override suspend fun currentOwner(): Owner? {
        return when (val st = state.first()) {

            is UserState.SignedIn -> {
                Owner(
                    name = st.name,
                    login = st.login
                )
            }

            is UserState.SignedOut -> null

        }
    }

    override suspend fun avatarOff(login: String): Flow<String> {

       val account = store.accounts.map { accounts ->
            accounts.firstOrNull{account ->
                account.login == login
            }?.avatarPath.orEmpty()
        }

       return account

    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun register(
        login: String,
        name: String,
        password: String
    ): Result<Unit> {

        val cleanLogin = login.trim().lowercase()

        val cleanName = name.trim()

        when {
            cleanName.isBlank() -> return fail("Enter a name")

            !LOGIN_RULE.matches( cleanLogin) -> return  fail("login requires 3-20 numbers latin characters and \"_\" ")

            password.length < 5 -> return  fail("password should have more than 6 symbols")
        }

        if (store.find(cleanLogin) != null) return fail("Такой логин уже занят.")

        val saltText = Base64.getEncoder().encodeToString(ByteArray(16).also { SecureRandom().nextBytes(it) })

        store.add(
            Account(
                name = cleanName,
                login = cleanLogin,
                salt = saltText,
                passwordHash = hash(
                    salt = saltText, password = password
                )
            )
        )

        store.setSessions(login = cleanLogin)

        return Result.success(Unit)

    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun signIn(
        login: String,
        password: String
    ): Result<Unit> {

        val cleanLogin = login.trim().lowercase()

        val account = store.find(cleanLogin)

        if (login != account?.login) return fail("Аккаунта с таким логином не найдено.")



        return if (account.passwordHash == hash(password = password, salt = account.salt)) {

            store.setSessions(cleanLogin)
            Result.success(Unit)

        }else {
            fail("Неверный пороль.")
        }


    }

    override suspend fun signOut() {
        store.setSessions(null)
    }

    override suspend fun updateProfile(
        newName: String,
        newLogin: String
    ): Result<Unit> {

        val current = (state.first() as? UserState.SignedIn) ?: return fail("Войдите в профиль.")


        val cleanLogin = newLogin.trim().lowercase()
        val cleanName = newName.trim()



        if (cleanLogin != current.login && store.find(cleanLogin) != null ) return fail("Такой логин уже занят.")

        if (cleanName.isEmpty())  return fail("Введите имя.")

        if( !LOGIN_RULE.matches( cleanLogin))  return  fail("login requires 3-20 numbers latin characters and \"_\" ")

        store.renameAccount(
            oldLogin = current.login,
            newLogin = cleanLogin,
            newName = cleanName
        )

        videoRepository.renameAccount(
            oldLogin = current.login,
            newLogin = cleanLogin,
            name = cleanName
        )


        return Result.success(value = Unit)



    }

    override suspend fun setAvatar(
        uri: Uri
    ): Result<Unit> {

        val current = (state.first() as? UserState.SignedIn) ?: return fail("Войдите в профиль.")

        return runCatching {

            val path = videoLibrary.copyImage(
                source = uri,
                target = videoLibrary.avatarFile(current.login)
            )

            store.setAvatar(
                current.login,
                path = path
            )



        }.fold(
            onSuccess = {
                Result.success(Unit)
            },
            onFailure = {
                Result.failure(it)
            }
        )
    }

    private companion object {
        //
        val LOGIN_RULE = Regex(
            pattern = "^[a-z0-9_]{3,20}$"
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun hash(
        password: String,
        salt: String
    ) : String {
        val digest = MessageDigest.getInstance(
            "SHA-256"
        )

        digest.update(Base64.getDecoder().decode(salt))

        return Base64.getEncoder().encodeToString(digest.digest(password.toByteArray(Charsets.UTF_8)))

    }

    private fun  fail(message: String) : Result<Unit>  = Result.failure(IllegalArgumentException(message))
}
