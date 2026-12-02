package com.example.cloud

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AccountStatus
import com.example.model.ChatMessage
import com.example.model.Clan
import com.example.model.CloudUiState
import com.example.model.CloudUserProfile
import com.example.model.Friendship
import com.example.model.GameConfig
import com.example.model.LiveEvent
import com.example.model.PlayerProfile
import com.example.model.PublicPlayerCard
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class OnlineViewModel(
    private val repository: FirebaseGameRepository,
    val currentUserId: String,
    val isDeveloper: Boolean,
    val defaultDisplayName: String
) : ViewModel() {

    private val _selectedFriendChatId = MutableStateFlow<String?>(null)
    val selectedFriendChatId: StateFlow<String?> = _selectedFriendChatId.asStateFlow()

    private val _selectedClanId = MutableStateFlow<String?>(null)
    val selectedClanId: StateFlow<String?> = _selectedClanId.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val myCloudProfile: StateFlow<CloudUiState<CloudUserProfile?>> =
        repository.observeMyUserProfile(currentUserId).toUiState("myProfile")

    val gameConfig: StateFlow<GameConfig> =
        repository.observeGameConfig(currentUserId)
            .catch { error ->
                unwrapFirestoreOrRethrow(error, "gameConfig")
                emit(GameConfig())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = GameConfig()
            )

    val leaderboard: StateFlow<CloudUiState<List<PublicPlayerCard>>> =
        repository.observePublicLeaderboard(currentUserId).toUiState("leaderboard")

    val activeEvents: StateFlow<CloudUiState<List<LiveEvent>>> =
        repository.observeActiveEvents(currentUserId).toUiState("activeEvents")

    val friendships: StateFlow<CloudUiState<List<Friendship>>> =
        repository.observeMyFriendships(currentUserId).toUiState("friendships")

    val openClans: StateFlow<CloudUiState<List<Clan>>> =
        repository.observeOpenClans(currentUserId).toUiState("openClans")

    val myClans: StateFlow<CloudUiState<List<Clan>>> =
        repository.observeMyClans(currentUserId).toUiState("myClans")

    val friendMessages: StateFlow<CloudUiState<List<ChatMessage>>> =
        _selectedFriendChatId
            .flatMapLatest { chatId ->
                if (chatId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeFriendMessages(chatId, currentUserId)
            }
            .toUiState("friendMessages")

    val clanMessages: StateFlow<CloudUiState<List<ChatMessage>>> =
        _selectedClanId
            .flatMapLatest { clanId ->
                if (clanId.isNullOrBlank()) flowOf(emptyList())
                else repository.observeClanMessages(clanId, currentUserId)
            }
            .toUiState("clanMessages")

    val adminUsers: StateFlow<CloudUiState<List<CloudUserProfile>>> =
        if (isDeveloper) {
            repository.observeAllUsersAdmin(currentUserId).toUiState("adminUsers")
        } else {
            MutableStateFlow(CloudUiState.Success(emptyList()))
        }

    val adminEvents: StateFlow<CloudUiState<List<LiveEvent>>> =
        if (isDeveloper) {
            repository.observeAllEventsAdmin(currentUserId).toUiState("adminEvents")
        } else {
            MutableStateFlow(CloudUiState.Success(emptyList()))
        }

    fun selectFriendChat(chatId: String?) {
        _selectedFriendChatId.value = chatId
    }

    fun selectClanChat(clanId: String?) {
        _selectedClanId.value = clanId
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun syncLocalProfile(localProfile: PlayerProfile, onMergedCloud: (CloudUserProfile) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.syncProfileToCloud(localProfile, defaultDisplayName)
            result.onSuccess { cloud ->
                if (cloud != null) onMergedCloud(cloud)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage
            }
        }
    }

    fun updateIdentity(displayName: String, avatarId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateIdentity(displayName, avatarId)
                .onSuccess { onDone() }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun sendFriendRequest(myCard: PublicPlayerCard, target: PublicPlayerCard) {
        viewModelScope.launch {
            repository.sendFriendRequest(myCard, target)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun acceptFriendRequest(friendshipId: String) {
        viewModelScope.launch {
            repository.acceptFriendRequest(friendshipId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun removeFriendship(friendshipId: String) {
        viewModelScope.launch {
            repository.removeFriendship(friendshipId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun sendFriendMessage(chatId: String, myCard: PublicPlayerCard, memberUids: List<String>, text: String, onSent: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendFriendMessage(chatId, myCard, memberUids, text)
                .onSuccess { onSent() }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun createClan(myCard: PublicPlayerCard, name: String, desc: String, emblemId: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.createClan(myCard, name, desc, emblemId)
                .onSuccess { clanId ->
                    _selectedClanId.value = clanId
                    onCreated(clanId)
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun joinClan(clan: Clan, myCard: PublicPlayerCard) {
        viewModelScope.launch {
            repository.joinClan(clan, myCard)
                .onSuccess { _selectedClanId.value = clan.id }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun leaveClan(clan: Clan, myCard: PublicPlayerCard) {
        viewModelScope.launch {
            repository.leaveClan(clan, myCard)
                .onSuccess {
                    if (_selectedClanId.value == clan.id) _selectedClanId.value = null
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun sendClanMessage(clanId: String, myCard: PublicPlayerCard, memberUids: List<String>, text: String, onSent: () -> Unit = {}) {
        viewModelScope.launch {
            repository.sendClanMessage(clanId, myCard, memberUids, text)
                .onSuccess { onSent() }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    // Admin actions
    fun adminSaveConfig(config: GameConfig, successMsg: String) {
        viewModelScope.launch {
            repository.adminSaveConfig(config)
                .onSuccess { _statusBanner.value = successMsg }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminUpsertEvent(event: LiveEvent, successMsg: String) {
        viewModelScope.launch {
            repository.adminUpsertEvent(event)
                .onSuccess { _statusBanner.value = successMsg }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminDeleteEvent(eventId: String) {
        viewModelScope.launch {
            repository.adminDeleteEvent(eventId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminSeedEvents(successMsg: String) {
        viewModelScope.launch {
            repository.adminSeedDefaultEvents()
                .onSuccess { _statusBanner.value = successMsg }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun adminUpdatePlayer(
        user: CloudUserProfile,
        coins: Long,
        highestLevel: Long,
        status: AccountStatus,
        powerUpGift: Int,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.adminUpdatePlayerAccount(user, coins, highestLevel, status, powerUpGift)
                .onSuccess { _statusBanner.value = successMsg }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    private fun <T> Flow<T>.toUiState(label: String): StateFlow<CloudUiState<T>> =
        map<T, CloudUiState<T>> { CloudUiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreOrRethrow(error, label)
                emit(CloudUiState.Error(root.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = CloudUiState.Loading
            )

    private fun unwrapFirestoreOrRethrow(error: Throwable, label: String): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(TAG, "Error observing $label", root)
        return root
    }

    private companion object {
        const val TAG = "OnlineVM"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
