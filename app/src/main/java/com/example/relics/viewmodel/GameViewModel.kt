package com.example.relics.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.relics.audio.HapticKind
import com.example.relics.audio.HapticsManager
import com.example.relics.audio.SoundEffect
import com.example.relics.audio.SoundEngine
import com.example.relics.data.AlbumAssetLoader
import com.example.relics.data.CloudBackgrounds
import com.example.relics.data.AlbumDownloadState
import com.example.relics.data.AvatarCatalog
import com.example.relics.data.AvatarFrameCatalog
import com.example.relics.data.LevelCatalog
import com.example.relics.data.MetaCatalog
import com.example.relics.data.MetaProgression
import com.example.relics.data.RelicsAlbumCatalog
import com.example.relics.data.RelicsPassCatalog
import com.example.relics.engine.Match3Engine
import com.example.relics.firebase.AuthFailure
import com.example.relics.firebase.AuthHelper
import com.example.relics.firebase.FirebaseSecuritySelfTest
import com.example.relics.firebase.KingdomRepository
import com.example.relics.firebase.RpcPackOpenResult
import com.example.relics.firebase.SecuritySuiteReport
import com.example.relics.i18n.GameStrings
import com.example.relics.i18n.StringsProvider
import com.example.relics.model.AccountStatus
import com.example.relics.model.ActiveLevelState
import com.example.relics.model.AdminAuditLogItem
import com.example.relics.model.AvatarFrameId
import com.example.relics.model.BoardPhase
import com.example.relics.model.BoardPiece
import com.example.relics.model.CardRarity
import com.example.relics.model.CardTradeItem
import com.example.relics.model.ChallengeMode
import com.example.relics.model.ChatMessage
import com.example.relics.model.Clan
import com.example.relics.model.CloudUiState
import com.example.relics.model.CloudUserProfile
import com.example.relics.model.CurrencyType
import com.example.relics.model.DevAuditEntry
import com.example.relics.model.EditableLevelSpec
import com.example.relics.model.EventGoalKind
import com.example.relics.model.FeaturedCampaignSpec
import com.example.relics.model.FeaturedCampaignTier
import com.example.relics.model.FrameShardSource
import com.example.relics.model.FriendChallengeItem
import com.example.relics.model.Friendship
import com.example.relics.model.GameConfig
import com.example.relics.model.GameLanguage
import com.example.relics.model.GameSettings
import com.example.relics.model.GiftCodeSpec
import com.example.relics.model.GithubPublishConfig
import com.example.relics.model.GraphicsQuality
import com.example.relics.model.GridCoord
import com.example.relics.model.LeaderboardSeasonInfo
import com.example.relics.model.LevelBatchRecord
import com.example.relics.model.LevelDefinition
import com.example.relics.model.LevelValidationResult
import com.example.relics.model.LiveEvent
import com.example.relics.model.LocalLevelOverlaySnapshot
import com.example.relics.model.MilestoneReward
import com.example.relics.model.NightmareScenario
import com.example.relics.model.ObstacleGoalKind
import com.example.relics.model.ObstacleType
import com.example.relics.model.OtaClientState
import com.example.relics.model.OtaConstants
import com.example.relics.model.OtaPatchMode
import com.example.relics.model.OtaSourceLabel
import com.example.relics.model.OtaSyncPhase
import com.example.relics.model.PackType
import com.example.relics.model.PieceType
import com.example.relics.model.PlayerProfile
import com.example.relics.model.PowerUpType
import com.example.relics.model.PublicMailItem
import com.example.relics.model.PublicPlayerCard
import com.example.relics.model.RemoteLiveContentPayload
import com.example.relics.model.ScreenRoute
import com.example.relics.model.ShopOffer
import com.example.relics.model.SpecialType
import com.example.relics.model.StagedInternalUpdate
import com.example.relics.model.StagedLevelPack
import com.example.relics.model.SupportReportItem
import com.example.relics.model.TransactionLedgerEntry
import com.example.relics.model.VfxEvent
import com.example.relics.model.VfxKind
import com.example.relics.model.compareSemver
import com.example.relics.model.coordKey
import com.example.relics.model.generateDeterministicPlayerCode
import com.example.relics.model.isSevenDigitNumericCode
import com.example.relics.model.parseCoordKey
import com.example.relics.storage.GithubOtaService
import com.example.relics.storage.InternalUpdateParseResult
import com.example.relics.storage.LevelPackManager
import com.example.relics.storage.LevelValidator
import com.example.relics.storage.LocalLevelOverlayStore
import com.example.relics.storage.LocalPreferencesRepository
import com.example.relics.storage.OtaCheckResult
import com.example.relics.storage.ZipStageResult
import com.google.firebase.auth.FirebaseUser
import java.io.InputStream
import java.util.UUID
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.JsonPrimitive
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

@OptIn(ExperimentalCoroutinesApi::class)
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = LocalPreferencesRepository(application)
    private val levelOverlayStore = LocalLevelOverlayStore(application)
    private val otaService = GithubOtaService(application, prefs)
    private val soundEngine = SoundEngine(application)
    private val haptics = HapticsManager(application)
    private val repository = KingdomRepository(application)
    private val albumAssetLoader = AlbumAssetLoader(application)
    private val securitySelfTest = FirebaseSecuritySelfTest(application)
    private val nextVfxId = AtomicLong(1L)

    val albumDownloadState: StateFlow<AlbumDownloadState> = albumAssetLoader.state
    fun getCachedAlbumBitmap(assetPath: String): ImageBitmap? = albumAssetLoader.getCachedBitmap(assetPath)

    private val _route = MutableStateFlow(ScreenRoute.MAIN_MENU)
    val route: StateFlow<ScreenRoute> = _route.asStateFlow()

    private val initialSignedInUid: String? = AuthHelper.safeCurrentUser()?.uid
    private var activeProfileUid: String? = initialSignedInUid
    private var activeScopeHadLocalSave: Boolean = run {
        prefs.migrateLegacyProfileIfNeeded(initialSignedInUid)
        prefs.hasSavedProfileForAccount(initialSignedInUid)
    }

    private val _profile = MutableStateFlow(prefs.loadProfileForAccount(initialSignedInUid))
    val profile: StateFlow<PlayerProfile> = _profile.asStateFlow()

    private val _settings = MutableStateFlow(prefs.loadSettings())
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    val strings: StateFlow<GameStrings> = _settings
        .map { StringsProvider.stringsFor(it.language) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, StringsProvider.stringsFor(_settings.value.language))

    private val _activeLevel = MutableStateFlow<ActiveLevelState?>(null)
    val activeLevel: StateFlow<ActiveLevelState?> = _activeLevel.asStateFlow()

    private val _levelPreviewTarget = MutableStateFlow<LevelDefinition?>(null)
    val levelPreviewTarget: StateFlow<LevelDefinition?> = _levelPreviewTarget.asStateFlow()

    // Dialog visibility states
    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showPauseDialog = MutableStateFlow(false)
    val showPauseDialog: StateFlow<Boolean> = _showPauseDialog.asStateFlow()

    private val _showExitConfirmDialog = MutableStateFlow(false)
    val showExitConfirmDialog: StateFlow<Boolean> = _showExitConfirmDialog.asStateFlow()

    private val _showRestartConfirmDialog = MutableStateFlow(false)
    val showRestartConfirmDialog: StateFlow<Boolean> = _showRestartConfirmDialog.asStateFlow()

    private val _showShopDialog = MutableStateFlow(false)
    val showShopDialog: StateFlow<Boolean> = _showShopDialog.asStateFlow()

    private val _showDailyDialog = MutableStateFlow(false)
    val showDailyDialog: StateFlow<Boolean> = _showDailyDialog.asStateFlow()

    private val _showQuestsDialog = MutableStateFlow(false)
    val showQuestsDialog: StateFlow<Boolean> = _showQuestsDialog.asStateFlow()

    private val _showRelicHallDialog = MutableStateFlow(false)
    val showRelicHallDialog: StateFlow<Boolean> = _showRelicHallDialog.asStateFlow()

    private val _showMilestoneVaultDialog = MutableStateFlow(false)
    val showMilestoneVaultDialog: StateFlow<Boolean> = _showMilestoneVaultDialog.asStateFlow()

    private val _showAuthPromptDialog = MutableStateFlow(false)
    val showAuthPromptDialog: StateFlow<Boolean> = _showAuthPromptDialog.asStateFlow()

    private val _showAvatarPickerDialog = MutableStateFlow(false)
    val showAvatarPickerDialog: StateFlow<Boolean> = _showAvatarPickerDialog.asStateFlow()

    private val _showDevConsoleDialog = MutableStateFlow(false)
    val showDevConsoleDialog: StateFlow<Boolean> = _showDevConsoleDialog.asStateFlow()

    private val _showLiveEventsDialog = MutableStateFlow(false)
    val showLiveEventsDialog: StateFlow<Boolean> = _showLiveEventsDialog.asStateFlow()

    private val _showInGameUpdateDialog = MutableStateFlow(false)
    val showInGameUpdateDialog: StateFlow<Boolean> = _showInGameUpdateDialog.asStateFlow()

    private val _showMailboxDialog = MutableStateFlow(false)
    val showMailboxDialog: StateFlow<Boolean> = _showMailboxDialog.asStateFlow()

    private val _showRedeemCodeDialog = MutableStateFlow(false)
    val showRedeemCodeDialog: StateFlow<Boolean> = _showRedeemCodeDialog.asStateFlow()

    private val _showSupportReportDialog = MutableStateFlow(false)
    val showSupportReportDialog: StateFlow<Boolean> = _showSupportReportDialog.asStateFlow()

    private val _stagedInternalUpdate = MutableStateFlow<StagedInternalUpdate?>(null)
    val stagedInternalUpdate: StateFlow<StagedInternalUpdate?> = _stagedInternalUpdate.asStateFlow()

    private val _internalUpdateMessage = MutableStateFlow<String?>(null)
    val internalUpdateMessage: StateFlow<String?> = _internalUpdateMessage.asStateFlow()

    // Auth & Cloud States
    private val _currentUser = MutableStateFlow(AuthHelper.safeCurrentUser())
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _authRefreshTick = MutableStateFlow(0)

    val isDeveloper: StateFlow<Boolean> = combine(_currentUser, _authRefreshTick) { user, _ ->
        AuthHelper.isDeveloperUser(user)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AuthHelper.isDeveloperUser(AuthHelper.safeCurrentUser()))

    val isDeveloperEmail: StateFlow<Boolean> = combine(_currentUser, _authRefreshTick) { user, _ ->
        AuthHelper.isDeveloperEmail(user)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AuthHelper.isDeveloperEmail(AuthHelper.safeCurrentUser()))

    val isEmailVerified: StateFlow<Boolean> = combine(_currentUser, _authRefreshTick) { user, _ ->
        user?.isEmailVerified == true
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AuthHelper.safeCurrentUser()?.isEmailVerified == true)

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    private val _authInfoMessage = MutableStateFlow<String?>(null)
    val authInfoMessage: StateFlow<String?> = _authInfoMessage.asStateFlow()

    private val _accountStatus = MutableStateFlow(AccountStatus.ACTIVE)
    val accountStatus: StateFlow<AccountStatus> = _accountStatus.asStateFlow()

    private val _activeBanUntilMs = MutableStateFlow(0L)
    val activeBanUntilMs: StateFlow<Long> = _activeBanUntilMs.asStateFlow()

    private val _activeBanReason = MutableStateFlow("")
    val activeBanReason: StateFlow<String> = _activeBanReason.asStateFlow()

    private val _remoteConfig = MutableStateFlow(GameConfig.DEFAULT)
    val remoteConfig: StateFlow<GameConfig> = _remoteConfig.asStateFlow()

    private val _otaPayload = MutableStateFlow<RemoteLiveContentPayload?>(null)
    val otaPayload: StateFlow<RemoteLiveContentPayload?> = _otaPayload.asStateFlow()

    val featuredCampaigns: StateFlow<List<FeaturedCampaignSpec>> = _otaPayload
        .map { payload ->
            if (payload == null) emptyList()
            else buildList {
                payload.featuredCampaign?.let { add(it) }
                addAll(payload.featuredCampaigns)
            }.filter { it.active }.distinctBy { it.id }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _selectedFeaturedCampaignId = MutableStateFlow<String?>(null)

    val featuredCampaign: StateFlow<FeaturedCampaignSpec?> =
        combine(featuredCampaigns, _selectedFeaturedCampaignId) { list, selectedId ->
            list.firstOrNull { it.id == selectedId } ?: list.firstOrNull()
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _otaState = MutableStateFlow(
        OtaClientState(feedUrl = prefs.loadOtaFeedUrl())
    )
    val otaState: StateFlow<OtaClientState> = _otaState.asStateFlow()

    val effectiveConfig: StateFlow<GameConfig> = combine(_remoteConfig, _otaPayload) { cfg, payload ->
        val ov = payload?.liveConfigOverride ?: return@combine cfg
        cfg.copy(
            guestMaxLevel = ov.guestMaxLevel ?: cfg.guestMaxLevel,
            globalCoinMultiplier = ov.globalCoinMultiplier ?: cfg.globalCoinMultiplier,
            announcementAr = ov.announcementAr ?: cfg.announcementAr,
            announcementEn = ov.announcementEn ?: cfg.announcementEn,
            seasonTitleAr = ov.seasonTitleAr ?: cfg.seasonTitleAr,
            seasonTitleEn = ov.seasonTitleEn ?: cfg.seasonTitleEn,
            maintenanceMode = ov.maintenanceMode ?: cfg.maintenanceMode
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, GameConfig.DEFAULT)

    private val _leaderboardState = MutableStateFlow<CloudUiState<List<PublicPlayerCard>>>(CloudUiState.Loading)
    val leaderboardState: StateFlow<CloudUiState<List<PublicPlayerCard>>> = _leaderboardState.asStateFlow()

    private val _cloudEvents = MutableStateFlow<List<LiveEvent>>(emptyList())
    private val _eventsError = MutableStateFlow<String?>(null)
    private val _eventsLoaded = MutableStateFlow(false)

    val activeEventsState: StateFlow<CloudUiState<List<LiveEvent>>> =
        combine(_cloudEvents, _otaPayload, _eventsError, _eventsLoaded, _currentUser) { cloud, payload, err, loaded, user ->
            val otaEvents = payload?.events.orEmpty().filter { it.activeFlag }
            val merged = LinkedHashMap<String, LiveEvent>()
            cloud.forEach { merged[it.id] = it }
            otaEvents.forEach { if (!merged.containsKey(it.id)) merged[it.id] = it }
            val list = merged.values.toList()
            when {
                err != null && list.isEmpty() -> CloudUiState.Error(err)
                user != null && !loaded && list.isEmpty() -> CloudUiState.Loading
                else -> CloudUiState.Success(list)
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, CloudUiState.Success(emptyList()))

    private val _friendshipsState = MutableStateFlow<CloudUiState<List<Friendship>>>(CloudUiState.Success(emptyList()))
    val friendshipsState: StateFlow<CloudUiState<List<Friendship>>> = _friendshipsState.asStateFlow()

    private val _openClansState = MutableStateFlow<CloudUiState<List<Clan>>>(CloudUiState.Success(emptyList()))
    val openClansState: StateFlow<CloudUiState<List<Clan>>> = _openClansState.asStateFlow()

    private val _myClansState = MutableStateFlow<CloudUiState<List<Clan>>>(CloudUiState.Success(emptyList()))
    val myClansState: StateFlow<CloudUiState<List<Clan>>> = _myClansState.asStateFlow()

    private val _selectedFriendChatId = MutableStateFlow<String?>(null)
    val selectedFriendChatId: StateFlow<String?> = _selectedFriendChatId.asStateFlow()

    private val _friendMessagesState = MutableStateFlow<CloudUiState<List<ChatMessage>>>(CloudUiState.Success(emptyList()))
    val friendMessagesState: StateFlow<CloudUiState<List<ChatMessage>>> = _friendMessagesState.asStateFlow()

    private val _selectedClanId = MutableStateFlow<String?>(null)
    val selectedClanId: StateFlow<String?> = _selectedClanId.asStateFlow()

    private val _clanMessagesState = MutableStateFlow<CloudUiState<List<ChatMessage>>>(CloudUiState.Success(emptyList()))
    val clanMessagesState: StateFlow<CloudUiState<List<ChatMessage>>> = _clanMessagesState.asStateFlow()

    private val _adminUsersState = MutableStateFlow<CloudUiState<List<CloudUserProfile>>>(CloudUiState.Success(emptyList()))
    val adminUsersState: StateFlow<CloudUiState<List<CloudUserProfile>>> = _adminUsersState.asStateFlow()

    private val _adminEventsState = MutableStateFlow<CloudUiState<List<LiveEvent>>>(CloudUiState.Success(emptyList()))
    val adminEventsState: StateFlow<CloudUiState<List<LiveEvent>>> = _adminEventsState.asStateFlow()

    private val _publicMailState = MutableStateFlow<List<PublicMailItem>>(emptyList())
    val publicMailState: StateFlow<List<PublicMailItem>> = _publicMailState.asStateFlow()

    val unreadPublicMailCount: StateFlow<Int> = combine(_publicMailState, _profile) { mails, prof ->
        mails.count { mail ->
            mail.id !in prof.readPublicMailIds || (mail.hasAttachableGift && mail.id !in prof.claimedPublicMailIds)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _giftCodesAdminState = MutableStateFlow<List<GiftCodeSpec>>(emptyList())
    val giftCodesAdminState: StateFlow<List<GiftCodeSpec>> = _giftCodesAdminState.asStateFlow()

    private val _mySupportReportsState = MutableStateFlow<List<SupportReportItem>>(emptyList())
    val mySupportReportsState: StateFlow<List<SupportReportItem>> = _mySupportReportsState.asStateFlow()

    private val _adminSupportReportsState = MutableStateFlow<List<SupportReportItem>>(emptyList())
    val adminSupportReportsState: StateFlow<List<SupportReportItem>> = _adminSupportReportsState.asStateFlow()

    private val _adminGithubPat = MutableStateFlow(prefs.loadAdminGithubPat())
    val adminGithubPat: StateFlow<String> = _adminGithubPat.asStateFlow()

    private val _githubPublishConfig = MutableStateFlow(prefs.loadGithubPublishConfig())
    val githubPublishConfig: StateFlow<GithubPublishConfig> = _githubPublishConfig.asStateFlow()

    private val _isPublishingToGithub = MutableStateFlow(false)
    val isPublishingToGithub: StateFlow<Boolean> = _isPublishingToGithub.asStateFlow()

    private val _githubPublishStatus = MutableStateFlow<String?>(null)
    val githubPublishStatus: StateFlow<String?> = _githubPublishStatus.asStateFlow()

    private val _onlineStatusBanner = MutableStateFlow<String?>(null)
    val onlineStatusBanner: StateFlow<String?> = _onlineStatusBanner.asStateFlow()

    // Profile, Studio, Editor & ZIP Pack States
    private val _levelOverlaySnapshot = MutableStateFlow(levelOverlayStore.loadSnapshot())
    val levelOverlaySnapshot: StateFlow<LocalLevelOverlaySnapshot> = _levelOverlaySnapshot.asStateFlow()

    private val _stagedLevelPack = MutableStateFlow<StagedLevelPack?>(null)
    val stagedLevelPack: StateFlow<StagedLevelPack?> = _stagedLevelPack.asStateFlow()

    private val _editorDraftSpec = MutableStateFlow(
        levelOverlayStore.loadDraftSpec() ?: defaultEditorSpec(
            suggestedNumber = maxOf(201, (levelOverlayStore.loadSnapshot().customLevels.maxOfOrNull { it.number } ?: 200) + 1)
        )
    )
    val editorDraftSpec: StateFlow<EditableLevelSpec> = _editorDraftSpec.asStateFlow()

    private val _editorUndoStack = MutableStateFlow<List<EditableLevelSpec>>(emptyList())
    private val _editorRedoStack = MutableStateFlow<List<EditableLevelSpec>>(emptyList())
    val canUndoEditor: StateFlow<Boolean> = _editorUndoStack.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val canRedoEditor: StateFlow<Boolean> = _editorRedoStack.map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _isEditorPlaytest = MutableStateFlow(false)
    val isEditorPlaytest: StateFlow<Boolean> = _isEditorPlaytest.asStateFlow()

    private val _devAuditLog = MutableStateFlow(levelOverlayStore.loadAuditLog())
    val devAuditLog: StateFlow<List<DevAuditEntry>> = _devAuditLog.asStateFlow()

    private val _inspectedPlayerCard = MutableStateFlow<PublicPlayerCard?>(null)
    val inspectedPlayerCard: StateFlow<PublicPlayerCard?> = _inspectedPlayerCard.asStateFlow()

    private val _packImportMessage = MutableStateFlow<String?>(null)
    val packImportMessage: StateFlow<String?> = _packImportMessage.asStateFlow()

    private val _leaderboardSeasonInfo = MutableStateFlow(AvatarFrameCatalog.currentSeasonInfo())
    val leaderboardSeasonInfo: StateFlow<LeaderboardSeasonInfo> = _leaderboardSeasonInfo.asStateFlow()

    // Dual Economy, Ledger, Pass, Album, Clan Roster, Challenges & Security Self-Test States
    private val _transactionsState = MutableStateFlow<List<TransactionLedgerEntry>>(emptyList())
    val transactionsState: StateFlow<List<TransactionLedgerEntry>> = _transactionsState.asStateFlow()

    private val _cardTradesState = MutableStateFlow<List<CardTradeItem>>(emptyList())
    val cardTradesState: StateFlow<List<CardTradeItem>> = _cardTradesState.asStateFlow()

    private val _friendChallengesState = MutableStateFlow<List<FriendChallengeItem>>(emptyList())
    val friendChallengesState: StateFlow<List<FriendChallengeItem>> = _friendChallengesState.asStateFlow()

    private val _activeChallenge = MutableStateFlow<FriendChallengeItem?>(null)
    val activeChallenge: StateFlow<FriendChallengeItem?> = _activeChallenge.asStateFlow()

    private val _clanMembersMap = MutableStateFlow<Map<String, List<PublicPlayerCard>>>(emptyMap())
    val clanMembersMap: StateFlow<Map<String, List<PublicPlayerCard>>> = _clanMembersMap.asStateFlow()

    private val _searchedPlayerResult = MutableStateFlow<PublicPlayerCard?>(null)
    val searchedPlayerResult: StateFlow<PublicPlayerCard?> = _searchedPlayerResult.asStateFlow()

    private val _searchedPlayerNotFound = MutableStateFlow(false)
    val searchedPlayerNotFound: StateFlow<Boolean> = _searchedPlayerNotFound.asStateFlow()

    private val _isSearchingPlayer = MutableStateFlow(false)
    val isSearchingPlayer: StateFlow<Boolean> = _isSearchingPlayer.asStateFlow()

    private val _adminAuditLogsState = MutableStateFlow<List<AdminAuditLogItem>>(emptyList())
    val adminAuditLogsState: StateFlow<List<AdminAuditLogItem>> = _adminAuditLogsState.asStateFlow()

    private val _levelBatchesState = MutableStateFlow<List<LevelBatchRecord>>(emptyList())
    val levelBatchesState: StateFlow<List<LevelBatchRecord>> = _levelBatchesState.asStateFlow()

    private val _lastPackOpenResult = MutableStateFlow<RpcPackOpenResult?>(null)
    val lastPackOpenResult: StateFlow<RpcPackOpenResult?> = _lastPackOpenResult.asStateFlow()

    private val _isEconomyActionPending = MutableStateFlow(false)
    val isEconomyActionPending: StateFlow<Boolean> = _isEconomyActionPending.asStateFlow()

    private val _securityReportState = MutableStateFlow<SecuritySuiteReport?>(null)
    val securityReportState: StateFlow<SecuritySuiteReport?> = _securityReportState.asStateFlow()

    private val _isSecurityTestRunning = MutableStateFlow(false)
    val isSecurityTestRunning: StateFlow<Boolean> = _isSecurityTestRunning.asStateFlow()

    private var albumDownloadJob: Job? = null

    private fun newIdempKey(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}"

    // Sync bookkeeping
    private var hasCompletedInitialSync = false
    private var lastCloudStamp: String = ""
    private var lastPushedSignature: String = ""
    private var pushDebounceJob: Job? = null
    private var activeCloudClanId: String? = null
    private var activeCloudClanName: String? = null

    // Gameplay jobs
    private var boardOperationJob: Job? = null
    private var hintJob: Job? = null
    private var nightmareJob: Job? = null
    private var bannerClearJob: Job? = null
    private var moveCounterInLevel = 0
    private var pendingNavigateToOnlineAfterAuth = false

    init {
        LevelCatalog.setLocalCustomLevelsOverlay(_levelOverlaySnapshot.value.customLevels)
        _profile.update { prof ->
            val normalizedAvatar = AvatarCatalog.normalizeAvatarId(prof.equippedAvatarId)
            val unlockedAv = AvatarCatalog.computeUnlockedAvatars(prof)
            val safeCode = if (isSevenDigitNumericCode(prof.playerCode)) prof.playerCode else generateDeterministicPlayerCode(initialSignedInUid)
            val safeRa = prof.effectiveRa
            prof.copy(
                playerCode = safeCode,
                legacyPlayerCode = prof.legacyPlayerCode.ifBlank {
                    if (!isSevenDigitNumericCode(prof.playerCode) && prof.playerCode.isNotBlank()) prof.playerCode else ""
                },
                coins = safeRa,
                raBalance = safeRa,
                economySchemaVersion = max(2, prof.economySchemaVersion),
                equippedAvatarId = if (normalizedAvatar in unlockedAv) normalizedAvatar else "avatar_prince",
                unlockedAvatars = unlockedAv,
                sessionsPlayed = prof.sessionsPlayed + 1
            )
        }
        soundEngine.applySettings(_settings.value)
        soundEngine.startMusic()
        haptics.enabled = _settings.value.vibrationEnabled

        // Apply cached OTA (or initial bundled baseline) immediately before checking remote diff
        val initialBaseline = prefs.loadCachedOtaPayload() ?: otaService.loadBundledPayload()
        if (initialBaseline != null) {
            val src = if (prefs.loadCachedOtaPayload() != null) OtaSourceLabel.CACHE else OtaSourceLabel.BUNDLED
            applyOtaPayload(initialBaseline, src, markAsSynced = false)
            if (prefs.loadCachedOtaPayload() == null) {
                prefs.saveCachedOtaPayload(initialBaseline)
                prefs.saveLastSeenOtaRevision(initialBaseline.contentRevision)
            }
        }
        viewModelScope.launch {
            syncOtaNow(isAuto = true)
        }

        // Observe Firebase Auth state
        viewModelScope.launch {
            AuthHelper.observeAuthState().collectLatest { user ->
                switchActiveProfileScope(user?.uid)
                _currentUser.value = user
                _authRefreshTick.update { it + 1 }
            }
        }

        // Gate all user/global Firestore listeners strictly behind non-null FirebaseUser
        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(null)
                else repository.observeMyUserProfile(user.uid).catch { emit(null) }
            }.collectLatest { cloudProfile ->
                val user = _currentUser.value ?: return@collectLatest
                handleCloudProfileSnapshot(user, cloudProfile)
            }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(GameConfig.DEFAULT)
                else repository.observeGameConfig(user.uid).catch { emit(GameConfig.DEFAULT) }
            }.collectLatest { cfg ->
                _remoteConfig.value = cfg
                val remoteFeed = cfg.otaFeedUrl.trim()
                if (remoteFeed.startsWith("http://", true) || remoteFeed.startsWith("https://", true)) {
                    if (remoteFeed != _otaState.value.feedUrl) {
                        val saved = prefs.saveOtaFeedUrl(remoteFeed)
                        _otaState.update { it.copy(feedUrl = saved) }
                        syncOtaNow(overrideUrl = saved, isAuto = true)
                    }
                }
            }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) {
                    flowOf(CloudUiState.Success(emptyList()))
                } else {
                    _leaderboardState.value = CloudUiState.Loading
                    repository.observePublicLeaderboard(user.uid)
                        .map<List<PublicPlayerCard>, CloudUiState<List<PublicPlayerCard>>> { CloudUiState.Success(it) }
                        .catch { emit(CloudUiState.Error(it.message ?: "Error loading leaderboard")) }
                }
            }.collectLatest { _leaderboardState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) {
                    _eventsLoaded.value = true
                    _eventsError.value = null
                    flowOf(emptyList())
                } else {
                    _eventsLoaded.value = false
                    repository.observeActiveEvents(user.uid).catch { e ->
                        _eventsError.value = e.message
                        emit(emptyList())
                    }
                }
            }.collectLatest { list ->
                _cloudEvents.value = list
                _eventsLoaded.value = true
            }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(CloudUiState.Success(emptyList()))
                else repository.observeMyFriendships(user.uid)
                    .map<List<Friendship>, CloudUiState<List<Friendship>>> { CloudUiState.Success(it) }
                    .catch { emit(CloudUiState.Error(it.message ?: "Error")) }
            }.collectLatest { _friendshipsState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(CloudUiState.Success(emptyList()))
                else repository.observeOpenClans(user.uid)
                    .map<List<Clan>, CloudUiState<List<Clan>>> { CloudUiState.Success(it) }
                    .catch { emit(CloudUiState.Error(it.message ?: "Error")) }
            }.collectLatest { _openClansState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(CloudUiState.Success(emptyList()))
                else repository.observeMyClans(user.uid)
                    .map<List<Clan>, CloudUiState<List<Clan>>> { clans ->
                        val primary = clans.firstOrNull()
                        if (primary != null) {
                            activeCloudClanId = primary.id
                            activeCloudClanName = primary.name
                            loadClanMembers(primary)
                        }
                        CloudUiState.Success(clans)
                    }
                    .catch { emit(CloudUiState.Error(it.message ?: "Error")) }
            }.collectLatest { _myClansState.value = it }
        }

        // Transactions Ledger, Card Trades & Friend Challenges listeners
        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else repository.observeTransactions(user.uid).catch { emit(emptyList()) }
            }.collectLatest { _transactionsState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else repository.observeCardTrades(user.uid).catch { emit(emptyList()) }
            }.collectLatest { _cardTradesState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else repository.observeFriendChallenges(user.uid).catch { emit(emptyList()) }
            }.collectLatest { _friendChallengesState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _selectedFriendChatId) { user, chatId -> user to chatId }
                .flatMapLatest { (user, chatId) ->
                    if (user == null || chatId.isNullOrBlank()) {
                        flowOf(CloudUiState.Success(emptyList()))
                    } else {
                        repository.observeFriendMessages(chatId, user.uid)
                            .map<List<ChatMessage>, CloudUiState<List<ChatMessage>>> { CloudUiState.Success(it) }
                            .catch { emit(CloudUiState.Error(it.message ?: "Error")) }
                    }
                }.collectLatest { _friendMessagesState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _selectedClanId) { user, clanId -> user to clanId }
                .flatMapLatest { (user, clanId) ->
                    if (user == null || clanId.isNullOrBlank()) {
                        flowOf(CloudUiState.Success(emptyList()))
                    } else {
                        repository.observeClanMessages(clanId, user.uid)
                            .map<List<ChatMessage>, CloudUiState<List<ChatMessage>>> { CloudUiState.Success(it) }
                            .catch { emit(CloudUiState.Error(it.message ?: "Error")) }
                    }
                }.collectLatest { _clanMessagesState.value = it }
        }

        // Kick non-developers out of Developer Console automatically if auth changes
        viewModelScope.launch {
            isDeveloper.collectLatest { dev ->
                if (!dev) {
                    _showDevConsoleDialog.value = false
                    if (_route.value == ScreenRoute.DEV_CONSOLE) {
                        _route.value = ScreenRoute.MAIN_MENU
                    }
                }
            }
        }

        // Developer-only admin streams (react to both user changes and email-verification reloads)
        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) {
                        flowOf(CloudUiState.Success(emptyList()))
                    } else {
                        repository.observeAllUsersAdmin(user.uid)
                            .map<List<CloudUserProfile>, CloudUiState<List<CloudUserProfile>>> { CloudUiState.Success(it) }
                            .catch { emit(CloudUiState.Error(it.message ?: "Admin access denied")) }
                    }
                }.collectLatest { _adminUsersState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) {
                        flowOf(CloudUiState.Success(emptyList()))
                    } else {
                        repository.observeAllEventsAdmin(user.uid)
                            .map<List<LiveEvent>, CloudUiState<List<LiveEvent>>> { CloudUiState.Success(it) }
                            .catch { emit(CloudUiState.Error(it.message ?: "Admin access denied")) }
                    }
                }.collectLatest { _adminEventsState.value = it }
        }

        // Public Mail & Support Reports listeners
        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else repository.observePublicMail(user.uid).catch { emit(emptyList()) }
            }.collectLatest { _publicMailState.value = it }
        }

        viewModelScope.launch {
            _currentUser.flatMapLatest { user ->
                if (user == null) flowOf(emptyList())
                else repository.observeMySupportReports(user.uid).catch { emit(emptyList()) }
            }.collectLatest { _mySupportReportsState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) flowOf(emptyList())
                    else repository.observeGiftCodesAdmin(user.uid).catch { emit(emptyList()) }
                }.collectLatest { _giftCodesAdminState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) flowOf(emptyList())
                    else repository.observeAllSupportReportsAdmin(user.uid).catch { emit(emptyList()) }
                }.collectLatest { _adminSupportReportsState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) flowOf(emptyList())
                    else repository.observeAdminAuditLogs(user.uid).catch { emit(emptyList()) }
                }.collectLatest { _adminAuditLogsState.value = it }
        }

        viewModelScope.launch {
            combine(_currentUser, _authRefreshTick) { user, _ -> user }
                .flatMapLatest { user ->
                    if (user == null || !AuthHelper.isDeveloperUser(user)) flowOf(emptyList())
                    else repository.observeLevelBatches(user.uid).catch { emit(emptyList()) }
                }.collectLatest { _levelBatchesState.value = it }
        }

        // Debounced local profile -> cloud push whenever local state changes meaningfully
        viewModelScope.launch {
            _profile.collectLatest { prof ->
                val scopeUid = activeProfileUid
                prefs.saveProfileForAccount(scopeUid, prof)
                val user = _currentUser.value ?: return@collectLatest
                if (user.uid != scopeUid) return@collectLatest
                if (!hasCompletedInitialSync) return@collectLatest
                if (_accountStatus.value == AccountStatus.SUSPENDED) return@collectLatest
                val sig = profileSyncSignature(prof)
                if (sig == lastPushedSignature || sig == lastCloudSignature()) return@collectLatest

                pushDebounceJob?.cancel()
                pushDebounceJob = viewModelScope.launch {
                    delay(350L)
                    lastPushedSignature = sig
                    runCatching {
                        repository.syncProfileToCloud(
                            profile = prof,
                            fallbackDisplayName = user.displayName ?: "Royal Hero",
                            clanId = activeCloudClanId,
                            clanName = activeCloudClanName
                        )
                    }
                }
            }
        }
    }

    private var lastCloudSyncSig = ""

    private fun lastCloudSignature(): String = lastCloudSyncSig

    private fun resetCloudSyncState() {
        hasCompletedInitialSync = false
        lastCloudStamp = ""
        lastCloudSyncSig = ""
        lastPushedSignature = ""
        activeCloudClanId = null
        activeCloudClanName = null
        _accountStatus.value = AccountStatus.ACTIVE
        _activeBanUntilMs.value = 0L
        _activeBanReason.value = ""
        _remoteConfig.value = GameConfig.DEFAULT
        _cloudEvents.value = emptyList()
        _publicMailState.value = emptyList()
        _mySupportReportsState.value = emptyList()
        _selectedFriendChatId.value = null
        _selectedClanId.value = null
        _showDevConsoleDialog.value = false
        _transactionsState.value = emptyList()
        _cardTradesState.value = emptyList()
        _friendChallengesState.value = emptyList()
        _activeChallenge.value = null
        _clanMembersMap.value = emptyMap()
        _searchedPlayerResult.value = null
        _searchedPlayerNotFound.value = false
        _adminAuditLogsState.value = emptyList()
        _levelBatchesState.value = emptyList()
        _lastPackOpenResult.value = null
        _securityReportState.value = null
    }

    fun isAccountBannedNow(nowMs: Long = System.currentTimeMillis()): Boolean =
        (_accountStatus.value == AccountStatus.SUSPENDED) ||
            (_activeBanUntilMs.value > nowMs) ||
            (_profile.value.bannedUntilEpochMs > nowMs)

    private fun normalizeLoadedProfile(prof: PlayerProfile, scopeUid: String?): PlayerProfile {
        val normalizedAvatar = AvatarCatalog.normalizeAvatarId(prof.equippedAvatarId)
        val unlockedAv = AvatarCatalog.computeUnlockedAvatars(prof)
        val safeCode = if (isSevenDigitNumericCode(prof.playerCode)) prof.playerCode else generateDeterministicPlayerCode(scopeUid)
        val safeRa = prof.effectiveRa
        return prof.copy(
            playerCode = safeCode,
            legacyPlayerCode = prof.legacyPlayerCode.ifBlank {
                if (!isSevenDigitNumericCode(prof.playerCode) && prof.playerCode.isNotBlank()) prof.playerCode else ""
            },
            coins = safeRa,
            raBalance = safeRa,
            economySchemaVersion = max(2, prof.economySchemaVersion),
            equippedAvatarId = if (normalizedAvatar in unlockedAv) normalizedAvatar else "avatar_prince",
            unlockedAvatars = unlockedAv
        )
    }

    private fun switchActiveProfileScope(newUid: String?) {
        if (activeProfileUid == newUid) {
            if (newUid == null) {
                resetCloudSyncState()
            }
            return
        }
        pushDebounceJob?.cancel()
        prefs.saveProfileForAccount(activeProfileUid, _profile.value)
        resetCloudSyncState()
        activeProfileUid = newUid
        activeScopeHadLocalSave = prefs.hasSavedProfileForAccount(newUid)
        _profile.value = normalizeLoadedProfile(prefs.loadProfileForAccount(newUid), newUid)
    }

    private fun handleCloudProfileSnapshot(user: FirebaseUser, cloud: CloudUserProfile?) {
        if (user.uid != activeProfileUid) return
        if (cloud == null) {
            if (!hasCompletedInitialSync) {
                hasCompletedInitialSync = true
                val cleanAccountProfile = _profile.value
                val localSig = profileSyncSignature(cleanAccountProfile)
                lastPushedSignature = localSig
                viewModelScope.launch {
                    val displayName = cleanAccountProfile.displayName.ifBlank { user.displayName ?: "Royal Hero" }
                    runCatching { repository.functionsClient.bootstrapPlayerProfile(displayName) }
                    runCatching {
                        repository.syncProfileToCloud(
                            profile = cleanAccountProfile,
                            fallbackDisplayName = displayName
                        )
                    }
                }
            }
            return
        }

        if (cloud.economySchemaVersion < 2 || !isSevenDigitNumericCode(cloud.playerCode)) {
            viewModelScope.launch {
                val displayName = cloud.displayName.ifBlank { _profile.value.displayName.ifBlank { user.displayName ?: "Royal Hero" } }
                runCatching { repository.functionsClient.bootstrapPlayerProfile(displayName) }
            }
        }

        _accountStatus.value = AccountStatus.safeParse(cloud.accountStatus)
        _activeBanUntilMs.value = cloud.bannedUntilEpochMs
        _activeBanReason.value = cloud.banReason
        if (!cloud.clanId.isNullOrBlank()) activeCloudClanId = cloud.clanId
        if (!cloud.clanName.isNullOrBlank()) activeCloudClanName = cloud.clanName

        val cloudSig = cloudSyncSignature(cloud)
        val cloudStamp = "$cloudSig|${cloud.accountStatus}|${cloud.bannedUntilEpochMs}|${cloud.banReason}|${cloud.updatedAtMs}"
        if (cloudStamp == lastCloudStamp) return
        lastCloudStamp = cloudStamp
        lastCloudSyncSig = cloudSig

        if (!hasCompletedInitialSync) {
            hasCompletedInitialSync = true
            val baseLocal = if (activeScopeHadLocalSave) _profile.value else PlayerProfile(coins = 0, raBalance = 0, powerUps = emptyMap())
            val merged = mergeLocalAndCloudProfiles(
                local = baseLocal,
                cloud = cloud,
                // حساب سحابي له تقدّم فعلي = مرجع نهائي (لا يُرفع بحفظ محلي معدَّل). الدمج بالأعلى
                // يبقى فقط لربط حفظ ضيف محلي بحساب جديد فارغ.
                forceRemoteEconomy = !activeScopeHadLocalSave || cloud.totalLevelsWon > 0 ||
                    cloud.highestUnlockedLevel > 1 || cloud.raBalance > 0 || cloud.xp > 0
            )
            _profile.value = merged
            activeScopeHadLocalSave = true
            val mergedSig = profileSyncSignature(merged)
            lastPushedSignature = mergedSig
            if (mergedSig != cloudSig && _accountStatus.value != AccountStatus.SUSPENDED) {
                viewModelScope.launch {
                    runCatching {
                        repository.syncProfileToCloud(
                            profile = merged,
                            fallbackDisplayName = user.displayName ?: "Royal Hero",
                            clanId = activeCloudClanId,
                            clanName = activeCloudClanName
                        )
                    }
                }
            }
        } else {
            // Admin edits/gifts and server-authoritative RPC updates apply immediately
            val updated = mergeLocalAndCloudProfiles(_profile.value, cloud, forceRemoteEconomy = true)
            _profile.value = updated
            lastPushedSignature = profileSyncSignature(updated)
        }
    }

    private fun mergeLocalAndCloudProfiles(
        local: PlayerProfile,
        cloud: CloudUserProfile,
        forceRemoteEconomy: Boolean
    ): PlayerProfile {
        val mergedStars = local.levelStars.toMutableMap()
        cloud.levelStars.forEach { (k, v) ->
            val lv = k.toIntOrNull() ?: return@forEach
            mergedStars[lv] = max(mergedStars[lv] ?: 0, v.coerceIn(0, 3))
        }

        val mergedScores = local.levelBestScores.toMutableMap()
        cloud.levelBestScores.forEach { (k, v) ->
            val lv = k.toIntOrNull() ?: return@forEach
            mergedScores[lv] = max(mergedScores[lv] ?: 0, v.coerceAtLeast(0))
        }

        val mergedRelics = local.relicLevels.toMutableMap()
        cloud.relicLevels.forEach { (k, v) ->
            mergedRelics[k] = max(mergedRelics[k] ?: 0, v.coerceIn(1, 3))
        }
        if (forceRemoteEconomy) {
            mergedRelics.clear()
            cloud.relicLevels.forEach { (k, v) -> mergedRelics[k] = v.coerceIn(1, 3) }
        }

        val mergedPowerUps = PowerUpType.ALL.associateWith { pu ->
            val localVal = local.powerUps[pu] ?: 0
            val cloudVal = cloud.powerUps[pu.name] ?: 0
            if (forceRemoteEconomy) cloudVal.coerceAtLeast(0) else max(localVal, cloudVal)
        }

        val mergedNightmares = (local.clearedNightmares + cloud.clearedNightmares.mapNotNull { NightmareScenario.safeParse(it) })
            .distinct()
        val mergedFrameShards = (AvatarFrameId.ALL.map { it.name } + local.frameShards.keys + cloud.frameShards.keys)
            .distinct()
            .associateWith { k -> if (forceRemoteEconomy) (cloud.frameShards[k] ?: 0) else max(local.frameShards[k] ?: 0, cloud.frameShards[k] ?: 0) }
            .filterValues { it > 0 }

        val mergedAlbumCards = (local.albumCardCounts.keys + cloud.albumCardCounts.keys)
            .distinct()
            .associateWith { cardId ->
                val l = local.albumCardCounts[cardId] ?: 0
                val c = cloud.albumCardCounts[cardId] ?: 0
                if (forceRemoteEconomy) c.coerceAtLeast(0) else max(l, c)
            }
            .filterValues { it > 0 }

        val mergedRa = if (forceRemoteEconomy) cloud.raBalance.coerceAtLeast(0) else max(local.effectiveRa, cloud.raBalance)
        val mergedCode = when {
            isSevenDigitNumericCode(cloud.playerCode) -> cloud.playerCode
            isSevenDigitNumericCode(local.playerCode) -> local.playerCode
            else -> generateDeterministicPlayerCode(cloud.userId)
        }

        val draft = local.copy(
            highestUnlockedLevel = if (forceRemoteEconomy) {
                max(1, cloud.highestUnlockedLevel)
            } else {
                max(local.highestUnlockedLevel, cloud.highestUnlockedLevel)
            },
            levelStars = mergedStars,
            levelBestScores = mergedScores,
            skippedLevels = (local.skippedLevels + cloud.skippedLevels).distinct().sorted(),
            clearedNightmares = mergedNightmares,
            coins = mergedRa,
            raBalance = mergedRa,
            rsBalance = if (forceRemoteEconomy) cloud.rsBalance.coerceAtLeast(0) else max(local.rsBalance, cloud.rsBalance),
            economySchemaVersion = max(2, cloud.economySchemaVersion),
            legacyCoinsMigrated = max(local.legacyCoinsMigrated, cloud.legacyCoinsMigrated),
            legacyPlayerCode = cloud.legacyPlayerCode.ifBlank { local.legacyPlayerCode },
            relicShards = if (forceRemoteEconomy) cloud.relicShards.coerceAtLeast(0) else max(local.relicShards, cloud.relicShards),
            passXp = if (forceRemoteEconomy) cloud.passXp else max(local.passXp, cloud.passXp),
            passPremiumOwned = if (forceRemoteEconomy) cloud.passPremiumOwned else (local.passPremiumOwned || cloud.passPremiumOwned),
            passClaimedFreeTiers = if (forceRemoteEconomy) cloud.passClaimedFreeTiers.distinct().sorted() else (local.passClaimedFreeTiers + cloud.passClaimedFreeTiers).distinct().sorted(),
            passClaimedPremiumTiers = if (forceRemoteEconomy) cloud.passClaimedPremiumTiers.distinct().sorted() else (local.passClaimedPremiumTiers + cloud.passClaimedPremiumTiers).distinct().sorted(),
            albumCardCounts = mergedAlbumCards,
            albumClaimedSetIds = if (forceRemoteEconomy) cloud.albumClaimedSetIds.distinct() else (local.albumClaimedSetIds + cloud.albumClaimedSetIds).distinct(),
            albumGrandRewardClaimed = if (forceRemoteEconomy) cloud.albumGrandRewardClaimed else (local.albumGrandRewardClaimed || cloud.albumGrandRewardClaimed),
            dailyTradesCount = if (forceRemoteEconomy) cloud.dailyTradesCount else max(local.dailyTradesCount, cloud.dailyTradesCount),
            dailyTradesEpochDay = max(local.dailyTradesEpochDay, cloud.dailyTradesEpochDay),
            powerUps = mergedPowerUps,
            dailyStreakDay = max(local.dailyStreakDay, cloud.dailyStreakDay).coerceIn(1, 7),
            lastDailyClaimEpochDay = max(local.lastDailyClaimEpochDay, cloud.lastDailyClaimEpochDay),
            totalPiecesMatched = max(local.totalPiecesMatched, cloud.totalPiecesMatched),
            totalSpecialsForged = max(local.totalSpecialsForged, cloud.totalSpecialsForged),
            totalObstaclesBroken = max(local.totalObstaclesBroken, cloud.totalObstaclesBroken),
            totalLevelsWon = max(local.totalLevelsWon, cloud.totalLevelsWon),
            claimedQuestIds = if (forceRemoteEconomy) cloud.claimedQuestIds.distinct() else (local.claimedQuestIds + cloud.claimedQuestIds).distinct(),
            claimedAchievementIds = if (forceRemoteEconomy) cloud.claimedAchievementIds.distinct() else (local.claimedAchievementIds + cloud.claimedAchievementIds).distinct(),
            relicLevels = mergedRelics,
            equippedRelicIds = cloud.equippedRelicIds.ifEmpty { local.equippedRelicIds }.take(2),
            displayName = cloud.displayName.ifBlank { local.displayName },
            equippedAvatarId = AvatarCatalog.normalizeAvatarId(cloud.equippedAvatarId.ifBlank { local.equippedAvatarId }),
            claimedEventIds = if (forceRemoteEconomy) cloud.claimedEventIds.distinct() else (local.claimedEventIds + cloud.claimedEventIds).distinct(),
            claimedMilestoneLevels = if (forceRemoteEconomy) cloud.claimedMilestoneLevels.distinct().sorted() else (local.claimedMilestoneLevels + cloud.claimedMilestoneLevels).distinct().sorted(),
            xp = if (forceRemoteEconomy) cloud.xp else max(local.xp, cloud.xp),
            equippedFrameId = cloud.equippedFrameId?.takeIf { it.isNotBlank() } ?: local.equippedFrameId,
            unlockedFrames = if (forceRemoteEconomy) cloud.unlockedFrames.distinct() else (local.unlockedFrames + cloud.unlockedFrames).distinct(),
            frameShards = mergedFrameShards,
            claimedFrameRewardIds = if (forceRemoteEconomy) cloud.claimedFrameRewardIds.distinct() else (local.claimedFrameRewardIds + cloud.claimedFrameRewardIds).distinct(),
            profilePublicVisible = cloud.publicVisible,
            blockedUids = (local.blockedUids + cloud.blockedUids).distinct(),
            playerCode = mergedCode,
            nameLocked = if (forceRemoteEconomy) cloud.nameLocked else (local.nameLocked || cloud.nameLocked),
            nameChangeCards = if (forceRemoteEconomy) cloud.nameChangeCards.coerceAtLeast(0) else max(local.nameChangeCards, cloud.nameChangeCards),
            readPublicMailIds = (local.readPublicMailIds + cloud.readPublicMailIds).distinct(),
            claimedPublicMailIds = (local.claimedPublicMailIds + cloud.claimedPublicMailIds).distinct(),
            redeemedGiftCodes = if (forceRemoteEconomy) cloud.redeemedGiftCodes.distinct() else (local.redeemedGiftCodes + cloud.redeemedGiftCodes).distinct(),
            bannedUntilEpochMs = cloud.bannedUntilEpochMs,
            banReason = cloud.banReason
        )
        return draft.copy(unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(draft))
    }

    private fun profileSyncSignature(p: PlayerProfile): String {
        val pu = PowerUpType.ALL.joinToString(",") { "${it.name}:${p.powerUps[it] ?: 0}" }
        val stars = p.levelStars.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val scores = p.levelBestScores.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val relics = p.relicLevels.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val shards = p.frameShards.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val album = p.albumCardCounts.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        return listOf(
            p.playerCode, p.nameLocked, p.nameChangeCards,
            p.displayName, p.equippedAvatarId, p.equippedFrameId.orEmpty(),
            AvatarFrameCatalog.computeXpProgress(p).totalXp,
            p.profilePublicVisible, p.highestUnlockedLevel, p.effectiveRa, p.rsBalance, p.relicShards,
            p.passXp, p.passPremiumOwned, p.passClaimedFreeTiers.sorted().joinToString(","),
            p.passClaimedPremiumTiers.sorted().joinToString(","), album,
            p.albumClaimedSetIds.sorted().joinToString(","), p.albumGrandRewardClaimed,
            p.totalStars, p.bestTotalScore, p.clearedNightmares.size,
            p.totalPiecesMatched, p.totalSpecialsForged, p.totalObstaclesBroken, p.totalLevelsWon,
            p.dailyStreakDay, p.lastDailyClaimEpochDay,
            pu, stars, scores, relics, shards,
            p.equippedRelicIds.joinToString(","),
            p.unlockedFrames.sorted().joinToString(","),
            p.claimedFrameRewardIds.sorted().joinToString(","),
            p.blockedUids.sorted().joinToString(","),
            p.readPublicMailIds.sorted().joinToString(","),
            p.claimedPublicMailIds.sorted().joinToString(","),
            p.redeemedGiftCodes.sorted().joinToString(","),
            p.claimedQuestIds.sorted().joinToString(","),
            p.claimedAchievementIds.sorted().joinToString(","),
            p.claimedEventIds.sorted().joinToString(","),
            p.claimedMilestoneLevels.sorted().joinToString(","),
            p.skippedLevels.sorted().joinToString(",")
        ).joinToString("|")
    }

    private fun cloudSyncSignature(c: CloudUserProfile): String {
        val pu = PowerUpType.ALL.joinToString(",") { "${it.name}:${c.powerUps[it.name] ?: 0}" }
        val stars = c.levelStars.entries.sortedBy { it.key.toIntOrNull() ?: 0 }.joinToString(",") { "${it.key}:${it.value}" }
        val scores = c.levelBestScores.entries.sortedBy { it.key.toIntOrNull() ?: 0 }.joinToString(",") { "${it.key}:${it.value}" }
        val relics = c.relicLevels.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val shards = c.frameShards.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        val album = c.albumCardCounts.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        return listOf(
            c.playerCode, c.nameLocked, c.nameChangeCards,
            c.displayName, c.equippedAvatarId, c.equippedFrameId.orEmpty(),
            c.xp, c.publicVisible, c.highestUnlockedLevel, c.raBalance, c.rsBalance, c.relicShards,
            c.passXp, c.passPremiumOwned, c.passClaimedFreeTiers.sorted().joinToString(","),
            c.passClaimedPremiumTiers.sorted().joinToString(","), album,
            c.albumClaimedSetIds.sorted().joinToString(","), c.albumGrandRewardClaimed,
            c.totalStars, c.bestScore, c.clearedNightmares.size,
            c.totalPiecesMatched, c.totalSpecialsForged, c.totalObstaclesBroken, c.totalLevelsWon,
            c.dailyStreakDay, c.lastDailyClaimEpochDay,
            pu, stars, scores, relics, shards,
            c.equippedRelicIds.joinToString(","),
            c.unlockedFrames.sorted().joinToString(","),
            c.claimedFrameRewardIds.sorted().joinToString(","),
            c.blockedUids.sorted().joinToString(","),
            c.readPublicMailIds.sorted().joinToString(","),
            c.claimedPublicMailIds.sorted().joinToString(","),
            c.redeemedGiftCodes.sorted().joinToString(","),
            c.claimedQuestIds.sorted().joinToString(","),
            c.claimedAchievementIds.sorted().joinToString(","),
            c.claimedEventIds.sorted().joinToString(","),
            c.claimedMilestoneLevels.sorted().joinToString(","),
            c.skippedLevels.sorted().joinToString(",")
        ).joinToString("|")
    }

    // --- App Lifecycle ---

    fun onAppPause() {
        soundEngine.onAppPause()
    }

    fun onAppResume() {
        soundEngine.onAppResume()
        val user = _currentUser.value
        if (user != null && AuthHelper.isDeveloperEmail(user) && !user.isEmailVerified) {
            refreshUserVerification(silent = true)
        }
    }

    override fun onCleared() {
        super.onCleared()
        boardOperationJob?.cancel()
        hintJob?.cancel()
        nightmareJob?.cancel()
        bannerClearJob?.cancel()
        pushDebounceJob?.cancel()
        soundEngine.release()
    }

    // --- Sound Helpers ---

    fun playUiClick() {
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        haptics.trigger(HapticKind.TAP)
    }

    // --- OTA Sync ---

    private fun applyOtaPayload(
        payload: RemoteLiveContentPayload,
        source: OtaSourceLabel,
        markAsSynced: Boolean,
        byteCount: Long = 0L
    ) {
        _otaPayload.value = payload
        LevelCatalog.setDynamicOtaOverlay(payload.levels, payload.chapters, payload.editableLevels)
        MetaCatalog.setDynamicMilestoneOverlay(payload.milestoneRewards)

        val currentVer = BuildConfig.VERSION_NAME
        val hasUpdate = payload.appUpdate?.let { au ->
            compareSemver(au.latestVersion, currentVer) > 0
        } == true

        _otaState.update { prev ->
            prev.copy(
                phase = if (markAsSynced) OtaSyncPhase.SYNCED else OtaSyncPhase.IDLE,
                revision = payload.contentRevision,
                lastSyncedAtMs = if (markAsSynced) System.currentTimeMillis() else prev.lastSyncedAtMs,
                sourceLabel = source,
                errorMessage = null,
                appUpdate = payload.appUpdate,
                hasNewerAppVersion = hasUpdate,
                remoteLevelsCount = payload.levels.size + payload.editableLevels.size,
                remoteEventsCount = payload.events.count { it.activeFlag },
                lastDownloadBytes = if (byteCount > 0L) byteCount else prev.lastDownloadBytes
            )
        }
    }

    fun syncOtaNow(overrideUrl: String? = null, isAuto: Boolean = false) {
        val targetUrl = overrideUrl?.trim()?.takeIf { it.isNotBlank() } ?: _otaState.value.feedUrl
        viewModelScope.launch {
            _otaState.update { it.copy(phase = OtaSyncPhase.SYNCING, feedUrl = targetUrl, errorMessage = null) }
            try {
                val baseline = _otaPayload.value ?: prefs.loadCachedOtaPayload() ?: otaService.loadBundledPayload()
                val eTag = if (isAuto) prefs.loadOtaEtag() else null
                when (val check = otaService.checkRemoteFeedForUpdate(targetUrl, baseline, eTag)) {
                    is OtaCheckResult.UpToDate -> {
                        check.eTag?.let { prefs.saveOtaEtag(it) }
                        _otaState.update {
                            it.copy(
                                phase = OtaSyncPhase.SYNCED,
                                lastSyncedAtMs = System.currentTimeMillis(),
                                sourceLabel = OtaSourceLabel.GITHUB,
                                pendingUpdate = null,
                                errorMessage = null
                            )
                        }
                        if (!isAuto) {
                            setOnlineBanner(strings.value.otaUpToDateNote)
                        }
                    }
                    is OtaCheckResult.UpdateAvailable -> {
                        val pending = check.pending
                        val shouldPrompt = !isAuto ||
                            pending.diff.newRevision != prefs.loadDismissedOtaRevision() ||
                            pending.incomingPayload.appUpdate?.forceUpdate == true

                        _otaState.update {
                            it.copy(
                                phase = OtaSyncPhase.SYNCED,
                                lastSyncedAtMs = System.currentTimeMillis(),
                                sourceLabel = pending.source,
                                pendingUpdate = pending,
                                errorMessage = null
                            )
                        }
                        if (shouldPrompt) {
                            _showInGameUpdateDialog.value = true
                            soundEngine.playSfx(SoundEffect.PANEL_OPEN)
                        }
                    }
                }
            } catch (e: Exception) {
                val cached = prefs.loadCachedOtaPayload()
                if (cached != null && _otaPayload.value == null) {
                    applyOtaPayload(cached, OtaSourceLabel.CACHE, markAsSynced = false)
                }
                _otaState.update {
                    it.copy(
                        phase = OtaSyncPhase.OFFLINE,
                        errorMessage = e.message ?: "Offline"
                    )
                }
            }
        }
    }

    fun openPendingUpdateDialog() {
        if (_otaState.value.pendingUpdate != null) {
            soundEngine.playSfx(SoundEffect.PANEL_OPEN)
            _showInGameUpdateDialog.value = true
        }
    }

    fun dismissInGameUpdateDialog() {
        val pendingRev = _otaState.value.pendingUpdate?.diff?.newRevision
        if (pendingRev != null && _otaState.value.pendingUpdate?.incomingPayload?.appUpdate?.forceUpdate != true) {
            prefs.saveDismissedOtaRevision(pendingRev)
        }
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showInGameUpdateDialog.value = false
    }

    fun applyPendingOtaUpdate() {
        val pending = _otaState.value.pendingUpdate ?: return
        _otaState.update { it.copy(isApplyingUpdate = true) }
        val merged = pending.mergedPayload
        applyOtaPayload(merged, pending.source, markAsSynced = true, byteCount = pending.diff.payloadBytes)
        prefs.saveCachedOtaPayload(merged)
        prefs.saveLastSeenOtaRevision(merged.contentRevision)
        pending.eTag?.let { prefs.saveOtaEtag(it) }
        _otaState.update { it.copy(pendingUpdate = null, isApplyingUpdate = false) }
        _showInGameUpdateDialog.value = false
        soundEngine.playSfx(SoundEffect.VICTORY)
        haptics.trigger(HapticKind.VICTORY)
        setOnlineBanner(
            strings.value.inGameUpdateSuccessBanner(
                merged.contentRevision,
                pending.diff.totalLevelChanges,
                pending.diff.totalEventChanges
            )
        )
    }

    fun setAndSyncOtaFeedUrl(url: String) {
        val saved = prefs.saveOtaFeedUrl(url)
        prefs.saveOtaEtag(null)
        _otaState.update { it.copy(feedUrl = saved) }
        syncOtaNow(overrideUrl = saved, isAuto = false)
    }

    fun exportOtaJsonString(payload: RemoteLiveContentPayload): String =
        prefs.json.encodeToString(payload)

    fun exportMergedOtaJsonString(): String {
        val base = _otaPayload.value ?: otaService.loadBundledPayload() ?: RemoteLiveContentPayload()
        return prefs.json.encodeToString(base)
    }

    fun getAiUpdatePromptTemplate(): String {
        val nextRev = (_otaPayload.value?.contentRevision ?: 1) + 1
        return GithubOtaService.buildAiUpdatePromptTemplate(_settings.value.language, nextRev)
    }

    fun stageInternalUpdateFile(inputStream: InputStream, fileName: String, sizeBytes: Long?) {
        val cleanName = fileName.trim().ifBlank { "update.json" }
        val maxJsonBytes = 5L * 1024L * 1024L
        if (sizeBytes != null && sizeBytes > 10L * 1024L * 1024L) {
            val isAr = _settings.value.language == GameLanguage.AR
            _internalUpdateMessage.value = if (isAr) "حجم ملف التحديث يتجاوز 10 ميجابايت." else "Update file exceeds 10 MB limit."
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }

        val rawBytes = runCatching { inputStream.readBytes() }.getOrElse { err ->
            _internalUpdateMessage.value = err.message ?: "Read error"
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }

        val looksLikeZip = cleanName.endsWith(".zip", ignoreCase = true) ||
            (rawBytes.size >= 2 && rawBytes[0] == 0x50.toByte() && rawBytes[1] == 0x4B.toByte())

        if (looksLikeZip) {
            _stagedInternalUpdate.value = null
            stageZipPack(rawBytes.inputStream(), rawBytes.size.toLong())
            _internalUpdateMessage.value = _packImportMessage.value
            return
        }

        if (rawBytes.size > maxJsonBytes) {
            val isAr = _settings.value.language == GameLanguage.AR
            _internalUpdateMessage.value = if (isAr) "حجم ملف JSON يتجاوز الحد الآمن (5 ميجابايت)." else "JSON update file exceeds 5 MB limit."
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }

        val rawText = rawBytes.toString(Charsets.UTF_8)
        when (val parsed = otaService.parseInternalUpdateFile(rawText, _otaPayload.value, cleanName, rawBytes.size.toLong())) {
            is InternalUpdateParseResult.Success -> {
                _stagedInternalUpdate.value = parsed.staged
                _internalUpdateMessage.value = strings.value.internalUpdateStagedSuccess(
                    parsed.staged.fileName,
                    parsed.staged.diff.totalChangedItems
                )
                recordAudit("LOCAL", "STAGE_INTERNAL_UPDATE", "$cleanName (${parsed.staged.diff.totalChangedItems} changes)")
                soundEngine.playSfx(SoundEffect.REWARD)
            }
            is InternalUpdateParseResult.Failure -> {
                _stagedInternalUpdate.value = null
                val isAr = _settings.value.language == GameLanguage.AR
                _internalUpdateMessage.value = if (isAr) parsed.reasonAr else parsed.reasonEn
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
            }
        }
    }

    fun applyStagedInternalUpdate(mergeIncremental: Boolean = true) {
        val staged = _stagedInternalUpdate.value ?: return
        val base = _otaPayload.value ?: prefs.loadCachedOtaPayload() ?: otaService.loadBundledPayload()
        val merged = otaService.mergePayloads(base, staged.incomingPayload, forceIncrementalMerge = mergeIncremental)
            .let { result ->
                val curRev = base?.contentRevision ?: 0
                if (result.contentRevision <= curRev) result.copy(contentRevision = curRev + 1) else result
            }
        applyOtaPayload(merged, OtaSourceLabel.LOCAL_FILE, markAsSynced = true, byteCount = staged.fileSizeBytes)
        prefs.saveCachedOtaPayload(merged)
        prefs.saveLastSeenOtaRevision(merged.contentRevision)
        _stagedInternalUpdate.value = null
        val msg = strings.value.internalUpdateAppliedNotice(merged.contentRevision, staged.diff.totalChangedItems)
        _internalUpdateMessage.value = msg
        setOnlineBanner(msg)
        recordAudit("LOCAL", "APPLY_INTERNAL_UPDATE", "${staged.fileName} -> Rev #${merged.contentRevision}")
        soundEngine.playSfx(SoundEffect.VICTORY)
        haptics.trigger(HapticKind.VICTORY)
    }

    fun clearStagedInternalUpdate() {
        _stagedInternalUpdate.value = null
        _internalUpdateMessage.value = null
    }

    // --- Navigation & Dialogs ---

    fun navigateToLevelMap() {
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.LEVEL_MAP
    }

    fun navigateToNightmareHub() {
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.NIGHTMARE_HUB
    }

    fun navigateToFeaturedEvent() {
        openFeaturedCampaign(null)
    }

    fun openFeaturedCampaign(campaignId: String?) {
        val list = featuredCampaigns.value
        if (list.isEmpty()) return
        _selectedFeaturedCampaignId.value = campaignId ?: list.first().id
        _showLiveEventsDialog.value = false
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.FEATURED_EVENT
    }

    fun navigateToOnlineHub() {
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        haptics.trigger(HapticKind.TAP)
        if (_currentUser.value == null) {
            pendingNavigateToOnlineAfterAuth = true
            _authErrorMessage.value = null
            _showAuthPromptDialog.value = true
            soundEngine.playSfx(SoundEffect.PANEL_OPEN)
            return
        }
        _route.value = ScreenRoute.ONLINE_HUB
    }

    fun navigateToPlayerProfile() {
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.PLAYER_PROFILE
    }

    fun navigateToDevConsole() {
        if (!isDeveloper.value) return
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        haptics.trigger(HapticKind.TAP)
        _showSettingsDialog.value = false
        _showDevConsoleDialog.value = false
        _route.value = ScreenRoute.DEV_CONSOLE
    }

    fun navigateToRelicsPass() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.RELICS_PASS
    }

    fun navigateToRelicsAlbum() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.RELICS_ALBUM
        refreshResourceStatus()
    }

    // ---- الموارد السحابية: لا تنزيل تلقائي. التنزيل فقط بزر الإعدادات ----
    private val _resourceBusy = MutableStateFlow(false)
    val resourceBusy: StateFlow<Boolean> = _resourceBusy.asStateFlow()
    private val _resourceFailed = MutableStateFlow(false)
    val resourceFailed: StateFlow<Boolean> = _resourceFailed.asStateFlow()
    private val _backgroundsCached = MutableStateFlow(0)
    val backgroundsCached: StateFlow<Int> = _backgroundsCached.asStateFlow()

    /** يقرأ حالة الموارد من الجهاز فقط، دون أي اتصال بالإنترنت. */
    fun refreshResourceStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            albumAssetLoader.refreshReadyState()
            _backgroundsCached.value = CloudBackgrounds.cachedCount(getApplication())
        }
    }

    /** يُستدعى فقط من زر «تنزيل الموارد» في الإعدادات: صور الألبوم ثم خلفيات المراحل. */
    fun startResourceDownload() {
        if (albumDownloadJob?.isActive == true) return
        albumDownloadJob = viewModelScope.launch {
            _resourceBusy.value = true
            _resourceFailed.value = false
            val albumOk = albumAssetLoader.ensureEventAssetsDownloaded()
            val bgOk = CloudBackgrounds.downloadAll(getApplication()) { _backgroundsCached.value = it }
            _resourceFailed.value = !(albumOk && bgOk)
            _resourceBusy.value = false
        }
    }

    fun clearPackOpenResult() {
        _lastPackOpenResult.value = null
    }

    fun navigateToSecuritySelfTest() {
        if (!BuildConfig.DEBUG || !isDeveloper.value) return
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        haptics.trigger(HapticKind.TAP)
        _route.value = ScreenRoute.SECURITY_SELF_TEST
    }

    fun runSecuritySelfTest() {
        if (!BuildConfig.DEBUG || !isDeveloper.value || _isSecurityTestRunning.value) return
        viewModelScope.launch {
            _isSecurityTestRunning.value = true
            _securityReportState.value = securitySelfTest.runFullSuite()
            _isSecurityTestRunning.value = false
        }
    }

    fun navigateToMainMenuDirect() {
        stopGameplayTimers()
        _activeLevel.value = null
        _activeChallenge.value = null
        _isEditorPlaytest.value = false
        _showPauseDialog.value = false
        _showExitConfirmDialog.value = false
        _showRestartConfirmDialog.value = false
        _route.value = ScreenRoute.MAIN_MENU
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
    }

    fun previewLevel(level: LevelDefinition) {
        if (level.number > _profile.value.highestUnlockedLevel) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        if (_currentUser.value == null && level.number > effectiveConfig.value.guestMaxLevel) {
            _authErrorMessage.value = null
            _showAuthPromptDialog.value = true
            soundEngine.playSfx(SoundEffect.PANEL_OPEN)
            return
        }
        soundEngine.playSfx(SoundEffect.LEVEL_SELECT)
        haptics.trigger(HapticKind.TAP)
        _levelPreviewTarget.value = level
    }

    fun dismissLevelPreview() {
        _levelPreviewTarget.value = null
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
    }

    fun openSettings() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showSettingsDialog.value = true
    }

    fun closeSettings() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showSettingsDialog.value = false
    }

    fun openPause() {
        val state = _activeLevel.value ?: return
        if (state.phase == BoardPhase.VICTORY || state.phase == BoardPhase.DEFEAT) return
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showPauseDialog.value = true
    }

    fun closePause() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showPauseDialog.value = false
    }

    fun requestExitConfirm() {
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        _showExitConfirmDialog.value = true
    }

    fun dismissExitConfirm() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showExitConfirmDialog.value = false
    }

    fun requestRestartConfirm() {
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        _showRestartConfirmDialog.value = true
    }

    fun dismissRestartConfirm() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showRestartConfirmDialog.value = false
    }

    fun confirmRestartLevel() {
        val currentNum = _activeLevel.value?.level?.number ?: return
        _showRestartConfirmDialog.value = false
        _showPauseDialog.value = false
        startLevel(currentNum)
    }

    fun openShop() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showShopDialog.value = true
    }

    fun closeShop() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showShopDialog.value = false
    }

    fun openDaily() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showDailyDialog.value = true
    }

    fun closeDaily() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showDailyDialog.value = false
    }

    fun openQuests() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showQuestsDialog.value = true
    }

    fun closeQuests() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showQuestsDialog.value = false
    }

    fun openRelicHall() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showRelicHallDialog.value = true
    }

    fun closeRelicHall() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showRelicHallDialog.value = false
    }

    fun openMilestoneVault() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showMilestoneVaultDialog.value = true
    }

    fun closeMilestoneVault() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showMilestoneVaultDialog.value = false
    }

    fun openLiveEvents() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showLiveEventsDialog.value = true
    }

    fun closeLiveEvents() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showLiveEventsDialog.value = false
    }

    fun openAuthPrompt() {
        _authErrorMessage.value = null
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showAuthPromptDialog.value = true
    }

    fun dismissAuthPrompt() {
        pendingNavigateToOnlineAfterAuth = false
        _authErrorMessage.value = null
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showAuthPromptDialog.value = false
    }

    fun openAvatarPicker() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showAvatarPickerDialog.value = true
    }

    fun closeAvatarPicker() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showAvatarPickerDialog.value = false
    }

    fun openDevConsole() {
        navigateToDevConsole()
    }

    fun closeDevConsole() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showDevConsoleDialog.value = false
        if (_route.value == ScreenRoute.DEV_CONSOLE) {
            _route.value = ScreenRoute.MAIN_MENU
        }
    }

    fun openMailbox() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showMailboxDialog.value = true
        markAllPublicMailRead()
    }

    fun closeMailbox() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showMailboxDialog.value = false
    }

    fun openRedeemCodeDialog() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showRedeemCodeDialog.value = true
    }

    fun closeRedeemCodeDialog() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showRedeemCodeDialog.value = false
    }

    fun openSupportReportDialog() {
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
        _showSupportReportDialog.value = true
    }

    fun closeSupportReportDialog() {
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        _showSupportReportDialog.value = false
    }

    // --- Settings Actions ---

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.saveSettings(next)
        soundEngine.applySettings(next)
        haptics.enabled = next.vibrationEnabled
    }

    fun toggleReduceMotion() {
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        updateSettings { it.copy(reduceMotion = !it.reduceMotion) }
    }

    fun toggleQuickMute() {
        val cur = _settings.value
        val nextMuted = cur.musicEnabled || cur.sfxEnabled
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        updateSettings { it.copy(musicEnabled = !nextMuted, sfxEnabled = !nextMuted) }
    }

    fun resetSettingsToDefault() {
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        updateSettings { GameSettings(language = it.language) }
    }

    fun toggleLanguage(lang: GameLanguage) {
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        updateSettings { it.copy(language = lang) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        updateSettings { it.copy(graphicsQuality = quality) }
    }

    // --- Auth Actions ---

    private fun authMessage(reason: AuthFailure): String {
        val st = strings.value
        return when (reason) {
            AuthFailure.INVALID_EMAIL -> st.authErrInvalidEmail
            AuthFailure.WEAK_PASSWORD -> st.authErrWeakPassword
            AuthFailure.WRONG_CREDENTIALS -> st.authErrWrongCredentials
            AuthFailure.EMAIL_IN_USE -> st.authErrEmailInUse
            AuthFailure.OPERATION_NOT_ALLOWED -> st.authErrOperationNotAllowed
            AuthFailure.TOO_MANY_REQUESTS -> st.authErrTooManyRequests
            AuthFailure.NETWORK -> st.authErrNetwork
            AuthFailure.NOT_CONFIGURED -> st.authErrNotConfigured
            AuthFailure.GENERIC -> st.authErrGeneric
        }
    }

    fun clearAuthFeedback() {
        _authErrorMessage.value = null
        _authInfoMessage.value = null
    }

    fun signInWithEmail(
        email: String,
        password: String,
        createAccount: Boolean,
        initialDisplayName: String = ""
    ) {
        if (_isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            val cleanInitialName = initialDisplayName.trim().take(40)
            if (createAccount && cleanInitialName.length < 2) {
                _authErrorMessage.value = if (_settings.value.language == GameLanguage.AR) {
                    "يرجى إدخال اسم اللاعب في المملكة (حرفان على الأقل) قبل إنشاء الحساب."
                } else {
                    "Please enter an in-game player name (at least 2 characters)."
                }
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                _isSigningIn.value = false
                return@launch
            }
            when (val res = AuthHelper.signInWithEmail(email, password, createAccount, getApplication())) {
                is AuthHelper.SignInResult.Success -> {
                    switchActiveProfileScope(res.user.uid)
                    if (createAccount && cleanInitialName.isNotEmpty()) {
                        _profile.update { p ->
                            p.copy(
                                playerCode = p.playerCode.ifBlank { generateDeterministicPlayerCode(res.user.uid) },
                                displayName = cleanInitialName,
                                nameLocked = true
                            )
                        }
                    } else if (cleanInitialName.isNotEmpty() && !_profile.value.nameLocked) {
                        _profile.update { p ->
                            p.copy(
                                playerCode = p.playerCode.ifBlank { generateDeterministicPlayerCode(res.user.uid) },
                                displayName = cleanInitialName,
                                nameLocked = true
                            )
                        }
                    }
                    _currentUser.value = res.user
                    _authRefreshTick.update { it + 1 }
                    _showAuthPromptDialog.value = false
                    soundEngine.playSfx(SoundEffect.REWARD)
                    if (AuthHelper.isDeveloperEmail(res.user) && !res.user.isEmailVerified) {
                        _onlineStatusBanner.value = strings.value.verificationSentNotice
                    }
                    if (pendingNavigateToOnlineAfterAuth) {
                        pendingNavigateToOnlineAfterAuth = false
                        _route.value = ScreenRoute.ONLINE_HUB
                    }
                }
                is AuthHelper.SignInResult.Failure -> {
                    _authErrorMessage.value = authMessage(res.reason)
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                }
            }
            _isSigningIn.value = false
        }
    }

    fun sendPasswordReset(email: String) {
        if (_isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            val failure = AuthHelper.sendPasswordReset(email, getApplication())
            if (failure != null) {
                _authErrorMessage.value = authMessage(failure)
            } else {
                _authInfoMessage.value = strings.value.passwordResetSent
            }
            _isSigningIn.value = false
        }
    }

    fun resendEmailVerification() {
        if (_isSigningIn.value) return
        viewModelScope.launch {
            _isSigningIn.value = true
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            val failure = AuthHelper.resendEmailVerification(getApplication())
            if (failure != null) {
                val msg = authMessage(failure)
                _authErrorMessage.value = msg
                _onlineStatusBanner.value = msg
            } else {
                val msg = strings.value.verificationSentNotice
                _authInfoMessage.value = msg
                _onlineStatusBanner.value = msg
                soundEngine.playSfx(SoundEffect.REWARD)
            }
            _isSigningIn.value = false
        }
    }

    fun refreshUserVerification(silent: Boolean = false) {
        viewModelScope.launch {
            val reloaded = AuthHelper.reloadCurrentUser(getApplication())
            _currentUser.value = reloaded
            _authRefreshTick.update { it + 1 }
            if (reloaded != null && reloaded.isEmailVerified) {
                val msg = strings.value.verificationSuccessNotice
                _authInfoMessage.value = msg
                _authErrorMessage.value = null
                _onlineStatusBanner.value = msg
                soundEngine.playSfx(SoundEffect.REWARD)
            } else if (!silent) {
                val msg = strings.value.verificationStillPendingNotice
                _authErrorMessage.value = msg
                _onlineStatusBanner.value = msg
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            pushDebounceJob?.cancel()
            prefs.saveProfileForAccount(activeProfileUid, _profile.value)
            AuthHelper.signOut(context)
            switchActiveProfileScope(null)
            _currentUser.value = null
            _authRefreshTick.update { it + 1 }
            _authErrorMessage.value = null
            _authInfoMessage.value = null
            if (_route.value == ScreenRoute.ONLINE_HUB ||
                _route.value == ScreenRoute.DEV_CONSOLE ||
                _route.value == ScreenRoute.SECURITY_SELF_TEST
            ) {
                _route.value = ScreenRoute.MAIN_MENU
            }
            _showDevConsoleDialog.value = false
            soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
        }
    }

    fun updatePlayerIdentity(
        newDisplayName: String,
        avatarId: String,
        frameId: AvatarFrameId? = AvatarFrameId.safeParse(_profile.value.equippedFrameId)
    ) {
        val prof = _profile.value
        val cleanName = newDisplayName.trim().take(40)
        val unlocked = AvatarCatalog.computeUnlockedAvatars(prof)
        val normalizedId = AvatarCatalog.normalizeAvatarId(avatarId)
        val safeAvatar = if (normalizedId in unlocked) normalizedId else prof.equippedAvatarId
        val safeFrame = frameId?.takeIf { it.name in prof.unlockedFrames }?.name

        val wantsRename = cleanName.isNotEmpty() && cleanName != prof.displayName
        // الأفاتار والإطار يُطبَّقان فوراً؛ الاسم لا يتغير إلا عبر مسار البطاقة/العملة (بتأكيد الخادم عند وجود حساب).
        _profile.update {
            it.copy(equippedAvatarId = safeAvatar, equippedFrameId = safeFrame, unlockedAvatars = unlocked)
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        _showAvatarPickerDialog.value = false
        if (_currentUser.value != null) {
            viewModelScope.launch {
                runCatching {
                    repository.updateIdentity(
                        displayName = prof.displayName.ifBlank { "Royal Hero" },
                        avatarId = safeAvatar,
                        frameId = safeFrame
                    )
                }
            }
        }
        if (wantsRename) {
            if (!prof.nameLocked || isDeveloper.value || prof.nameChangeCards > 0) {
                renameWithNameChangeCard(cleanName)
            } else {
                setOnlineBanner(strings.value.nameLockedHint)
            }
        }
    }

    /** تكلفة تغيير الاسم بـ RA (القيمة الافتراضية؛ الخادم يقرأ nameChangeCostRa من الإعدادات ويعيد القيمة الفعلية). */
    val nameChangeCostRa: Int get() = 3000

    /**
     * تغيير الاسم: مجاني أول مرة، ثم بطاقة تغيير الاسم أو [payWithRa] بعملة RA.
     * مع وجود حساب سحابي يقرّر الخادم ولا يتغير شيء محلياً قبل نجاحه؛ [onDone] يُستدعى بالنتيجة.
     */
    fun renameWithNameChangeCard(
        newDisplayName: String,
        payWithRa: Boolean = false,
        onDone: (Boolean) -> Unit = {}
    ): Boolean {
        val cleanName = newDisplayName.trim().replace(Regex("\\s+"), " ").take(40)
        if (cleanName.length < 2) { onDone(false); return false }
        val prof = _profile.value
        if (cleanName == prof.displayName) { onDone(false); return false }
        val needsPayment = prof.nameLocked && !isDeveloper.value
        val lacksPayment = needsPayment &&
            (if (payWithRa) prof.raBalance < nameChangeCostRa else prof.nameChangeCards <= 0)
        if (lacksPayment) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            setOnlineBanner(if (payWithRa) strings.value.nameChangeNotEnoughRa else strings.value.nameLockedHint)
            onDone(false)
            return false
        }
        fun applyLocal(cards: Int, ra: Int) {
            _profile.update {
                it.copy(displayName = cleanName, nameLocked = true, nameChangeCards = cards, raBalance = ra, coins = ra)
            }
            soundEngine.playSfx(SoundEffect.REWARD)
            haptics.trigger(HapticKind.VICTORY)
            setOnlineBanner(strings.value.renameSuccessNotice)
        }
        if (_currentUser.value == null) {
            // وضع الضيف: اقتصاد محلي فقط.
            val cards = if (needsPayment && !payWithRa) prof.nameChangeCards - 1 else prof.nameChangeCards
            val ra = if (needsPayment && payWithRa) prof.raBalance - nameChangeCostRa else prof.raBalance
            applyLocal(cards.coerceAtLeast(0), ra.coerceAtLeast(0))
            onDone(true)
            return true
        }
        viewModelScope.launch {
            repository.functionsClient.updatePlayerDisplayName(cleanName, payWithRa)
                .onSuccess { res ->
                    val cards = (res["nameChangeCards"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull() ?: prof.nameChangeCards
                    val ra = (res["raBalance"] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull() ?: prof.raBalance
                    val name = (res["displayName"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: cleanName
                    _profile.update { it.copy(displayName = name, nameLocked = true, nameChangeCards = cards, raBalance = ra, coins = ra) }
                    soundEngine.playSfx(SoundEffect.REWARD)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.renameSuccessNotice)
                    onDone(true)
                }
                .onFailure { e ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    haptics.trigger(HapticKind.ERROR)
                    setOnlineBanner(
                        when (e.message) {
                            "INSUFFICIENT_RA" -> strings.value.nameChangeNotEnoughRa
                            "NAME_LOCKED_NO_CARD" -> strings.value.nameLockedHint
                            "INVALID_DISPLAY_NAME" -> strings.value.nameChangeInvalid
                            else -> e.message ?: "Error"
                        }
                    )
                    onDone(false)
                }
        }
        return true
    }

    // --- Public Royal Mail, Gift Codes & Support/Hacker Reports ---

    fun markAllPublicMailRead() {
        val mails = _publicMailState.value
        if (mails.isEmpty()) return
        val ids = mails.map { it.id }
        _profile.update { p ->
            val merged = (p.readPublicMailIds + ids).distinct().takeLast(200)
            if (merged == p.readPublicMailIds) p else p.copy(readPublicMailIds = merged)
        }
    }

    private fun jsonInt(o: kotlinx.serialization.json.JsonObject, key: String): Int? =
        (o[key] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toIntOrNull()

    /** يطبّق نتيجة الخادم (الأرصدة والتعزيزات والبطاقات) على الملف المحلي؛ الخادم هو المرجع. */
    private fun applyClaimResult(res: kotlinx.serialization.json.JsonObject) {
        _profile.update { p ->
            val ra = jsonInt(res, "raBalance") ?: p.raBalance
            val pu = (res["powerUps"] as? kotlinx.serialization.json.JsonObject)?.let { o ->
                PowerUpType.ALL.associateWith { t -> jsonInt(o, t.name) ?: (p.powerUps[t] ?: 0) }
            } ?: p.powerUps
            p.copy(
                coins = ra,
                raBalance = ra,
                rsBalance = jsonInt(res, "rsBalance") ?: p.rsBalance,
                relicShards = jsonInt(res, "relicShards") ?: p.relicShards,
                xp = jsonInt(res, "xp") ?: p.xp,
                nameChangeCards = jsonInt(res, "nameChangeCards") ?: p.nameChangeCards,
                powerUps = pu
            )
        }
    }

    fun claimPublicMailGift(mail: PublicMailItem) {
        val prof = _profile.value
        if (!mail.hasAttachableGift || mail.id in prof.claimedPublicMailIds) return
        fun markClaimed() = _profile.update { p ->
            p.copy(
                readPublicMailIds = (p.readPublicMailIds + mail.id).distinct().takeLast(200),
                claimedPublicMailIds = (p.claimedPublicMailIds + mail.id).distinct().takeLast(200)
            )
        }
        if (_currentUser.value == null) {
            // ضيف: لا مكافآت من بريد سحابي دون حساب.
            setOnlineBanner(strings.value.offlineNoticeHonest)
            return
        }
        viewModelScope.launch {
            repository.functionsClient.claimReward("MAIL_GIFT", mail.id, newIdempKey("mail_${mail.id}"))
                .onSuccess { res ->
                    applyClaimResult(res)
                    markClaimed()
                    soundEngine.playSfx(SoundEffect.REWARD)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.rewardsEarned)
                }
                .onFailure { e ->
                    if (e.message == "MAIL_ALREADY_CLAIMED") markClaimed()
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(e.message ?: "Error")
                }
        }
    }

    fun redeemGiftCode(rawCode: String, onResult: (Boolean, String) -> Unit) {
        val clean = rawCode.trim().uppercase().replace(" ", "")
        if (clean.length < 3) {
            onResult(false, strings.value.redeemCodeInvalid)
            return
        }
        if (_currentUser.value == null) {
            onResult(false, strings.value.offlineNoticeHonest)
            return
        }
        if (clean in _profile.value.redeemedGiftCodes) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            onResult(false, strings.value.redeemCodeInvalid)
            return
        }
        viewModelScope.launch {
            repository.functionsClient.claimReward(
                rewardType = "GIFT_CODE",
                targetId = clean,
                idempotencyKey = "gift_${clean}_${newIdempKey("g").takeLast(10)}"
            ).onSuccess { res ->
                _profile.update { p -> p.copy(redeemedGiftCodes = (p.redeemedGiftCodes + clean).distinct().takeLast(200)) }
                applyClaimResult(res)
                val ra = jsonInt(res, "raDelta") ?: 0
                val cards = jsonInt(res, "nameCardDelta") ?: 0
                val summary = buildString {
                    if (ra > 0) append("+$ra RA ")
                    val rsGain = jsonInt(res, "rsDelta") ?: 0
                    if (rsGain > 0) append("+$rsGain RS ")
                    if (cards > 0) append("+$cards ${strings.value.nameChangeCardLabel} ")
                }.trim().ifEmpty { clean }
                soundEngine.playSfx(SoundEffect.VICTORY)
                haptics.trigger(HapticKind.VICTORY)
                onResult(true, strings.value.redeemCodeSuccess(summary))
            }.onFailure { e ->
                if (e.message == "CODE_ALREADY_REDEEMED") {
                    _profile.update { p -> p.copy(redeemedGiftCodes = (p.redeemedGiftCodes + clean).distinct().takeLast(200)) }
                }
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
                onResult(false, strings.value.redeemCodeInvalid)
            }
        }
    }

    fun submitSupportReport(
        category: String,
        targetPlayerCode: String,
        subject: String,
        message: String,
        onDone: (Boolean, String) -> Unit
    ) {
        if (_currentUser.value == null) {
            onDone(false, strings.value.offlineNoticeHonest)
            return
        }
        val cleanMsg = message.trim()
        if (cleanMsg.length < 4) {
            onDone(false, strings.value.reportMessageHint)
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.submitSupportReport(
                    playerCode = _profile.value.playerCode,
                    playerName = _profile.value.displayName,
                    category = category,
                    targetPlayerCode = targetPlayerCode,
                    subject = subject,
                    message = cleanMsg
                )
            }.onSuccess {
                soundEngine.playSfx(SoundEffect.REWARD)
                onDone(true, strings.value.reportSubmittedNotice)
            }.onFailure { err ->
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                onDone(false, err.message ?: "Error")
            }
        }
    }

    fun equipFrame(frameId: AvatarFrameId?) {
        val prof = _profile.value
        if (frameId != null && frameId.name !in prof.unlockedFrames) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        val frameStr = frameId?.name
        _profile.update { it.copy(equippedFrameId = frameStr) }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.TAP)
        if (_currentUser.value != null) {
            viewModelScope.launch {
                runCatching {
                    repository.updateIdentity(
                        displayName = prof.displayName.ifBlank { _currentUser.value?.displayName ?: "Hero" },
                        avatarId = prof.equippedAvatarId,
                        frameId = frameStr
                    )
                }
            }
        }
    }

    fun currentLeaderboardRank(): Int? {
        val myUid = _currentUser.value?.uid ?: return null
        val list = (_leaderboardState.value as? CloudUiState.Success)?.data ?: return null
        val idx = list.indexOfFirst { it.userId == myUid }
        return if (idx >= 0) idx + 1 else null
    }

    fun claimFrameShard(source: FrameShardSource): Boolean {
        val rank = currentLeaderboardRank()
        val (updated, ok) = AvatarFrameCatalog.claimShardSource(
            profile = _profile.value,
            source = source,
            weeklyRank = rank,
            monthlyRank = rank
        )
        if (!ok) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return false
        }
        if (_currentUser.value == null) {
            _profile.value = updated
            soundEngine.playSfx(SoundEffect.REWARD)
            haptics.trigger(HapticKind.VICTORY)
            return true
        }
        // الخادم يتحقق من المصدر والشرط بنفسه (لا يثق بعدد الشظايا ولا بالترتيب من العميل).
        viewModelScope.launch {
            repository.functionsClient.claimReward(
                rewardType = "FRAME_SHARD",
                targetId = source.claimId,
                idempotencyKey = newIdempKey("shard_${source.claimId}")
            ).onSuccess { res ->
                _profile.value = updated
                applyClaimResult(res)
                soundEngine.playSfx(SoundEffect.REWARD)
                haptics.trigger(HapticKind.VICTORY)
            }.onFailure { e ->
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
                setOnlineBanner(e.message ?: "Error")
            }
        }
        return true
    }

    fun unlockReadyFrame(frameId: AvatarFrameId): Boolean {
        val (updated, ok) = AvatarFrameCatalog.unlockReadyFrame(_profile.value, frameId)
        if (!ok) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return false
        }
        if (_currentUser.value == null) {
            _profile.value = updated
            soundEngine.playSfx(SoundEffect.REWARD)
            haptics.trigger(HapticKind.VICTORY)
            return true
        }
        viewModelScope.launch {
            repository.functionsClient.claimReward(
                rewardType = "FRAME_UNLOCK",
                targetId = frameId.name,
                idempotencyKey = newIdempKey("frame_${frameId.name}")
            ).onSuccess { res ->
                _profile.value = updated
                applyClaimResult(res)
                soundEngine.playSfx(SoundEffect.REWARD)
                haptics.trigger(HapticKind.VICTORY)
            }.onFailure { e ->
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                setOnlineBanner(e.message ?: "Error")
            }
        }
        return true
    }

    fun updateProfilePrivacy(publicVisible: Boolean) {
        _profile.update { it.copy(profilePublicVisible = publicVisible) }
        soundEngine.playSfx(SoundEffect.SETTINGS_TOGGLE)
        if (_currentUser.value != null) {
            viewModelScope.launch {
                runCatching { repository.updateProfilePrivacy(publicVisible) }
            }
        }
    }

    fun blockUser(uid: String) {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank() || cleanUid == _currentUser.value?.uid) return
        val next = (_profile.value.blockedUids + cleanUid).distinct()
        _profile.update { it.copy(blockedUids = next) }
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        if (_inspectedPlayerCard.value?.userId == cleanUid) _inspectedPlayerCard.value = null
        if (_currentUser.value != null) {
            viewModelScope.launch { runCatching { repository.updateBlockedUids(next) } }
        }
    }

    fun unblockUser(uid: String) {
        val next = _profile.value.blockedUids.filter { it != uid }
        _profile.update { it.copy(blockedUids = next) }
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        if (_currentUser.value != null) {
            viewModelScope.launch { runCatching { repository.updateBlockedUids(next) } }
        }
    }

    fun inspectPlayer(card: PublicPlayerCard?) {
        _inspectedPlayerCard.value = card
        if (card != null) soundEngine.playSfx(SoundEffect.PANEL_OPEN)
    }

    fun exportProfileBackupJson(): String {
        recordAudit("LOCAL", "BACKUP_EXPORT", "Exported local profile & settings JSON backup")
        return prefs.exportBackupJson(_profile.value, _settings.value)
    }

    fun importProfileBackupJson(rawJson: String): Result<Unit> {
        val res = prefs.restoreBackupJson(rawJson, activeProfileUid)
        res.onSuccess { (restoredProf, restoredSet) ->
            _profile.value = restoredProf.copy(
                equippedAvatarId = AvatarCatalog.normalizeAvatarId(restoredProf.equippedAvatarId),
                unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(restoredProf)
            )
            _settings.value = restoredSet
            soundEngine.applySettings(restoredSet)
            haptics.enabled = restoredSet.vibrationEnabled
            recordAudit("LOCAL", "BACKUP_RESTORE", "Restored local backup (Lv.${restoredProf.highestUnlockedLevel})")
            soundEngine.playSfx(SoundEffect.REWARD)
        }.onFailure {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
        }
        return res.map { }
    }

    // --- Meta Progression & Server-Authoritative Economy Actions ---

    fun buyShopOffer(offer: ShopOffer) {
        if (offer.packType != null) {
            openAlbumPack(offer.packType)
            return
        }
        val prof = _profile.value
        val signedIn = _currentUser.value != null
        if (!signedIn) {
            if (offer.currency == CurrencyType.RS || offer.grantsPassPremium || offer.grantsRa > 0) {
                openAuthPrompt()
                return
            }
            if (prof.effectiveRa < offer.coinCost) {
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
                return
            }
            val nextPowerUps = prof.powerUps.toMutableMap()
            if (offer.isBundle) {
                PowerUpType.ALL.forEach { pu -> nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + offer.quantity }
            } else if (offer.powerUp != null) {
                nextPowerUps[offer.powerUp] = (nextPowerUps[offer.powerUp] ?: 0) + offer.quantity
            }
            val nextRa = (prof.effectiveRa - offer.coinCost).coerceAtLeast(0)
            _profile.value = prof.copy(coins = nextRa, raBalance = nextRa, powerUps = nextPowerUps)
            soundEngine.playSfx(SoundEffect.REWARD)
            haptics.trigger(HapticKind.MATCH3)
            return
        }

        val balance = if (offer.currency == CurrencyType.RS) prof.rsBalance else prof.effectiveRa
        if (balance < offer.coinCost) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }

        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.purchaseStoreOffer(offer.id, newIdempKey("store_${offer.id}"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.REWARD)
                    haptics.trigger(HapticKind.MATCH3)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    haptics.trigger(HapticKind.ERROR)
                    setOnlineBanner(err.message ?: "Store error")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun claimDailyReward() {
        val prof = _profile.value
        val today = MetaProgression.getCurrentEpochDay()
        if (!MetaProgression.isDailyRewardReady(prof, today)) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        val streak = prof.dailyStreakDay.coerceIn(1, 7)
        val tier = MetaCatalog.DAILY_REWARD_CATALOG[streak - 1]
        val nextPowerUps = prof.powerUps.toMutableMap()
        tier.powerUp?.let { pu ->
            nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1
        }
        val nextStreak = if (streak >= 7) 1 else streak + 1
        val nextRa = prof.effectiveRa + tier.coins
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + tier.coins,
            xp = prof.xp + 25,
            powerUps = nextPowerUps,
            dailyStreakDay = nextStreak,
            lastDailyClaimEpochDay = today
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("DAILY", "day_$streak", newIdempKey("daily_$today"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.VICTORY)
    }

    fun claimQuest(questId: String) {
        val quest = MetaCatalog.QUEST_CATALOG.firstOrNull { it.id == questId } ?: return
        val prof = _profile.value
        if (!MetaProgression.isQuestClaimable(prof, quest)) return
        val nextPowerUps = prof.powerUps.toMutableMap()
        quest.powerUpReward?.let { pu ->
            nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1
        }
        val nextRa = prof.effectiveRa + quest.coinReward
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + quest.coinReward,
            xp = prof.xp + 35,
            powerUps = nextPowerUps,
            claimedQuestIds = prof.claimedQuestIds + quest.id
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("QUEST", quest.id, newIdempKey("quest_${quest.id}"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.MATCH3)
    }

    fun claimAchievement(achievementId: String) {
        val ach = MetaCatalog.ACHIEVEMENT_CATALOG.firstOrNull { it.id == achievementId } ?: return
        val prof = _profile.value
        if (!MetaProgression.isAchievementClaimable(prof, ach)) return
        val nextRa = prof.effectiveRa + ach.coinReward
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + ach.coinReward,
            xp = prof.xp + 50,
            claimedAchievementIds = prof.claimedAchievementIds + ach.id
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("ACHIEVEMENT", ach.id, newIdempKey("ach_${ach.id}"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.MATCH3)
    }

    fun restoreOrUpgradeRelic(relicId: String) {
        val relic = MetaCatalog.relicById(relicId) ?: return
        val prof = _profile.value
        if (prof.highestUnlockedLevel < relic.unlockAtLevel) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        val curLv = prof.relicLevels[relicId] ?: 0
        if (curLv >= 3) return
        val cost = if (curLv == 0) relic.restoreCostBase else MetaCatalog.relicUpgradeCost(relic, curLv)
        if (prof.effectiveRa < cost) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        val nextLevels = prof.relicLevels.toMutableMap().apply { put(relicId, curLv + 1) }
        val nextEquipped = if (curLv == 0 && prof.equippedRelicIds.size < 2 && relicId !in prof.equippedRelicIds) {
            prof.equippedRelicIds + relicId
        } else prof.equippedRelicIds

        val nextRa = prof.effectiveRa - cost
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            relicLevels = nextLevels,
            equippedRelicIds = nextEquipped
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.upgradeRelic(relicId, newIdempKey("relic_$relicId"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.SPECIAL)
    }

    fun toggleEquipRelic(relicId: String) {
        val prof = _profile.value
        if ((prof.relicLevels[relicId] ?: 0) <= 0) return
        val nextEquipped = if (relicId in prof.equippedRelicIds) {
            prof.equippedRelicIds.filter { it != relicId }
        } else {
            val trimmed = if (prof.equippedRelicIds.size >= 2) prof.equippedRelicIds.drop(1) else prof.equippedRelicIds
            trimmed + relicId
        }
        _profile.value = prof.copy(equippedRelicIds = nextEquipped)
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.toggleEquipRelic(relicId)
            }
        }
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun claimMilestone(milestone: MilestoneReward) {
        val prof = _profile.value
        if (!MetaProgression.isMilestoneClaimable(prof, milestone)) return
        val nextPowerUps = prof.powerUps.toMutableMap()
        milestone.powerUps.forEach { (pu, qty) ->
            nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + qty
        }
        val nextRa = prof.effectiveRa + milestone.coins
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + milestone.coins,
            xp = prof.xp + 60,
            powerUps = nextPowerUps,
            claimedMilestoneLevels = (prof.claimedMilestoneLevels + milestone.level).distinct().sorted()
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("MILESTONE", milestone.level.toString(), newIdempKey("ms_${milestone.level}"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.VICTORY)
    }

    fun getEventProgress(event: LiveEvent): Int {
        val prof = _profile.value
        return when (EventGoalKind.safeParse(event.goalKind)) {
            EventGoalKind.WIN_LEVELS -> prof.totalLevelsWon
            EventGoalKind.COLLECT_STARS -> prof.totalStars
            EventGoalKind.CLEAR_NIGHTMARES -> prof.clearedNightmares.size
            EventGoalKind.MATCH_PIECES -> prof.totalPiecesMatched
        }
    }

    fun claimLiveEvent(event: LiveEvent) {
        val prof = _profile.value
        if (event.id in prof.claimedEventIds) return
        if (getEventProgress(event) < event.targetCount) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        val nextPowerUps = prof.powerUps.toMutableMap()
        PowerUpType.safeParse(event.rewardPowerUp)?.let { pu ->
            nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + 1
        }
        val nextRa = prof.effectiveRa + event.rewardCoins
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + event.rewardCoins,
            xp = prof.xp + 55,
            powerUps = nextPowerUps,
            claimedEventIds = prof.claimedEventIds + event.id
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("EVENT", event.id, newIdempKey("evt_${event.id}"))
            }
        }
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.VICTORY)
        setOnlineBanner(strings.value.rewardsEarned)
    }

    fun campaignTierClaimKey(campaignId: String, tierId: String): String =
        "camp_${campaignId}_${tierId}"

    fun getCampaignTierProgress(tier: FeaturedCampaignTier): Int {
        val prof = _profile.value
        return when (EventGoalKind.safeParse(tier.goalKind)) {
            EventGoalKind.WIN_LEVELS -> prof.totalLevelsWon
            EventGoalKind.COLLECT_STARS -> prof.totalStars
            EventGoalKind.CLEAR_NIGHTMARES -> prof.clearedNightmares.size
            EventGoalKind.MATCH_PIECES -> prof.totalPiecesMatched
        }
    }

    fun claimCampaignTier(campaignId: String, tier: FeaturedCampaignTier) {
        val prof = _profile.value
        val key = campaignTierClaimKey(campaignId, tier.id)
        if (key in prof.claimedEventIds) return
        if (getCampaignTierProgress(tier) < tier.targetCount) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        val nextPowerUps = prof.powerUps.toMutableMap()
        PowerUpType.safeParse(tier.rewardPowerUp)?.let { pu ->
            nextPowerUps[pu] = (nextPowerUps[pu] ?: 0) + tier.rewardPowerUpCount.coerceIn(1, 10)
        }
        val nextRa = prof.effectiveRa + tier.rewardCoins
        _profile.value = prof.copy(
            coins = nextRa,
            raBalance = nextRa,
            earnedCoins = prof.earnedCoins + tier.rewardCoins,
            xp = prof.xp + 75,
            powerUps = nextPowerUps,
            claimedEventIds = prof.claimedEventIds + key
        )
        if (_currentUser.value != null) {
            viewModelScope.launch {
                repository.functionsClient.claimReward("EVENT", key, newIdempKey("camp_$key"))
            }
        }
        soundEngine.playSfx(SoundEffect.VICTORY)
        haptics.trigger(HapticKind.VICTORY)
        setOnlineBanner(strings.value.rewardsEarned)
    }

    // --- RELICS PASS & RELICS ALBUM (Season 01: SAVE THE KING) ---

    /** يدفع RS ويهدي التذكرة الملكية للاعب آخر عبر رمزه (7 أرقام). */
    fun giftPassPremium(targetPlayerCode: String, onDone: (Boolean, String) -> Unit) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        val code = targetPlayerCode.trim()
        if (_isEconomyActionPending.value) return
        if (_profile.value.rsBalance < RelicsPassCatalog.PREMIUM_PRICE_RS) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            onDone(false, strings.value.relicsPassGiftNotEnoughRs)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.giftPassPremium(code, newIdempKey("giftpass"))
                .onSuccess { res ->
                    jsonInt(res, "rsBalance")?.let { rs -> _profile.update { it.copy(rsBalance = rs) } }
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    haptics.trigger(HapticKind.VICTORY)
                    onDone(true, strings.value.relicsPassGiftSent)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    onDone(
                        false,
                        when (err.message) {
                            "TARGET_NOT_FOUND" -> strings.value.relicsPassGiftTargetNotFound
                            "TARGET_ALREADY_OWNS_PASS" -> strings.value.relicsPassGiftAlreadyOwned
                            "CANNOT_GIFT_SELF" -> strings.value.relicsPassGiftSelf
                            "INSUFFICIENT_RS" -> strings.value.relicsPassGiftNotEnoughRs
                            else -> err.message ?: "Error"
                        }
                    )
                }
            _isEconomyActionPending.value = false
        }
    }

    fun unlockPremiumPass() {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        if (_profile.value.passPremiumOwned || _isEconomyActionPending.value) return
        if (_profile.value.rsBalance < RelicsPassCatalog.PREMIUM_PRICE_RS) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.purchaseStoreOffer("rs_pass_premium", newIdempKey("pass_prem"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.relicsPassPremiumActive)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Pass unlock failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun claimPassTier(tier: Int, premium: Boolean) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        val prof = _profile.value
        val curTier = RelicsPassCatalog.currentTierForXp(prof.passXp)
        if (tier > curTier) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        if (premium && !prof.passPremiumOwned) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        val already = if (premium) tier in prof.passClaimedPremiumTiers else tier in prof.passClaimedFreeTiers
        if (already || _isEconomyActionPending.value) return

        val rewardType = if (premium) "PASS_TIER_PREMIUM" else "PASS_TIER"
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.claimReward(rewardType, tier.toString(), newIdempKey("${rewardType}_$tier"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.REWARD)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.rewardsEarned)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Claim failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun openAlbumPack(packType: PackType) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        val spec = RelicsAlbumCatalog.PACKS.firstOrNull { it.packType == packType } ?: return
        val prof = _profile.value
        val bal = if (spec.currency == CurrencyType.RS) prof.rsBalance else prof.effectiveRa
        if (bal < spec.price) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        if (_isEconomyActionPending.value) return
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.openAlbumPack(packType, newIdempKey("pack_${packType.name}"))
                .onSuccess { res ->
                    _lastPackOpenResult.value = res
                    _profile.update { cur ->
                        val nextCounts = cur.albumCardCounts.toMutableMap()
                        res.pulledCards.forEach { pulled ->
                            nextCounts[pulled.cardId] = (nextCounts[pulled.cardId] ?: 0) + 1
                        }
                        cur.copy(
                            coins = res.raBalance,
                            raBalance = res.raBalance,
                            rsBalance = res.rsBalance,
                            relicShards = res.relicShards,
                            albumCardCounts = nextCounts
                        )
                    }
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    haptics.trigger(HapticKind.VICTORY)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    haptics.trigger(HapticKind.ERROR)
                    setOnlineBanner(err.message ?: "Pack open failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun craftAlbumCard(cardId: String) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        val card = RelicsAlbumCatalog.CARDS_BY_ID[cardId] ?: return
        val cost = RelicsAlbumCatalog.craftCostShards(card.rarity)
        if (_profile.value.relicShards < cost || _isEconomyActionPending.value) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.craftAlbumCard(cardId, newIdempKey("craft_$cardId"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.REWARD)
                    haptics.trigger(HapticKind.SPECIAL)
                    setOnlineBanner(strings.value.rewardsEarned)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Craft failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun claimAlbumSetReward(setId: String) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        if (setId in _profile.value.albumClaimedSetIds || _isEconomyActionPending.value) return
        val cards = RelicsAlbumCatalog.cardsForSet(setId)
        if (cards.any { (_profile.value.albumCardCounts[it.cardId] ?: 0) <= 0 }) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.claimReward("ALBUM_SET", setId, newIdempKey("aset_$setId"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.rewardsEarned)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Claim failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun claimAlbumGrandReward() {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        if (_profile.value.albumGrandRewardClaimed || _isEconomyActionPending.value) return
        if (RelicsAlbumCatalog.CARDS.any { (_profile.value.albumCardCounts[it.cardId] ?: 0) <= 0 }) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.claimReward("ALBUM_GRAND", RelicsAlbumCatalog.SEASON_ID, newIdempKey("agrand"))
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    haptics.trigger(HapticKind.VICTORY)
                    setOnlineBanner(strings.value.rewardsEarned)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Claim failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun proposeCardTrade(recipientUid: String, offeredCardId: String, requestedCardId: String) {
        if (_currentUser.value == null) {
            openAuthPrompt()
            return
        }
        val offeredCard = RelicsAlbumCatalog.CARDS_BY_ID[offeredCardId] ?: return
        if (offeredCard.rarity == CardRarity.ROYAL) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        if ((_profile.value.albumCardCounts[offeredCardId] ?: 0) < 2) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.proposeCardTrade(recipientUid, offeredCardId, requestedCardId)
                .onSuccess {
                    soundEngine.playSfx(SoundEffect.REWARD)
                    setOnlineBanner(strings.value.albumTradeTab)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Trade failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun respondCardTrade(tradeId: String, accept: Boolean) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            _isEconomyActionPending.value = true
            repository.functionsClient.respondCardTrade(tradeId, accept)
                .onSuccess {
                    soundEngine.playSfx(if (accept) SoundEffect.VICTORY else SoundEffect.UI_CLICK)
                }
                .onFailure { err ->
                    soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                    setOnlineBanner(err.message ?: "Trade response failed")
                }
            _isEconomyActionPending.value = false
        }
    }

    fun playFeaturedCampaignLevel(levelNumber: Int) {
        if (_accountStatus.value == AccountStatus.SUSPENDED) {
            setOnlineBanner(strings.value.accountSuspendedNotice)
            return
        }
        _isEditorPlaytest.value = false
        soundEngine.playSfx(SoundEffect.LEVEL_SELECT)
        haptics.trigger(HapticKind.TAP)
        startLevelFromDefinition(LevelCatalog.levelByNumber(levelNumber), isPlaytest = false)
    }

    // --- Social & Admin Cloud Operations ---

    private fun buildMyCard(): PublicPlayerCard {
        val uid = _currentUser.value?.uid.orEmpty()
        val p = _profile.value
        return PublicPlayerCard(
            id = uid,
            userId = uid,
            displayName = p.displayName.ifBlank { _currentUser.value?.displayName ?: "Hero" },
            equippedAvatarId = p.equippedAvatarId,
            equippedFrameId = p.equippedFrameId.orEmpty(),
            xp = AvatarFrameCatalog.computeXpProgress(p).totalXp,
            totalStars = p.totalStars,
            bestScore = p.bestTotalScore,
            highestUnlockedLevel = p.highestUnlockedLevel,
            nightmaresCleared = p.clearedNightmares.size,
            accountStatus = _accountStatus.value.name,
            publicVisible = p.profilePublicVisible,
            clanId = activeCloudClanId,
            clanName = activeCloudClanName,
            playerCode = p.playerCode
        )
    }

    fun sendFriendRequest(target: PublicPlayerCard) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.sendFriendRequest(buildMyCard(), target)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun acceptFriendRequest(friendshipId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.acceptFriendRequest(friendshipId)
                soundEngine.playSfx(SoundEffect.REWARD)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun removeFriendship(friendshipId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.removeFriendship(friendshipId)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun openFriendChat(friendUid: String) {
        val myUid = _currentUser.value?.uid ?: return
        _selectedFriendChatId.value = repository.pairKey(myUid, friendUid)
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
    }

    fun closeFriendChat() {
        _selectedFriendChatId.value = null
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
    }

    fun sendFriendChatMessage(friendUid: String, text: String) {
        val myUid = _currentUser.value?.uid ?: return
        val chatId = repository.pairKey(myUid, friendUid)
        viewModelScope.launch {
            runCatching {
                repository.sendFriendMessage(chatId, buildMyCard(), listOf(myUid, friendUid), text)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun createClan(name: String, description: String, emblemId: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                val clanId = repository.createClan(buildMyCard(), name, description, emblemId, true)
                activeCloudClanId = clanId
                activeCloudClanName = name.trim()
                val myUid = _currentUser.value?.uid
                if (myUid != null) {
                    _clanMembersMap.update { it + (clanId to listOf(buildMyCard())) }
                }
                soundEngine.playSfx(SoundEffect.REWARD)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun joinClan(clan: Clan) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.joinClan(clan, buildMyCard())
                activeCloudClanId = clan.id
                activeCloudClanName = clan.name
                loadClanMembers(clan.copy(memberUids = (clan.memberUids + _currentUser.value!!.uid).distinct()))
                soundEngine.playSfx(SoundEffect.REWARD)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun leaveClan(clan: Clan) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.leaveClan(clan, buildMyCard())
                activeCloudClanId = null
                activeCloudClanName = null
                if (_selectedClanId.value == clan.id) _selectedClanId.value = null
                _clanMembersMap.update { it - clan.id }
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun loadClanMembers(clan: Clan) {
        if (_currentUser.value == null || clan.memberUids.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                val members = repository.fetchClanMembers(clan.memberUids)
                _clanMembersMap.update { it + (clan.id to members) }
            }
        }
    }

    fun searchPlayerBySevenDigitCode(rawCode: String) {
        val clean = rawCode.trim()
        if (!isSevenDigitNumericCode(clean)) {
            _searchedPlayerResult.value = null
            _searchedPlayerNotFound.value = true
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        viewModelScope.launch {
            _isSearchingPlayer.value = true
            _searchedPlayerNotFound.value = false
            val found = runCatching { repository.lookupPlayerBySevenDigitCode(clean) }.getOrNull()
            _searchedPlayerResult.value = found
            _searchedPlayerNotFound.value = (found == null)
            _isSearchingPlayer.value = false
            soundEngine.playSfx(if (found != null) SoundEffect.REWARD else SoundEffect.INVALID_SWAP)
        }
    }

    fun clearPlayerSearch() {
        _searchedPlayerResult.value = null
        _searchedPlayerNotFound.value = false
    }

    fun createFriendChallenge(opponent: PublicPlayerCard, levelNumber: Int, mode: ChallengeMode, note: String = "") {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.createFriendChallenge(
                    myCard = buildMyCard(),
                    opponent = opponent,
                    mode = mode,
                    levelNumber = levelNumber,
                    note = note
                )
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.friendChallengesTitle)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun launchFriendChallenge(challenge: FriendChallengeItem) {
        if (_accountStatus.value == AccountStatus.SUSPENDED) {
            setOnlineBanner(strings.value.accountSuspendedNotice)
            return
        }
        _activeChallenge.value = challenge
        _isEditorPlaytest.value = false
        viewModelScope.launch {
            if (challenge.status == "PENDING") {
                runCatching { repository.updateFriendChallengeProgress(challenge, 0, 0, acceptedOnly = true) }
            }
        }
        startLevelFromDefinition(LevelCatalog.levelByNumber(challenge.levelNumber), isPlaytest = false)
    }

    fun declineFriendChallenge(challenge: FriendChallengeItem) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.declineOrCancelFriendChallenge(challenge)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun openClanChat(clanId: String) {
        _selectedClanId.value = clanId
        soundEngine.playSfx(SoundEffect.PANEL_OPEN)
    }

    fun closeClanChat() {
        _selectedClanId.value = null
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
    }

    fun sendClanChatMessage(clan: Clan, text: String) {
        if (_currentUser.value == null) return
        viewModelScope.launch {
            runCatching {
                repository.sendClanMessage(clan.id, buildMyCard(), clan.memberUids, text)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    // --- Admin Actions ---

    fun adminSaveConfig(cfg: GameConfig) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminSaveConfig(cfg)
                recordAudit("CLOUD", "SAVE_CONFIG", "Guest cap=${cfg.guestMaxLevel}, CoinMult=x${cfg.globalCoinMultiplier}")
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminSeedDefaultEvents() {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminSeedDefaultEvents()
                recordAudit("CLOUD", "SEED_EVENTS", "Seeded default Daily/Weekly/Seasonal events")
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminUpsertEvent(event: LiveEvent) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminUpsertEvent(event)
                recordAudit("CLOUD", "UPSERT_EVENT", "${event.titleEn} (${event.category})")
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminDeleteEvent(eventId: String) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminDeleteEvent(eventId)
                recordAudit("CLOUD", "DELETE_EVENT", "Deleted $eventId")
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    private fun adminRpc(label: String, detail: String, call: suspend () -> Result<kotlinx.serialization.json.JsonObject>) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            call().onSuccess {
                recordAudit("CLOUD", label, detail)
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    private fun powerUpGiftMap(qty: Int): Map<String, Int> =
        if (qty > 0) PowerUpType.ALL.associate { it.name to qty } else emptyMap()

    fun adminUpdatePlayerAccount(
        target: CloudUserProfile,
        newCoins: Int,
        newHighestLevel: Int,
        newStatus: AccountStatus,
        powerUpGift: Int = 0
    ) = adminRpc("UPDATE_PLAYER", "${target.displayName} -> ${newStatus.name}, Lv.$newHighestLevel") {
        repository.functionsClient.adminUpdatePlayerEconomy(
            targetUid = target.userId,
            raDelta = newCoins.coerceIn(0, 10_000_000) - target.coins,
            rsDelta = 0,
            shardsDelta = 0,
            accountStatus = newStatus.name,
            highestUnlockedLevel = newHighestLevel,
            powerUpDeltas = powerUpGiftMap(powerUpGift),
            reason = "Dev panel account edit"
        )
    }

    fun adminUpdateFullPlayerProfile(
        target: CloudUserProfile,
        newPlayerCode: String,
        newDisplayName: String,
        newAvatarId: String,
        newFrameId: String?,
        newCoins: Int,
        newHighestLevel: Int,
        newStatus: AccountStatus,
        newNameChangeCards: Int,
        powerUpGift: Int = 0
    ) = adminRpc("FULL_EDIT_PLAYER", "${target.userId} • $newDisplayName • Lv.$newHighestLevel") {
        // الأفاتار والإطارات ورمز اللاعب ملكية يحددها الخادم؛ لوحة المطور تعدّل الرصيد والاسم والحالة والمستوى والبطاقات والتعزيزات.
        repository.functionsClient.adminUpdatePlayerEconomy(
            targetUid = target.userId,
            raDelta = newCoins.coerceIn(0, 10_000_000) - target.coins,
            rsDelta = 0,
            shardsDelta = 0,
            accountStatus = newStatus.name,
            highestUnlockedLevel = newHighestLevel,
            nameCardsDelta = newNameChangeCards.coerceIn(0, 999) - target.nameChangeCards,
            powerUpDeltas = powerUpGiftMap(powerUpGift),
            displayName = newDisplayName.trim().take(40),
            reason = "Dev panel full edit"
        )
    }

    fun adminApplyTimedBan(targetUid: String, durationMs: Long?, reason: String) {
        val until = if (durationMs == null || durationMs <= 0L) 0L else System.currentTimeMillis() + durationMs
        val tag = if (until == 0L) "UNBAN" else "BAN_${(durationMs ?: 0L) / 60000L}m"
        adminRpc(tag, "$targetUid: ${reason.take(60)}") {
            repository.functionsClient.adminUpdatePlayerEconomy(
                targetUid = targetUid,
                raDelta = 0,
                rsDelta = 0,
                shardsDelta = 0,
                accountStatus = if (until > 0L) "SUSPENDED" else "ACTIVE",
                bannedUntilEpochMs = until,
                banReason = if (until > 0L) reason.trim().take(200) else "",
                reason = reason.trim().take(200)
            )
        }
    }

    fun adminBroadcastGiftToAllUsers(
        coinsBonus: Int,
        powerUpBonus: PowerUpType?,
        powerUpQty: Int,
        nameCardBonus: Int,
        mailTitleAr: String,
        mailTitleEn: String,
        mailBodyAr: String,
        mailBodyEn: String
    ) {
        if (!isDeveloper.value) return
        val broadcastId = "bc_" + java.util.UUID.randomUUID().toString().replace("-", "").take(24)
        viewModelScope.launch {
            repository.functionsClient.adminBroadcastGift(
                broadcastId = broadcastId,
                raBonus = coinsBonus,
                nameCardBonus = nameCardBonus,
                powerUpName = powerUpBonus?.name,
                powerUpQty = powerUpQty
            ).onSuccess { res ->
                val count = res["recipients"]?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } ?: "?"
                runCatching {
                    repository.adminPublishPublicMail(
                        PublicMailItem(
                            id = "mail_$broadcastId",
                            titleAr = mailTitleAr, titleEn = mailTitleEn,
                            bodyAr = mailBodyAr, bodyEn = mailBodyEn,
                            senderEmail = _currentUser.value?.email.orEmpty()
                        )
                    )
                }
                recordAudit("CLOUD", "BROADCAST_GIFT", "RA $coinsBonus & cards $nameCardBonus -> $count accounts ($broadcastId)")
                soundEngine.playSfx(SoundEffect.VICTORY)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminPublishPublicMail(mail: PublicMailItem) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminPublishPublicMail(
                    mail.copy(senderEmail = _currentUser.value?.email.orEmpty())
                )
                recordAudit("CLOUD", "PUBLISH_MAIL", mail.titleEn.ifBlank { mail.titleAr })
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminDeletePublicMail(mailId: String) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminDeletePublicMail(mailId)
                recordAudit("CLOUD", "DELETE_MAIL", mailId)
                soundEngine.playSfx(SoundEffect.UI_CLICK)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminUpsertGiftCode(spec: GiftCodeSpec) = adminRpc("UPSERT_GIFT_CODE", spec.code) {
        repository.functionsClient.adminUpsertGiftCode(spec)
    }

    fun adminDeleteGiftCode(codeId: String) = adminRpc("DELETE_GIFT_CODE", codeId) {
        repository.functionsClient.adminDeleteGiftCode(codeId)
    }

    fun adminResolveSupportReport(reportId: String, newStatus: String, adminReply: String) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            runCatching {
                repository.adminResolveSupportReport(reportId, newStatus, adminReply)
                recordAudit("CLOUD", "RESOLVE_REPORT", "$reportId -> $newStatus")
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Error") }
        }
    }

    fun adminUpdatePlayerEconomy(
        targetUid: String,
        raDelta: Int,
        rsDelta: Int,
        shardsDelta: Int,
        accountStatus: String? = null,
        highestUnlockedLevel: Int? = null
    ) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            repository.functionsClient.adminUpdatePlayerEconomy(
                targetUid = targetUid,
                raDelta = raDelta,
                rsDelta = rsDelta,
                shardsDelta = shardsDelta,
                accountStatus = accountStatus,
                highestUnlockedLevel = highestUnlockedLevel
            ).onSuccess {
                recordAudit("CLOUD", "ECONOMY_DELTA", "$targetUid RA:$raDelta RS:$rsDelta Shards:$shardsDelta")
                soundEngine.playSfx(SoundEffect.REWARD)
                setOnlineBanner(strings.value.devSavedSuccess)
            }.onFailure { setOnlineBanner(it.message ?: "Admin RPC failed") }
        }
    }

    fun adminSeedSeason01All() {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            repository.functionsClient.adminSeedSeason01All()
                .onSuccess {
                    recordAudit("CLOUD", "SEED_SEASON_01", "Seeded Season 01 Pass, Album & Catalog")
                    soundEngine.playSfx(SoundEffect.VICTORY)
                    setOnlineBanner(strings.value.devSavedSuccess)
                }
                .onFailure { setOnlineBanner(it.message ?: "Seed failed") }
        }
    }

    fun adminPublishLevelBatch(batchId: String, startLevel: Int, count: Int = 10) {
        if (!isDeveloper.value) return
        val cleanId = batchId.trim().ifBlank { "batch_${startLevel}_${startLevel + count - 1}" }
        viewModelScope.launch {
            repository.functionsClient.adminPublishLevelBatch(cleanId, startLevel, count)
                .onSuccess {
                    recordAudit("CLOUD", "PUBLISH_BATCH", "$cleanId ($count levels)")
                    soundEngine.playSfx(SoundEffect.REWARD)
                    setOnlineBanner(strings.value.devSavedSuccess)
                }
                .onFailure { setOnlineBanner(it.message ?: "Batch publish failed") }
        }
    }

    fun adminRollbackLevelBatch(batchId: String) {
        if (!isDeveloper.value) return
        viewModelScope.launch {
            repository.functionsClient.adminRollbackLevelBatch(batchId)
                .onSuccess {
                    recordAudit("CLOUD", "ROLLBACK_BATCH", batchId)
                    soundEngine.playSfx(SoundEffect.UI_CLICK)
                    setOnlineBanner(strings.value.devSavedSuccess)
                }
                .onFailure { setOnlineBanner(it.message ?: "Rollback failed") }
        }
    }

    fun saveAdminGithubSettings(pat: String, config: GithubPublishConfig) {
        if (!isDeveloper.value) return
        prefs.saveAdminGithubPat(pat)
        prefs.saveGithubPublishConfig(config)
        _adminGithubPat.value = pat.trim()
        _githubPublishConfig.value = config
        val rawUrl = "https://raw.githubusercontent.com/${config.owner}/${config.repo}/${config.branch}/${config.path.trimStart('/')}"
        val savedFeed = prefs.saveOtaFeedUrl(rawUrl)
        _otaState.update { it.copy(feedUrl = savedFeed) }
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun publishCurrentOtaToGithub(patOverride: String? = null, commitMessage: String = "") {
        if (!isDeveloper.value || _isPublishingToGithub.value) return
        val pat = patOverride?.trim()?.takeIf { it.isNotEmpty() } ?: _adminGithubPat.value
        if (pat.isBlank()) {
            _githubPublishStatus.value = "GitHub PAT is required"
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        prefs.saveAdminGithubPat(pat)
        _adminGithubPat.value = pat

        viewModelScope.launch {
            _isPublishingToGithub.value = true
            _githubPublishStatus.value = null
            val currentBase = _otaPayload.value ?: prefs.loadCachedOtaPayload() ?: otaService.loadBundledPayload()
                ?: RemoteLiveContentPayload()
            val mergedEditableMap = linkedMapOf<Int, EditableLevelSpec>().apply {
                currentBase.editableLevels.forEach { put(it.number, it) }
                _levelOverlaySnapshot.value.customLevels.forEach { put(it.number, it) }
            }
            val nextPayload = currentBase.copy(
                contentRevision = currentBase.contentRevision + 1,
                patchMode = OtaPatchMode.FULL,
                editableLevels = mergedEditableMap.values.sortedBy { it.number }
            )
            val msg = commitMessage.trim().ifBlank {
                "Publish Relics OTA rev #${nextPayload.contentRevision} (${nextPayload.levels.size + nextPayload.editableLevels.size} stages)"
            }
            otaService.publishLiveContentToGithub(
                pat = pat,
                payload = nextPayload,
                commitMessage = msg,
                config = _githubPublishConfig.value
            ).onSuccess { summary ->
                applyOtaPayload(nextPayload, OtaSourceLabel.GITHUB, markAsSynced = true)
                _githubPublishStatus.value = summary
                recordAudit("CLOUD", "GITHUB_PUBLISH", summary)
                soundEngine.playSfx(SoundEffect.VICTORY)
                setOnlineBanner(summary)
            }.onFailure { err ->
                _githubPublishStatus.value = err.message ?: "Publish failed"
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            }
            _isPublishingToGithub.value = false
        }
    }

    fun updateDraftOtaPayload(newPayload: RemoteLiveContentPayload) {
        applyOtaPayload(newPayload, _otaState.value.sourceLabel, markAsSynced = false)
        prefs.saveCachedOtaPayload(newPayload)
        recordAudit("LOCAL", "UPDATE_OTA_DRAFT", "Updated draft OTA rev#${newPayload.contentRevision}")
    }

    // --- Level Studio, Editor & ZIP Pack Importer ---

    private fun defaultEditorSpec(suggestedNumber: Int = 201): EditableLevelSpec = EditableLevelSpec(
        number = suggestedNumber,
        chapter = ((suggestedNumber - 1) / 20 + 1).coerceIn(1, 50),
        nameAr = "مرحلة مخصصة $suggestedNumber",
        nameEn = "Custom Stage $suggestedNumber",
        rows = 7,
        cols = 7,
        cellMask = LevelCatalog.maskForShape(com.example.relics.model.BoardShapeKind.RECTANGLE, 7, 7)
    )

    private fun recordAudit(scope: String, action: String, detail: String) {
        val actor = _currentUser.value?.email ?: _profile.value.displayName
        val entry = DevAuditEntry(
            id = "aud_${System.currentTimeMillis()}_${nextVfxId.getAndIncrement()}",
            timestampMs = System.currentTimeMillis(),
            scope = scope,
            action = action,
            detail = detail,
            actor = actor
        )
        _devAuditLog.value = levelOverlayStore.appendAuditEntry(entry)
    }

    fun openLevelInEditor(levelNumber: Int?) {
        val spec = if (levelNumber == null) {
            val nextNum = maxOf(201, (LevelCatalog.levelCatalog.maxOfOrNull { it.number } ?: 200) + 1)
            defaultEditorSpec(nextNum)
        } else {
            val custom = _levelOverlaySnapshot.value.customLevels.firstOrNull { it.number == levelNumber }
            custom ?: LevelValidator.fromLevelDefinition(
                level = LevelCatalog.levelByNumber(levelNumber),
                nameAr = LevelCatalog.getRemoteLevelCustomName(levelNumber, GameLanguage.AR) ?: "",
                nameEn = LevelCatalog.getRemoteLevelCustomName(levelNumber, GameLanguage.EN) ?: ""
            )
        }
        _editorUndoStack.value = emptyList()
        _editorRedoStack.value = emptyList()
        _editorDraftSpec.value = spec
        levelOverlayStore.saveDraftSpec(spec)
        soundEngine.playSfx(SoundEffect.UI_PRESS)
    }

    fun updateEditorDraft(nextSpec: EditableLevelSpec, recordHistory: Boolean = true) {
        val prev = _editorDraftSpec.value
        if (prev == nextSpec) return
        if (recordHistory) {
            _editorUndoStack.value = (_editorUndoStack.value + prev).takeLast(40)
            _editorRedoStack.value = emptyList()
        }
        _editorDraftSpec.value = nextSpec
        levelOverlayStore.saveDraftSpec(nextSpec)
    }

    fun undoEditorDraft() {
        val stack = _editorUndoStack.value
        if (stack.isEmpty()) return
        val restored = stack.last()
        _editorUndoStack.value = stack.dropLast(1)
        _editorRedoStack.value = (_editorRedoStack.value + _editorDraftSpec.value).takeLast(40)
        _editorDraftSpec.value = restored
        levelOverlayStore.saveDraftSpec(restored)
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun redoEditorDraft() {
        val stack = _editorRedoStack.value
        if (stack.isEmpty()) return
        val restored = stack.last()
        _editorRedoStack.value = stack.dropLast(1)
        _editorUndoStack.value = (_editorUndoStack.value + _editorDraftSpec.value).takeLast(40)
        _editorDraftSpec.value = restored
        levelOverlayStore.saveDraftSpec(restored)
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun saveEditorDraft() {
        levelOverlayStore.saveDraftSpec(_editorDraftSpec.value)
        recordAudit("LOCAL", "SAVE_DRAFT", "Saved draft #${_editorDraftSpec.value.number}")
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun publishEditorLevel(): LevelValidationResult {
        val spec = _editorDraftSpec.value
        val result = LevelValidator.validate(spec)
        if (!result.isValid) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return result
        }
        val nextSnapshot = LocalLevelOverlayStore.upsertSingleCustomLevel(_levelOverlaySnapshot.value, spec)
        _levelOverlaySnapshot.value = nextSnapshot
        levelOverlayStore.saveSnapshot(nextSnapshot)
        LevelCatalog.setLocalCustomLevelsOverlay(nextSnapshot.customLevels)
        recordAudit("LOCAL", "PUBLISH_LEVEL", "Published custom level #${spec.number} (${spec.rows}x${spec.cols})")
        soundEngine.playSfx(SoundEffect.REWARD)
        haptics.trigger(HapticKind.VICTORY)
        return result
    }

    fun deleteCustomLevel(levelNumber: Int) {
        val nextSnapshot = LocalLevelOverlayStore.deleteSingleCustomLevel(_levelOverlaySnapshot.value, levelNumber)
        _levelOverlaySnapshot.value = nextSnapshot
        levelOverlayStore.saveSnapshot(nextSnapshot)
        LevelCatalog.setLocalCustomLevelsOverlay(nextSnapshot.customLevels)
        recordAudit("LOCAL", "DELETE_CUSTOM_LEVEL", "Removed custom level #$levelNumber")
        soundEngine.playSfx(SoundEffect.UI_CLICK)
    }

    fun playtestEditorLevel(spec: EditableLevelSpec): LevelValidationResult {
        val result = LevelValidator.validate(spec)
        if (!result.isValid) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return result
        }
        val compiled = LevelValidator.toLevelDefinition(spec)
        _isEditorPlaytest.value = true
        recordAudit("LOCAL", "PLAYTEST_LEVEL", "Started playtest for #${spec.number}")
        startLevelFromDefinition(compiled, isPlaytest = true)
        return result
    }

    fun exitPlaytestToEditor() {
        stopGameplayTimers()
        _activeLevel.value = null
        _isEditorPlaytest.value = false
        _showPauseDialog.value = false
        _showExitConfirmDialog.value = false
        _showRestartConfirmDialog.value = false
        _route.value = if (isDeveloper.value) ScreenRoute.DEV_CONSOLE else ScreenRoute.MAIN_MENU
        soundEngine.playSfx(SoundEffect.PANEL_CLOSE)
    }

    fun stageZipPack(inputStream: InputStream, sizeBytes: Long?) {
        val existingNums = LevelCatalog.levelCatalog.map { it.number }.toSet()
        when (val res = LevelPackManager.parseAndStageZip(inputStream, sizeBytes, BuildConfig.VERSION_NAME, existingNums)) {
            is ZipStageResult.Success -> {
                _stagedLevelPack.value = res.stagedPack
                val isAr = _settings.value.language == GameLanguage.AR
                _packImportMessage.value = if (isAr) {
                    "تم تجهيز الحزمة «${res.stagedPack.manifest.nameAr.ifBlank { res.stagedPack.manifest.name }}» (${res.stagedPack.compiledLevels.size} مراحل جاهزة للمعاينة)"
                } else {
                    "Staged pack '${res.stagedPack.manifest.name}' (${res.stagedPack.compiledLevels.size} validated levels ready)"
                }
                recordAudit("LOCAL", "STAGE_ZIP_PACK", "${res.stagedPack.manifest.packId} (${res.stagedPack.compiledLevels.size} levels)")
                soundEngine.playSfx(SoundEffect.REWARD)
            }
            is ZipStageResult.Failure -> {
                _stagedLevelPack.value = null
                val isAr = _settings.value.language == GameLanguage.AR
                val header = if (isAr) res.reasonAr else res.reasonEn
                _packImportMessage.value = if (res.details.isEmpty()) header else "$header\n• ${res.details.take(4).joinToString("\n• ")}"
                recordAudit("LOCAL", "ZIP_REJECTED", res.reasonEn)
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
            }
        }
    }

    fun publishStagedPack(selectedNumbers: Set<Int>? = null, overwriteConflicts: Boolean = false) {
        val staged = _stagedLevelPack.value ?: return
        val next = LocalLevelOverlayStore.applyAtomicPublish(
            current = _levelOverlaySnapshot.value,
            staged = staged,
            selectedLevelNumbers = selectedNumbers,
            overwriteConflicts = overwriteConflicts
        )
        if (next == _levelOverlaySnapshot.value) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            return
        }
        _levelOverlaySnapshot.value = next
        levelOverlayStore.saveSnapshot(next)
        LevelCatalog.setLocalCustomLevelsOverlay(next.customLevels)
        _stagedLevelPack.value = null
        val isAr = _settings.value.language == GameLanguage.AR
        _packImportMessage.value = if (isAr) {
            "تم نشر حزمة المراحل في الخريطة بنجاح!"
        } else {
            "Level pack published atomically to Kingdom Map!"
        }
        recordAudit("LOCAL", "PUBLISH_ZIP_PACK", "${staged.manifest.packId} v${staged.manifest.version}")
        soundEngine.playSfx(SoundEffect.VICTORY)
        haptics.trigger(HapticKind.VICTORY)
    }

    fun rollbackPublishedLevels(): Boolean {
        val restored = LocalLevelOverlayStore.rollbackPreviousSnapshot(_levelOverlaySnapshot.value) ?: return false
        _levelOverlaySnapshot.value = restored
        levelOverlayStore.saveSnapshot(restored)
        LevelCatalog.setLocalCustomLevelsOverlay(restored.customLevels)
        val isAr = _settings.value.language == GameLanguage.AR
        _packImportMessage.value = if (isAr) "تم التراجع إلى النسخة السابقة من المراحل" else "Rolled back to previous level pack snapshot"
        recordAudit("LOCAL", "ROLLBACK_PACK", "Rolled back custom level overlay")
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        return true
    }

    fun clearStagedPack() {
        _stagedLevelPack.value = null
        _packImportMessage.value = null
    }

    fun setOnlineBanner(message: String) {
        _onlineStatusBanner.value = message
        bannerClearJob?.cancel()
        bannerClearJob = viewModelScope.launch {
            delay(3600L)
            _onlineStatusBanner.value = null
        }
    }

    fun clearOnlineBanner() {
        _onlineStatusBanner.value = null
    }

    // --- Core Gameplay ---

    fun startLevel(levelNumber: Int) {
        if (_accountStatus.value == AccountStatus.SUSPENDED) {
            setOnlineBanner(strings.value.accountSuspendedNotice)
            return
        }
        val effectiveGuestCap = effectiveConfig.value.guestMaxLevel
        if (_currentUser.value == null && levelNumber > effectiveGuestCap) {
            _levelPreviewTarget.value = null
            _authErrorMessage.value = null
            _showAuthPromptDialog.value = true
            soundEngine.playSfx(SoundEffect.PANEL_OPEN)
            return
        }
        _isEditorPlaytest.value = false
        startLevelFromDefinition(LevelCatalog.levelByNumber(levelNumber), isPlaytest = false)
    }

    private fun startLevelFromDefinition(level: LevelDefinition, isPlaytest: Boolean) {
        stopGameplayTimers()
        if (!isPlaytest) {
            _profile.update { it.copy(levelAttempts = it.levelAttempts + 1) }
        }
        val buffs = if (isPlaytest) {
            MetaProgression.computeEquippedRelicBuffs(PlayerProfile())
        } else {
            MetaProgression.computeEquippedRelicBuffs(_profile.value)
        }
        val initialObstacles = Match3Engine.createInitialObstacles(level)
        var initialBoard = Match3Engine.generateInitialBoard(level, initialObstacles).map { it.toMutableList() }

        val startingSpecialCount = (buffs.startingSpecials + level.startingSpecials).coerceAtMost(8)
        if (startingSpecialCount > 0) {
            val candidates = mutableListOf<GridCoord>()
            for (r in 0 until level.rows) {
                for (c in 0 until level.cols) {
                    val p = initialBoard[r][c]
                    if (Match3Engine.isInsideMask(level.cellMask, r, c) &&
                        !Match3Engine.isPinnedObstacle(initialObstacles[r][c]) &&
                        p != null && !p.isChest && p.special == SpecialType.NONE
                    ) {
                        candidates.add(GridCoord(r, c))
                    }
                }
            }
            val specialsPool = listOf(SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V, SpecialType.SIEGE_BOMB)
            candidates.shuffled().take(startingSpecialCount).forEachIndexed { idx, pt ->
                val cur = initialBoard[pt.row][pt.col] ?: return@forEachIndexed
                initialBoard[pt.row][pt.col] = cur.copy(special = specialsPool[idx % specialsPool.size])
            }
        }

        levelStartTotals = Triple(_profile.value.totalPiecesMatched, _profile.value.totalSpecialsForged, _profile.value.totalObstaclesBroken)
        moveCounterInLevel = 0
        _levelPreviewTarget.value = null
        _showPauseDialog.value = false
        _showExitConfirmDialog.value = false
        _showRestartConfirmDialog.value = false
        _route.value = ScreenRoute.GAMEPLAY

        val state = ActiveLevelState(
            level = level,
            board = initialBoard,
            obstacles = initialObstacles,
            movesLeft = level.moves + buffs.extraMoves,
            timeLeftSeconds = level.timeLimitSeconds,
            dangerMeter = if (level.nightmareScenario != null) 0.12f else 0f,
            score = 0,
            phase = BoardPhase.IDLE,
            scoreMultiplierPercent = buffs.scoreBoostPercent,
            coinBonusPercent = buffs.coinBoostPercent
        )
        _activeLevel.value = state
        soundEngine.playSfx(SoundEffect.LEVEL_SELECT)
        scheduleHintJob()
        if (level.nightmareScenario != null) {
            startNightmareTimer()
        }
    }

    fun startNextLevel() {
        val cur = _activeLevel.value ?: return
        if (_isEditorPlaytest.value) {
            exitPlaytestToEditor()
            return
        }
        val maxLv = maxOf(LevelCatalog.TOTAL_CAMPAIGN_LEVELS, LevelCatalog.levelCatalog.maxOfOrNull { it.number } ?: 200)
        val nextNum = (cur.level.number + 1).coerceAtMost(maxLv)
        startLevel(nextNum)
    }

    fun replayCurrentLevel() {
        val cur = _activeLevel.value ?: return
        if (_isEditorPlaytest.value) {
            startLevelFromDefinition(cur.level, isPlaytest = true)
        } else {
            startLevel(cur.level.number)
        }
    }

    fun skipCurrentNightmare() {
        val cur = _activeLevel.value ?: return
        if (cur.level.nightmareScenario == null) return
        val nextLv = maxOf(_profile.value.highestUnlockedLevel, cur.level.number + 1)
        _profile.update {
            it.copy(
                highestUnlockedLevel = min(nextLv, maxOf(LevelCatalog.TOTAL_CAMPAIGN_LEVELS, LevelCatalog.levelCatalog.size)),
                skippedLevels = (it.skippedLevels + cur.level.number).distinct()
            )
        }
        soundEngine.playSfx(SoundEffect.UI_PRESS)
        startNextLevel()
    }

    fun togglePowerUpSelection(powerUp: PowerUpType) {
        val state = _activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        val owned = _profile.value.powerUps[powerUp] ?: 0
        if (owned <= 0) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        val next = if (state.activePowerUp == powerUp) null else powerUp
        _activeLevel.value = state.copy(activePowerUp = next, selectedCell = null)
        soundEngine.playSfx(SoundEffect.UI_CLICK)
        haptics.trigger(HapticKind.TAP)
    }

    fun onTileTapped(coord: GridCoord) {
        val state = _activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        if (!Match3Engine.isInsideMask(state.level.cellMask, coord.row, coord.col)) return

        val powerUp = state.activePowerUp
        if (powerUp != null) {
            executePowerUpAt(powerUp, coord)
            return
        }

        if (!Match3Engine.canSwapCell(state.obstacles, state.level.cellMask, coord)) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }

        val tappedPiece = state.board.getOrNull(coord.row)?.getOrNull(coord.col)
        val selected = state.selectedCell
        if (selected == null) {
            if (tappedPiece != null && !tappedPiece.isChest && tappedPiece.special != SpecialType.NONE) {
                triggerSpecialTileTap(coord)
                return
            }
            _activeLevel.value = state.copy(selectedCell = coord, hintPair = null)
            soundEngine.playSfx(SoundEffect.PIECE_SELECT)
            haptics.trigger(HapticKind.TAP)
        } else if (selected == coord) {
            if (tappedPiece != null && !tappedPiece.isChest && tappedPiece.special != SpecialType.NONE) {
                triggerSpecialTileTap(coord)
                return
            }
            _activeLevel.value = state.copy(selectedCell = null)
            soundEngine.playSfx(SoundEffect.UI_CLICK)
        } else if (Match3Engine.areAdjacent(selected, coord)) {
            attemptSwap(selected, coord)
        } else {
            if (tappedPiece != null && !tappedPiece.isChest && tappedPiece.special != SpecialType.NONE) {
                triggerSpecialTileTap(coord)
                return
            }
            _activeLevel.value = state.copy(selectedCell = coord, hintPair = null)
            soundEngine.playSfx(SoundEffect.PIECE_SELECT)
            haptics.trigger(HapticKind.TAP)
        }
    }

    private fun triggerSpecialTileTap(coord: GridCoord) {
        val state = _activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        val piece = state.board.getOrNull(coord.row)?.getOrNull(coord.col) ?: return
        if (piece.isChest || piece.special == SpecialType.NONE) return

        hintJob?.cancel()
        boardOperationJob?.cancel()
        boardOperationJob = viewModelScope.launch {
            moveCounterInLevel++
            val nextFever = if (state.feverActive) state.comboFever else (state.comboFever - 0.08f).coerceAtLeast(0f)
            _activeLevel.value = state.copy(
                movesLeft = (state.movesLeft - 1).coerceAtLeast(0),
                comboFever = nextFever,
                selectedCell = null,
                hintPair = null,
                comboCount = 0
            )
            resolveBoardWithClears(
                initialMatchedKeys = emptySet(),
                extraBlastKeys = setOf(coordKey(coord.row, coord.col)),
                specialSpawns = emptyMap(),
                forceStrongBlast = true,
                turnEndedByMove = true
            )
        }
    }

    fun onSwipeSwap(from: GridCoord, to: GridCoord) {
        val state = _activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        if (state.activePowerUp != null) return
        if (!Match3Engine.areAdjacent(from, to)) return
        attemptSwap(from, to)
    }

    private fun attemptSwap(a: GridCoord, b: GridCoord) {
        val state = _activeLevel.value ?: return
        if (state.phase != BoardPhase.IDLE) return
        if (!Match3Engine.canSwapCell(state.obstacles, state.level.cellMask, a) ||
            !Match3Engine.canSwapCell(state.obstacles, state.level.cellMask, b)
        ) {
            soundEngine.playSfx(SoundEffect.INVALID_SWAP)
            haptics.trigger(HapticKind.ERROR)
            return
        }
        val pieceA = state.board.getOrNull(a.row)?.getOrNull(a.col)
        val pieceB = state.board.getOrNull(b.row)?.getOrNull(b.col)
        if (pieceA == null || pieceB == null) return

        hintJob?.cancel()
        boardOperationJob?.cancel()
        boardOperationJob = viewModelScope.launch {
            soundEngine.playSfx(SoundEffect.VALID_SWAP)
            haptics.trigger(HapticKind.SWAP)

            val swapped = Match3Engine.swapPieces(state.board, a, b)
            _activeLevel.value = state.copy(
                board = swapped,
                selectedCell = null,
                hintPair = null,
                phase = BoardPhase.SWAPPING,
                swappingCells = a to b,
                comboCount = 0
            )
            delay(160L)

            val cur = _activeLevel.value ?: return@launch
            val specialCombo = Match3Engine.resolveSpecialSwap(swapped, cur.level.cellMask, a, b, cur.obstacles, sealChargesNow())
            if (specialCombo != null) {
                moveCounterInLevel++
                val nextFever = if (cur.feverActive) cur.comboFever else (cur.comboFever - 0.08f).coerceAtLeast(0f)
                val updated = cur.copy(
                    movesLeft = (cur.movesLeft - 1).coerceAtLeast(0),
                    comboFever = nextFever,
                    swappingCells = null
                )
                _activeLevel.value = updated
                resolveBoardWithClears(
                    initialMatchedKeys = emptySet(),
                    extraBlastKeys = specialCombo.clearedKeys,
                    specialSpawns = emptyMap(),
                    forceStrongBlast = true,
                    turnEndedByMove = true
                )
                return@launch
            }

            val analysis = Match3Engine.analyzeMatches(
                swapped,
                cur.level.cellMask,
                setOf(coordKey(a.row, a.col), coordKey(b.row, b.col))
            )
            if (analysis.allMatchedKeys.isEmpty()) {
                soundEngine.playSfx(SoundEffect.INVALID_SWAP)
                haptics.trigger(HapticKind.ERROR)
                _activeLevel.value = cur.copy(
                    board = state.board,
                    swappingCells = a to b,
                    phase = BoardPhase.SWAPPING
                )
                delay(150L)
                val latest = _activeLevel.value
                if (latest != null) {
                    _activeLevel.value = latest.copy(
                        swappingCells = null,
                        phase = BoardPhase.IDLE
                    )
                }
                scheduleHintJob()
                return@launch
            }

            moveCounterInLevel++
            val nextFever = if (cur.feverActive) cur.comboFever else (cur.comboFever - 0.08f).coerceAtLeast(0f)
            _activeLevel.value = cur.copy(
                movesLeft = (cur.movesLeft - 1).coerceAtLeast(0),
                comboFever = nextFever,
                swappingCells = null
            )

            val spawns = analysis.clusters
                .filter { it.spawnedSpecial != SpecialType.NONE }
                .associate { coordKey(it.spawnCoord.row, it.spawnCoord.col) to (it.pieceType to it.spawnedSpecial) }

            resolveBoardWithClears(
                initialMatchedKeys = analysis.allMatchedKeys,
                extraBlastKeys = emptySet(),
                specialSpawns = spawns,
                forceStrongBlast = false,
                turnEndedByMove = true
            )
        }
    }

    private fun executePowerUpAt(powerUp: PowerUpType, target: GridCoord) {
        val state = _activeLevel.value ?: return
        val owned = _profile.value.powerUps[powerUp] ?: 0
        if (owned <= 0) return

        hintJob?.cancel()
        boardOperationJob?.cancel()
        boardOperationJob = viewModelScope.launch {
            _profile.update { p ->
                val map = p.powerUps.toMutableMap()
                map[powerUp] = max(0, (map[powerUp] ?: 0) - 1)
                p.copy(powerUps = map)
            }
            if (_currentUser.value != null && !_isEditorPlaytest.value) {
                launch { repository.functionsClient.consumeGameplayPowerUp(powerUp.name) }
            }

            val mask = state.level.cellMask
            val blastKeys = linkedSetOf<String>()
            val vfxList = mutableListOf<VfxEvent>()
            val now = System.currentTimeMillis()
            val targetPiece = state.board.getOrNull(target.row)?.getOrNull(target.col)

            when (powerUp) {
                PowerUpType.ROYAL_HAMMER -> {
                    blastKeys.add(coordKey(target.row, target.col))
                    soundEngine.playSfx(SoundEffect.HAMMER)
                    vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.SHATTER, target.row, target.col, targetPiece?.type ?: PieceType.ROYAL_SHIELD, now))
                }
                PowerUpType.SIEGE_BOMB -> {
                    Match3Engine.area3x3(target, mask).forEach { blastKeys.add(coordKey(it.row, it.col)) }
                    soundEngine.playSfx(SoundEffect.BOMB)
                    vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.BOMB_BLAST, target.row, target.col, targetPiece?.type ?: PieceType.ENERGY_FLAME, now))
                }
                PowerUpType.LIGHTNING_SWORD -> {
                    for (c in 0 until state.level.cols) if (Match3Engine.isInsideMask(mask, target.row, c)) blastKeys.add(coordKey(target.row, c))
                    for (r in 0 until state.level.rows) if (Match3Engine.isInsideMask(mask, r, target.col)) blastKeys.add(coordKey(r, target.col))
                    soundEngine.playSfx(SoundEffect.LIGHTNING)
                    vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.ARCANE_CROSS, target.row, target.col, targetPiece?.type ?: PieceType.GOLDEN_CROWN, now))
                }
                PowerUpType.KINGS_SEAL -> {
                    val colorType = targetPiece?.takeIf { !it.isChest }?.type ?: PieceType.ALL.random()
                    for (r in 0 until state.level.rows) {
                        for (c in 0 until state.level.cols) {
                            val p = state.board[r][c]
                            if (Match3Engine.isInsideMask(mask, r, c) && p != null && !p.isChest && p.type == colorType) {
                                blastKeys.add(coordKey(r, c))
                            }
                        }
                    }
                    soundEngine.playSfx(SoundEffect.SEAL)
                    vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.SEAL_SURGE, target.row, target.col, colorType, now))
                }
            }
            haptics.trigger(HapticKind.SPECIAL)

            _activeLevel.value = state.copy(
                activePowerUp = null,
                selectedCell = null,
                hintPair = null,
                vfxEvents = trimVfx(state.vfxEvents + vfxList)
            )

            resolveBoardWithClears(
                initialMatchedKeys = emptySet(),
                extraBlastKeys = blastKeys,
                specialSpawns = emptyMap(),
                forceStrongBlast = true,
                turnEndedByMove = false
            )
        }
    }

    private suspend fun resolveBoardWithClears(
        initialMatchedKeys: Set<String>,
        extraBlastKeys: Set<String>,
        specialSpawns: Map<String, Pair<PieceType, SpecialType>>,
        forceStrongBlast: Boolean,
        turnEndedByMove: Boolean
    ) {
        var cur = _activeLevel.value ?: return
        var pendingMatched = initialMatchedKeys
        var pendingBlast = extraBlastKeys
        var pendingSpawns = specialSpawns
        var strongFlag = forceStrongBlast
        var cascadeWave = 1
        var totalObstaclesBrokenInTurn = 0
        var totalChestsCollectedInTurn = 0

        while (pendingMatched.isNotEmpty() || pendingBlast.isNotEmpty()) {
            val mask = cur.level.cellMask
            val combinedSeeds = (pendingMatched + pendingBlast)
                .filter { k ->
                    val c = parseCoordKey(k)
                    cur.board.getOrNull(c.row)?.getOrNull(c.col)?.isChest != true
                }.toSet()

            val expanded = Match3Engine.expandSpecialChains(combinedSeeds, cur.board, mask, cur.obstacles, sealChargesNow())
            val allClearedKeys = expanded.allClearedKeys
                .filter { k ->
                    val c = parseCoordKey(k)
                    cur.board.getOrNull(c.row)?.getOrNull(c.col)?.isChest != true
                }.toSet()

            val hasStrongBlast = strongFlag ||
                pendingBlast.isNotEmpty() ||
                expanded.bombCenters.isNotEmpty() ||
                expanded.lightningRows.isNotEmpty() ||
                expanded.lightningCols.isNotEmpty() ||
                expanded.sealCoords.isNotEmpty()

            val dmgResult = Match3Engine.applyObstacleDamage(
                obstacles = cur.obstacles,
                mask = mask,
                matchedKeys = pendingMatched,
                blastKeys = (allClearedKeys - pendingMatched) + pendingBlast,
                hasStrongBlast = hasStrongBlast
            )

            val brokenThisWave = dmgResult.brokenEntries.size
            totalObstaclesBrokenInTurn += brokenThisWave

            val nextPieceGoals = cur.collectedPieceGoals.toMutableMap()
            var clearedPieceCount = 0
            for (k in allClearedKeys) {
                val c = parseCoordKey(k)
                val p = cur.board.getOrNull(c.row)?.getOrNull(c.col)
                if (p != null && !p.isChest) {
                    clearedPieceCount++
                    nextPieceGoals[p.type] = (nextPieceGoals[p.type] ?: 0) + 1
                }
            }

            val nextObstacleGoals = cur.collectedObstacleGoals.toMutableMap()
            dmgResult.brokenCounts.forEach { (kind, count) ->
                nextObstacleGoals[kind] = (nextObstacleGoals[kind] ?: 0) + count
            }

            // Score & Fever
            val waveMult = 1.0 + (cascadeWave - 1) * 0.35
            val feverMult = if (cur.feverActive) 2.0 else 1.0
            val relicMult = 1.0 + cur.scoreMultiplierPercent / 100.0
            val rawPoints = (clearedPieceCount * 60 + brokenThisWave * 95 + (if (hasStrongBlast) 180 else 0)) *
                waveMult * feverMult * relicMult
            val gainedScore = rawPoints.roundToInt()

            var nextFeverMeter = (cur.comboFever + 0.14f * cascadeWave).coerceIn(0f, 1f)
            var nextFeverActive = cur.feverActive
            if (nextFeverMeter >= 1f && !nextFeverActive) {
                nextFeverActive = true
            }

            // Build VFX & Audio
            val now = System.currentTimeMillis()
            val vfxList = mutableListOf<VfxEvent>()
            val highQuality = _settings.value.graphicsQuality != GraphicsQuality.LOW
            val maxShards = if (highQuality) 18 else 8
            allClearedKeys.take(maxShards).forEachIndexed { idx, k ->
                val c = parseCoordKey(k)
                val p = cur.board[c.row][c.col]
                if (p != null) {
                    vfxList.add(
                        VfxEvent(
                            id = nextVfxId.getAndIncrement(),
                            kind = VfxKind.SHATTER,
                            row = c.row,
                            col = c.col,
                            pieceType = p.type,
                            createdAtMs = now,
                            pointsText = if (idx == 0 && gainedScore > 0) "+$gainedScore" else null
                        )
                    )
                }
            }
            expanded.bombCenters.forEach { c ->
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.BOMB_BLAST, c.row, c.col, PieceType.ENERGY_FLAME, now))
            }
            if (expanded.lightningRows.isNotEmpty() && expanded.lightningCols.isNotEmpty()) {
                val crossRow = expanded.lightningRows.first()
                val crossCol = expanded.lightningCols.first()
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.ARCANE_CROSS, crossRow, crossCol, PieceType.ROYAL_SHIELD, now))
            }
            expanded.lightningRows.forEach { r ->
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.LIGHTNING_ROW, r, cur.level.cols / 2, PieceType.GOLDEN_CROWN, now))
            }
            expanded.lightningCols.forEach { c ->
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.LIGHTNING_COL, cur.level.rows / 2, c, PieceType.GOLDEN_CROWN, now))
            }
            expanded.propellerFlights.forEach { (from, to) ->
                vfxList.add(
                    VfxEvent(
                        id = nextVfxId.getAndIncrement(),
                        kind = VfxKind.PROPELLER_FLIGHT,
                        row = from.row,
                        col = from.col,
                        pieceType = PieceType.GOLDEN_CROWN,
                        createdAtMs = now,
                        targetRow = to.row,
                        targetCol = to.col
                    )
                )
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.ARCANE_CROSS, to.row, to.col, PieceType.GOLDEN_CROWN, now))
            }
            expanded.sealCoords.forEach { c ->
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), VfxKind.SEAL_SURGE, c.row, c.col, PieceType.GOLDEN_CROWN, now))
            }
            dmgResult.brokenEntries.take(8).forEach { entry ->
                val kind = when (entry.obstacle) {
                    ObstacleType.ICE -> VfxKind.ICE_SHATTER
                    ObstacleType.CRATE_1, ObstacleType.CRATE_2 -> VfxKind.CRATE_BREAK
                    ObstacleType.FIRE_CELL -> VfxKind.FIRE_EXTINGUISH
                    else -> VfxKind.COMBO_STARS
                }
                vfxList.add(VfxEvent(nextVfxId.getAndIncrement(), kind, entry.coord.row, entry.coord.col, PieceType.ROYAL_SHIELD, now))
            }

            if (expanded.bombCenters.isNotEmpty()) soundEngine.playSfx(SoundEffect.BOMB)
            if (expanded.lightningRows.isNotEmpty() || expanded.lightningCols.isNotEmpty()) soundEngine.playSfx(SoundEffect.LIGHTNING)
            if (expanded.sealCoords.isNotEmpty()) soundEngine.playSfx(SoundEffect.SEAL)
            if (expanded.propellerFlights.isNotEmpty()) soundEngine.playSfx(SoundEffect.LIGHTNING)
            if (dmgResult.brokenEntries.any { it.obstacle == ObstacleType.ICE }) soundEngine.playSfx(SoundEffect.ICE_BREAK)
            if (dmgResult.brokenEntries.any { it.obstacle == ObstacleType.CRATE_1 || it.obstacle == ObstacleType.CRATE_2 }) {
                soundEngine.playSfx(SoundEffect.CRATE_BREAK)
            }
            if (nextFeverActive && !cur.feverActive) {
                soundEngine.playSfx(SoundEffect.FEVER_BURST)
            }
            if (pendingSpawns.values.any { it.second == SpecialType.KINGS_SEAL }) {
                soundEngine.playSfx(SoundEffect.MATCH_5)
            } else {
                soundEngine.playCombo(cascadeWave)
            }

            when {
                hasStrongBlast -> haptics.trigger(HapticKind.EXPLOSION)
                cascadeWave >= 2 -> haptics.trigger(HapticKind.CASCADE)
                else -> haptics.trigger(HapticKind.MATCH3)
            }

            val s = strings.value
            val callout = when {
                nextFeverActive && !cur.feverActive -> s.feverCallout
                cascadeWave >= 2 -> s.comboTierCallout(cascadeWave) ?: s.comboCallout(cascadeWave)
                pendingSpawns.isNotEmpty() -> {
                    val sp = pendingSpawns.values.first().second
                    val label = when (sp) {
                        SpecialType.SIEGE_BOMB -> s.powerBomb
                        SpecialType.LIGHTNING_H, SpecialType.LIGHTNING_V -> s.powerLightning
                        SpecialType.KINGS_SEAL -> s.powerSeal
                        SpecialType.PROPELLER -> s.powerPropeller
                        SpecialType.NONE -> ""
                    }
                    if (label.isNotEmpty()) s.specialCreatedCallout(label) else null
                }
                else -> null
            }

            val nextTrauma = (cur.trauma + if (hasStrongBlast) 0.55f else if (cascadeWave >= 2) 0.35f else 0.12f)
                .coerceIn(0f, 1f)

            _profile.update { p ->
                p.copy(
                    totalPiecesMatched = p.totalPiecesMatched + clearedPieceCount,
                    totalSpecialsForged = p.totalSpecialsForged + pendingSpawns.size,
                    totalObstaclesBroken = p.totalObstaclesBroken + brokenThisWave
                )
            }

            cur = cur.copy(
                obstacles = dmgResult.nextObstacles,
                score = cur.score + gainedScore,
                collectedPieceGoals = nextPieceGoals,
                collectedObstacleGoals = nextObstacleGoals,
                comboCount = cascadeWave,
                comboFever = nextFeverMeter,
                feverActive = nextFeverActive,
                bannerCallout = callout,
                phase = BoardPhase.EXPLODING,
                explodingCells = allClearedKeys,
                vfxEvents = trimVfx(cur.vfxEvents + vfxList),
                trauma = nextTrauma
            )
            _activeLevel.value = cur

            if (hasStrongBlast || allClearedKeys.size >= 4) delay(48L)
            delay(190L)

            // Clear board & spawn forged specials
            val clearedBoard = cur.board.map { it.toMutableList() }
            for (k in allClearedKeys) {
                val c = parseCoordKey(k)
                if (clearedBoard[c.row][c.col]?.isChest != true) {
                    clearedBoard[c.row][c.col] = null
                }
            }
            pendingSpawns.forEach { (k, pair) ->
                val c = parseCoordKey(k)
                if (Match3Engine.isInsideMask(mask, c.row, c.col) &&
                    !Match3Engine.isPinnedObstacle(cur.obstacles[c.row][c.col]) &&
                    clearedBoard[c.row][c.col]?.isChest != true
                ) {
                    clearedBoard[c.row][c.col] = Match3Engine.newPiece(pair.first, pair.second)
                }
            }

            val gravityRes = Match3Engine.applyGravityAndRefill(clearedBoard, cur.obstacles, cur.level)
            totalChestsCollectedInTurn += gravityRes.chestsCollected
            val chestGoals = cur.collectedObstacleGoals.toMutableMap()
            if (gravityRes.chestsCollected > 0) {
                chestGoals[ObstacleGoalKind.CHEST] = (chestGoals[ObstacleGoalKind.CHEST] ?: 0) + gravityRes.chestsCollected
                soundEngine.playSfx(SoundEffect.REWARD)
            }
            val warpVfx = gravityRes.portalWarps.map { pt ->
                VfxEvent(nextVfxId.getAndIncrement(), VfxKind.PORTAL_WARP, pt.row, pt.col, PieceType.ROYAL_SHIELD, System.currentTimeMillis())
            }

            cur = cur.copy(
                board = gravityRes.board,
                collectedObstacleGoals = chestGoals,
                explodingCells = emptySet(),
                newPieceIds = gravityRes.spawnedOrMovedIds,
                phase = BoardPhase.FALLING,
                vfxEvents = trimVfx(cur.vfxEvents + warpVfx)
            )
            _activeLevel.value = cur
            soundEngine.playSfx(SoundEffect.PIECE_LAND)
            delay(210L)

            val nextAnalysis = Match3Engine.analyzeMatches(cur.board, mask)
            if (nextAnalysis.allMatchedKeys.isNotEmpty()) {
                cascadeWave++
                pendingMatched = nextAnalysis.allMatchedKeys
                pendingBlast = emptySet()
                pendingSpawns = nextAnalysis.clusters
                    .filter { it.spawnedSpecial != SpecialType.NONE }
                    .associate { coordKey(it.spawnCoord.row, it.spawnCoord.col) to (it.pieceType to it.spawnedSpecial) }
                strongFlag = false
                cur = cur.copy(phase = BoardPhase.CASCADING)
                _activeLevel.value = cur
            } else {
                pendingMatched = emptySet()
                pendingBlast = emptySet()
                pendingSpawns = emptyMap()
            }
        }

        // Turn settled
        var nextObstacles = cur.obstacles
        var nextDanger = cur.dangerMeter
        if (turnEndedByMove) {
            nextObstacles = Match3Engine.shiftMovingHazards(nextObstacles, cur.board, cur.level.cellMask)
            if (moveCounterInLevel % 2 == 0) {
                nextObstacles = Match3Engine.spreadFireIfNeeded(nextObstacles, cur.board, cur.level.cellMask)
            }
            if (cur.level.nightmareScenario != null) {
                if (totalObstaclesBrokenInTurn > 0) {
                    nextDanger = max(0.05f, nextDanger - 0.06f * totalObstaclesBrokenInTurn)
                } else if (totalChestsCollectedInTurn == 0) {
                    nextDanger = min(1f, nextDanger + 0.08f)
                }
                if (totalChestsCollectedInTurn > 0) {
                    nextDanger = max(0.05f, nextDanger - 0.14f * totalChestsCollectedInTurn)
                }
            }
        }

        val endFeverMeter = if (cur.feverActive) 0f else cur.comboFever
        cur = cur.copy(
            obstacles = nextObstacles,
            dangerMeter = nextDanger,
            newPieceIds = emptySet(),
            feverActive = false,
            comboFever = endFeverMeter,
            trauma = 0f,
            bannerCallout = null
        )

        if (areAllGoalsMet(cur)) {
            completeLevelVictory(cur)
            return
        }

        if (cur.level.nightmareScenario != null && cur.dangerMeter >= 1f) {
            triggerLevelDefeat(cur, strings.value.dangerOverwhelmedMessage)
            return
        }

        if (cur.movesLeft <= 0) {
            triggerLevelDefeat(cur, strings.value.outOfMovesMessage)
            return
        }

        if (!Match3Engine.hasValidMoves(cur.board, cur.obstacles, cur.level.cellMask)) {
            _activeLevel.value = cur.copy(
                bannerCallout = strings.value.reshufflingNotice,
                phase = BoardPhase.SETTLED
            )
            delay(420L)
            val reshuffled = Match3Engine.reshuffleBoard(cur.board, cur.obstacles, cur.level)
            cur = cur.copy(board = reshuffled, bannerCallout = null)
        }

        _activeLevel.value = cur.copy(phase = BoardPhase.IDLE)
        scheduleHintJob()
    }

    private fun areAllGoalsMet(state: ActiveLevelState): Boolean = state.level.goals.all { g ->
        val progress = when {
            g.pieceType != null -> state.collectedPieceGoals[g.pieceType] ?: 0
            g.obstacleKind == ObstacleGoalKind.SCORE -> state.score
            g.obstacleKind != null -> state.collectedObstacleGoals[g.obstacleKind] ?: 0
            else -> 0
        }
        progress >= g.targetCount
    }

    /** مجاميع العداد عند بدء المرحلة، لإرسال ما تحقق في هذه المرحلة فقط إلى الخادم. */
    private var levelStartTotals = Triple(0, 0, 0)

    private fun completeLevelVictory(state: ActiveLevelState) {
        stopGameplayTimers()
        val level = state.level
        val finalScore = state.score + state.movesLeft * 120
        val (s1, s2, s3) = level.starThresholds
        val stars = when {
            finalScore >= s3 -> 3
            finalScore >= s2 -> 2
            finalScore >= s1 -> 1
            else -> 1
        }
        val playtest = _isEditorPlaytest.value
        val globalMult = effectiveConfig.value.globalCoinMultiplier.coerceIn(1, 5)
        val coinsEarned = if (playtest) 0 else floor((level.coinReward + stars * 20) * (1.0 + state.coinBonusPercent / 100.0) * globalMult).toInt()
        val bonusPu = if (!playtest && (stars >= 2 || level.isBossStage || level.isTreasureRush)) {
            PowerUpType.ALL[level.number % PowerUpType.ALL.size]
        } else null
        val bonusQty = if (level.isBossStage) 2 else 1

        val isFirstLevel10Clear = !playtest && level.number == 10 && 10 !in _profile.value.levelStars.keys

        if (!playtest) {
            _profile.update { p ->
                val maxLv = maxOf(LevelCatalog.TOTAL_CAMPAIGN_LEVELS, LevelCatalog.levelCatalog.maxOfOrNull { it.number } ?: 200)
                val nextUnlocked = max(p.highestUnlockedLevel, (level.number + 1).coerceAtMost(maxLv))
                val nextStars = p.levelStars.toMutableMap().apply {
                    put(level.number, max(this[level.number] ?: 0, stars))
                }
                val nextScores = p.levelBestScores.toMutableMap().apply {
                    put(level.number, max(this[level.number] ?: 0, finalScore))
                }
                val nextPowerUps = p.powerUps.toMutableMap()
                if (bonusPu != null) {
                    nextPowerUps[bonusPu] = (nextPowerUps[bonusPu] ?: 0) + bonusQty
                }
                val nextNightmares = if (level.nightmareScenario != null && level.nightmareScenario !in p.clearedNightmares) {
                    p.clearedNightmares + level.nightmareScenario
                } else p.clearedNightmares

                val xpEarned = 40 + stars * 15 + if (level.nightmareScenario != null) 35 else 0
                val passXpEarned = RelicsPassCatalog.XP_WIN
                val nextRa = p.effectiveRa + coinsEarned
                val updated = p.copy(
                    highestUnlockedLevel = nextUnlocked,
                    levelStars = nextStars,
                    levelBestScores = nextScores,
                    clearedNightmares = nextNightmares,
                    coins = nextRa,
                    raBalance = nextRa,
                    earnedCoins = p.earnedCoins + coinsEarned,
                    xp = p.xp + xpEarned,
                    passXp = p.passXp + passXpEarned,
                    powerUps = nextPowerUps,
                    totalLevelsWon = p.totalLevelsWon + 1,
                    levelWins = p.levelWins + 1,
                    winStreak = p.winStreak + 1,
                    nameChangeCards = p.nameChangeCards + if (isFirstLevel10Clear) 1 else 0
                )
                updated.copy(unlockedAvatars = AvatarCatalog.computeUnlockedAvatars(updated))
            }
            if (isFirstLevel10Clear) {
                setOnlineBanner(strings.value.level10NameCardRewardNotice)
            }
            if (_currentUser.value != null) {
                val snapAfter = _profile.value
                val victoryKey = newIdempKey("vic_${level.number}")
                viewModelScope.launch {
                    repository.functionsClient.recordLevelVictory(
                        levelNumber = level.number,
                        stars = stars,
                        score = finalScore,
                        piecesMatched = (snapAfter.totalPiecesMatched - levelStartTotals.first).coerceAtLeast(0),
                        specialsForged = (snapAfter.totalSpecialsForged - levelStartTotals.second).coerceAtLeast(0),
                        obstaclesBroken = (snapAfter.totalObstaclesBroken - levelStartTotals.third).coerceAtLeast(0),
                        coinBonusPercent = state.coinBonusPercent,
                        nightmareScenario = level.nightmareScenario?.name,
                        idempotencyKey = victoryKey
                    )
                    _activeChallenge.value?.let { chal ->
                        if (chal.levelNumber == level.number) {
                            runCatching {
                                repository.updateFriendChallengeProgress(
                                    challenge = chal,
                                    score = finalScore,
                                    stars = stars,
                                    acceptedOnly = false
                                )
                            }
                            _activeChallenge.value = null
                        }
                    }
                }
            }
        }

        _activeLevel.value = state.copy(
            score = finalScore,
            earnedStars = stars,
            coinsEarned = coinsEarned,
            bonusPowerUpEarned = bonusPu,
            phase = BoardPhase.VICTORY,
            selectedCell = null,
            activePowerUp = null,
            hintPair = null
        )
        soundEngine.playSfx(SoundEffect.VICTORY)
        haptics.trigger(HapticKind.VICTORY)
    }

    /** ٥ انتصارات متتالية فأكثر = الكرة الملونة تعمل مرتين. */
    private fun sealChargesNow(): Int = if (_profile.value.winStreak >= 5) 2 else 1

    private fun triggerLevelDefeat(state: ActiveLevelState, reason: String) {
        stopGameplayTimers()
        if (!_isEditorPlaytest.value) {
            _profile.update { it.copy(levelFails = it.levelFails + 1, winStreak = 0) }
            // خسارة = +100 XP للباص. مع حساب سحابي يمنحها الخادم (مع حد للسرعة)؛ للضيف محلياً.
            if (_currentUser.value != null) {
                val lvlNo = state.level.number
                viewModelScope.launch {
                    repository.functionsClient.recordLevelDefeat(lvlNo).onSuccess { res ->
                        jsonInt(res, "passXp")?.let { px -> _profile.update { it.copy(passXp = px) } }
                    }
                }
            } else {
                _profile.update { it.copy(passXp = it.passXp + RelicsPassCatalog.XP_LOSS) }
            }
        }
        _activeLevel.value = state.copy(
            phase = BoardPhase.DEFEAT,
            failureReason = reason,
            selectedCell = null,
            activePowerUp = null,
            hintPair = null
        )
        soundEngine.playSfx(SoundEffect.DEFEAT)
        haptics.trigger(HapticKind.DEFEAT)
    }

    private fun scheduleHintJob() {
        hintJob?.cancel()
        hintJob = viewModelScope.launch {
            delay(4500L)
            val cur = _activeLevel.value ?: return@launch
            if (_route.value == ScreenRoute.GAMEPLAY && cur.phase == BoardPhase.IDLE) {
                val hint = Match3Engine.findFirstValidHint(cur.board, cur.obstacles, cur.level.cellMask)
                _activeLevel.value = cur.copy(hintPair = hint)
            }
        }
    }

    private fun startNightmareTimer() {
        nightmareJob?.cancel()
        nightmareJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (_route.value != ScreenRoute.GAMEPLAY) continue
                val pausedByOverlay = _showPauseDialog.value ||
                    _showSettingsDialog.value ||
                    _showExitConfirmDialog.value ||
                    _showRestartConfirmDialog.value
                if (pausedByOverlay) continue

                val cur = _activeLevel.value ?: break
                if (cur.level.nightmareScenario == null) break
                if (cur.phase == BoardPhase.VICTORY || cur.phase == BoardPhase.DEFEAT) break

                val nextTime = cur.timeLeftSeconds?.let { max(0, it - 1) }
                val nextDanger = (cur.dangerMeter + 0.0085f).coerceIn(0f, 1f)
                val nextState = cur.copy(timeLeftSeconds = nextTime, dangerMeter = nextDanger)
                _activeLevel.value = nextState

                if (cur.phase == BoardPhase.IDLE || cur.phase == BoardPhase.SETTLED) {
                    if (nextDanger >= 1f) {
                        triggerLevelDefeat(nextState, strings.value.dangerOverwhelmedMessage)
                        break
                    }
                    if (nextTime != null && nextTime <= 0) {
                        triggerLevelDefeat(nextState, strings.value.timerExpiredMessage)
                        break
                    }
                }
            }
        }
    }

    private fun stopGameplayTimers() {
        boardOperationJob?.cancel()
        hintJob?.cancel()
        nightmareJob?.cancel()
    }

    fun playGoalFlySfx() {
        soundEngine.playSfx(SoundEffect.GOAL_FLY, pitch = 1.04f)
    }

    fun playGoalCollectSfx(completedGoal: Boolean) {
        if (completedGoal) {
            soundEngine.playSfx(SoundEffect.GOAL_DONE)
            haptics.trigger(HapticKind.CASCADE)
        } else {
            soundEngine.playSfx(SoundEffect.GOAL_COLLECT, pitch = 1.06f)
        }
    }

    private fun trimVfx(events: List<VfxEvent>): List<VfxEvent> {
        val cutoff = System.currentTimeMillis() - 1500L
        return events.filter { it.createdAtMs >= cutoff }.takeLast(28)
    }
}
