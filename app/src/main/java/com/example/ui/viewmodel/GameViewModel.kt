package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.engine.ClubManagementEngine
import com.example.data.engine.CompetitionsEngine
import com.example.data.engine.GameConstants
import com.example.data.engine.GameEngine
import com.example.data.engine.RemoteTeamEntry
import com.example.data.engine.WorldCatalog
import com.example.data.model.CareerSlotMeta
import com.example.data.model.GameState
import com.example.data.model.JobOffer
import com.example.data.model.LiveMatchSession
import com.example.data.model.MatchPhase
import com.example.data.model.NegotiationResult
import com.example.data.model.TacticsConfig
import com.example.data.model.YouthFocus
import com.example.data.network.RealFootballApi
import com.example.data.storage.SaveRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    CLUB_SELECT,
    HOME,
    INBOX,
    SQUAD,
    PLAYERS,
    PLAYER_PROFILE,
    YOUTH,
    TRANSFERS,
    COMPETITIONS,
    CLUB_HUB,
    MATCH,
    STANDINGS
}

enum class InboxFilter(val label: String) {
    ALL("الكل"),
    URGENT("مهمة"),
    BOARD("الإدارة"),
    SQUAD("الفريق والطبي"),
    MATCH("المباريات"),
}

enum class PlayersSortBy(val label: String) {
    NAME("اللاعب"),
    POS("المركز"),
    AGE("السن"),
    RATING("القوة"),
    FITNESS("اللياقة"),
    FORM("الفورمة"),
    GOALS("الأهداف"),
    VALUE("القيمة"),
}

enum class PlayersFilter(val label: String) {
    ALL("الكل"),
    U21("تحت 21"),
    INJURED("مصابين"),
    FAVORITES("المفضلين"),
    EXPIRING("عقد بيخلص"),
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.CLUB_SELECT,
    val game: GameState? = null,
    val selectedClubIndex: Int = 0,
    val pickedPlayerIndex: Int = -1,
    val liveMatch: LiveMatchSession? = null,
    val standingsSubTab: Int = 0, // 0 = table, 1 = top scorers
    val toastMessage: String? = null,
    val showResetConfirm: Boolean = false,
    // FM-style Real-World Browser state
    val pickerMode: Int = 0, // 0=الأندية, 1=المنتخبات, 2=البطولات, 3=دوري سريع
    val selectedContinent: String = "أوروبا",
    val selectedLeagueSlug: String = "eng.1",
    val remoteTeams: List<RemoteTeamEntry> = emptyList(),
    val remoteSelectedIndex: Int = 0,
    val remoteLoading: Boolean = false,
    val remoteError: String? = null,
    val isLoadingRealCareer: Boolean = false,
    val realLoadProgress: Int = 0,
    val realLoadTotal: Int = 0,
    val realLoadStatus: String = "",
    // FM-style Players List & Profile state
    val playersSortBy: PlayersSortBy = PlayersSortBy.RATING,
    val playersSortAsc: Boolean = false,
    val playersSearch: String = "",
    val playersFilter: PlayersFilter = PlayersFilter.ALL,
    val selectedPlayerIndex: Int = 0,
    val comparePlayerIndex: Int = -1,
    val playerNote: String = "",
    // Phase 1 FM Inbox & Continue state
    val inboxFilter: InboxFilter = InboxFilter.ALL,
    val selectedInboxId: String? = null,
    // Phase 3 FM Youth Academy state
    val youthSubTab: Int = 0, // 0=فريق الشباب, 1=المعارون, 2=شباب الفريق الأول
    val selectedYouthId: String? = null,
    // Phase 4 FM Transfers & Scouts state
    val transfersSubTab: Int = 0, // 0=السوق, 1=عروض البيع, 2=المختصرة, 3=السجل
    val marketSearch: String = "",
    val marketGroupFilter: String = "الكل",
    val selectedMarketPlayerId: String? = null,
    val lastNegotiationResult: NegotiationResult? = null,
    // Phase 5 FM Competitions & Multi-Tier state
    val competitionsSubTab: Int = 0, // 0=الكأس المحلي, 1=السوبر, 2=القارية, 3=الصعود والهبوط, 4=المنتخب
    // Phase 6 FM Club Hub & 9-slot Career Manager
    val clubSubTab: Int = 0, // 0=المالية والمنشآت, 1=الطاقم, 2=المهام والعروض, 3=التقويم والأرشيف
    val saveSlots: List<CareerSlotMeta> = emptyList(),
    val activeSlotIndex: Int = 0,
    val pendingTargetSlot: Int? = null,
    val showSaveSlotsOverlay: Boolean = false,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val saveRepo = SaveRepository(application.applicationContext)
    private val realApi = RealFootballApi()
    private var matchLoopJob: Job? = null
    private var leagueFetchJob: Job? = null
    private var careerLoadJob: Job? = null

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (slots, activeIdx, loaded) = withContext(Dispatchers.IO) {
                val s = saveRepo.listSlots()
                val idx = saveRepo.getActiveSlotIndex()
                Triple(s, idx, saveRepo.loadGame())
            }
            if (loaded != null && _uiState.value.game == null) {
                val withInbox = GameEngine.ensureInitialInbox(loaded)
                val withAcademy = GameEngine.ensureInitialAcademy(withInbox)
                val withOffers = GameEngine.ensureSampleOfferIfWindowOpen(withAcademy)
                val withComps = CompetitionsEngine.ensureInitial(withOffers)
                val migrated = ClubManagementEngine.ensureInitial(withComps)
                if (migrated.inbox !== loaded.inbox ||
                    migrated.youthSquad !== loaded.youthSquad ||
                    migrated.incomingOffers !== loaded.incomingOffers ||
                    migrated.competitions !== loaded.competitions ||
                    migrated.clubMgmt !== loaded.clubMgmt
                ) {
                    saveAsync(migrated, activeIdx)
                }
                val refreshedSlots = withContext(Dispatchers.IO) { saveRepo.listSlots() }
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.HOME,
                        game = migrated,
                        selectedClubIndex = migrated.myClubIndex,
                        selectedInboxId = migrated.inbox.firstOrNull()?.id,
                        selectedYouthId = migrated.youthSquad.firstOrNull()?.player?.id,
                        saveSlots = refreshedSlots,
                        activeSlotIndex = activeIdx,
                    )
                }
            } else {
                _uiState.update { it.copy(saveSlots = slots, activeSlotIndex = activeIdx) }
                loadLeagueTeams("eng.1")
            }
        }
    }

    private fun saveAsync(state: GameState, slotIndex: Int = _uiState.value.activeSlotIndex) {
        viewModelScope.launch(Dispatchers.IO) {
            saveRepo.saveToSlot(state, slotIndex)
            val refreshed = saveRepo.listSlots()
            _uiState.update { it.copy(saveSlots = refreshed, activeSlotIndex = slotIndex) }
        }
    }

    // ---- Real-World FM Browser ----

    fun setPickerMode(mode: Int) {
        _uiState.update { it.copy(pickerMode = mode, remoteError = null) }
        if (mode == 3) return
        val continents = when (mode) {
            1 -> WorldCatalog.NATION_LISTS.keys.toList()
            2 -> WorldCatalog.CUPS.keys.toList()
            else -> WorldCatalog.CLUB_LEAGUES.keys.toList()
        }
        val currentCont = _uiState.value.selectedContinent
        val targetCont = if (currentCont in continents) currentCont else continents.firstOrNull().orEmpty()
        setContinent(targetCont, modeOverride = mode)
    }

    fun setContinent(continent: String, modeOverride: Int? = null) {
        val mode = modeOverride ?: _uiState.value.pickerMode
        val defaultSlug = when (mode) {
            1 -> WorldCatalog.NATION_LISTS[continent].orEmpty()
            2 -> WorldCatalog.CUPS[continent]?.firstOrNull().orEmpty()
            else -> WorldCatalog.CLUB_LEAGUES[continent]?.firstOrNull().orEmpty()
        }
        _uiState.update { it.copy(selectedContinent = continent) }
        if (defaultSlug.isNotBlank()) {
            loadLeagueTeams(defaultSlug)
        }
    }

    fun loadLeagueTeams(slug: String) {
        leagueFetchJob?.cancel()
        _uiState.update {
            it.copy(
                selectedLeagueSlug = slug,
                remoteLoading = true,
                remoteError = null,
                remoteTeams = emptyList(),
                remoteSelectedIndex = 0,
            )
        }
        leagueFetchJob = viewModelScope.launch {
            val fetched = realApi.fetchLeagueTeams(slug)
            if (fetched.isEmpty()) {
                _uiState.update {
                    it.copy(
                        remoteLoading = false,
                        remoteError = "تعذر تحميل فرق ${WorldCatalog.leagueName(slug)} دلوقتي. تأكد من الإنترنت أو جرّب دوري تاني أو دوري سريع.",
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        remoteLoading = false,
                        remoteTeams = fetched,
                        remoteSelectedIndex = 0,
                        remoteError = null,
                    )
                }
            }
        }
    }

    fun selectRemoteTeam(index: Int) {
        _uiState.update {
            val safe = index.coerceIn(0, (it.remoteTeams.size - 1).coerceAtLeast(0))
            it.copy(remoteSelectedIndex = safe)
        }
    }

    fun startRealCareer(clubIndex: Int) {
        val state = _uiState.value
        if (state.isLoadingRealCareer) return
        val slug = state.selectedLeagueSlug
        val entries = state.remoteTeams
        if (clubIndex !in entries.indices) return

        matchLoopJob?.cancel()
        careerLoadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoadingRealCareer = true,
                realLoadProgress = 0,
                realLoadTotal = entries.size.coerceAtMost(WorldCatalog.FORMATS[slug]?.first ?: 20),
                realLoadStatus = "جاري تجهيز فرق ${WorldCatalog.leagueName(slug)}...",
            )
        }
        careerLoadJob = viewModelScope.launch {
            val builtState = realApi.startRealCareer(slug, entries, clubIndex) { loaded, total, status ->
                _uiState.update {
                    it.copy(
                        realLoadProgress = loaded,
                        realLoadTotal = total,
                        realLoadStatus = status,
                    )
                }
            }
            if (builtState != null) {
                val targetSlot = state.pendingTargetSlot ?: withContext(Dispatchers.IO) { saveRepo.findFirstEmptySlot() }
                if (targetSlot == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingRealCareer = false,
                            showSaveSlotsOverlay = true,
                            toastMessage = "وصلت للحد الأقصى (9 نوادي)! احذف مساحة عشان تدرب نادي جديد.",
                        )
                    }
                    return@launch
                }
                val readyState = ClubManagementEngine.ensureInitial(
                    CompetitionsEngine.ensureInitial(
                        GameEngine.ensureSampleOfferIfWindowOpen(
                            GameEngine.ensureInitialAcademy(GameEngine.ensureInitialInbox(builtState))
                        )
                    )
                )
                saveAsync(readyState, targetSlot)
                _uiState.update {
                    it.copy(
                        isLoadingRealCareer = false,
                        game = readyState,
                        selectedClubIndex = readyState.myClubIndex,
                        activeSlotIndex = targetSlot,
                        pendingTargetSlot = null,
                        currentScreen = AppScreen.HOME,
                        selectedInboxId = readyState.inbox.firstOrNull()?.id,
                        selectedYouthId = readyState.youthSquad.firstOrNull()?.player?.id,
                        toastMessage = "تم بدء مسيرتك مع ${readyState.myTeam.club} في مساحة ${targetSlot + 1} — بالتوفيق يا كوتش!",
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoadingRealCareer = false,
                        toastMessage = "مقدرناش نكمّل تحميل الدوري ده. جرّب تاني أو اختار دوري سريع.",
                    )
                }
            }
        }
    }

    // ---- Quick League Selection ----

    fun selectClubPreview(index: Int) {
        _uiState.update { it.copy(selectedClubIndex = index.coerceIn(GameConstants.CLUBS.indices)) }
    }

    fun startNewCareer(clubIndex: Int) {
        matchLoopJob?.cancel()
        viewModelScope.launch {
            val targetSlot = _uiState.value.pendingTargetSlot ?: withContext(Dispatchers.IO) { saveRepo.findFirstEmptySlot() }
            if (targetSlot == null) {
                _uiState.update {
                    it.copy(
                        showSaveSlotsOverlay = true,
                        toastMessage = "وصلت للحد الأقصى (9 نوادي)! احذف مساحة عشان تدرب نادي جديد.",
                    )
                }
                return@launch
            }
            val freshGame = GameEngine.newGame(clubIndex)
            saveAsync(freshGame, targetSlot)
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.HOME,
                    game = freshGame,
                    selectedClubIndex = clubIndex,
                    activeSlotIndex = targetSlot,
                    pendingTargetSlot = null,
                    isLoadingRealCareer = false,
                    toastMessage = "تم اختيار ${freshGame.myTeam.club} في مساحة ${targetSlot + 1} — بالتوفيق يا كوتش!",
                )
            }
        }
    }

    fun openClubSelect() {
        matchLoopJob?.cancel()
        _uiState.update { it.copy(currentScreen = AppScreen.CLUB_SELECT, pickedPlayerIndex = -1) }
        val state = _uiState.value
        if (state.pickerMode != 3 && state.remoteTeams.isEmpty() && !state.remoteLoading) {
            loadLeagueTeams(state.selectedLeagueSlug)
        }
    }

    fun resumeSavedCareer() {
        if (_uiState.value.game == null) return
        _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.MATCH) {
            openMatchPreview()
            return
        }
        val activeMatch = _uiState.value.liveMatch
        if (activeMatch != null && (activeMatch.phase == MatchPhase.FIRST_HALF || activeMatch.phase == MatchPhase.SECOND_HALF || activeMatch.phase == MatchPhase.HALFTIME)) {
            return
        }
        if (screen == AppScreen.INBOX) {
            val game = _uiState.value.game
            val newestUnread = game?.inbox?.firstOrNull { !it.isRead } ?: game?.inbox?.firstOrNull()
            _uiState.update {
                it.copy(
                    currentScreen = screen,
                    pickedPlayerIndex = -1,
                    playerNote = "",
                    inboxFilter = if (game?.pendingActionInboxCount ?: 0 > 0) InboxFilter.URGENT else InboxFilter.ALL,
                    selectedInboxId = newestUnread?.id ?: it.selectedInboxId,
                )
            }
            return
        }
        _uiState.update { it.copy(currentScreen = screen, pickedPlayerIndex = -1, playerNote = "") }
    }

    fun handleBack(): Boolean {
        val state = _uiState.value
        if (state.showSaveSlotsOverlay) {
            _uiState.update { it.copy(showSaveSlotsOverlay = false) }
            return true
        }
        val activeMatch = state.liveMatch
        if (state.currentScreen == AppScreen.MATCH) {
            if (activeMatch?.phase == MatchPhase.PREVIEW || activeMatch?.phase == MatchPhase.FULL_TIME) {
                matchLoopJob?.cancel()
                _uiState.update { it.copy(currentScreen = AppScreen.HOME, liveMatch = null) }
                return true
            }
            return true
        }
        if (state.currentScreen == AppScreen.PLAYER_PROFILE) {
            _uiState.update { it.copy(currentScreen = AppScreen.PLAYERS, comparePlayerIndex = -1, playerNote = "") }
            return true
        }
        if (state.currentScreen == AppScreen.CLUB_SELECT && state.game != null) {
            _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
            return true
        }
        if (state.currentScreen != AppScreen.HOME && state.game != null) {
            _uiState.update { it.copy(currentScreen = AppScreen.HOME, pickedPlayerIndex = -1) }
            return true
        }
        return false
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun setStandingsSubTab(tab: Int) {
        _uiState.update { it.copy(standingsSubTab = tab) }
    }

    // ---- Phase 1 FM: Smart Continue & Interactive Inbox ----

    fun continueGame() {
        val game = _uiState.value.game ?: return
        if (game.isFired) return
        if (game.isSeasonFinished) {
            startNextSeason()
            return
        }
        if (game.pendingActionInboxCount > 0) {
            val urgentMsg = game.inbox.firstOrNull { it.requiresAction && it.resolvedLabel.isEmpty() }
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.INBOX,
                    inboxFilter = InboxFilter.URGENT,
                    selectedInboxId = urgentMsg?.id,
                    toastMessage = "عندك قرار مهم في البريد قبل ما تكمل",
                )
            }
            return
        }
        if (game.isMatchDay) {
            openMatchPreview()
            return
        }
        val (updated, reason) = GameEngine.advanceDay(game)
        saveAsync(updated)
        val newUrgent = if (updated.pendingActionInboxCount > 0) {
            updated.inbox.firstOrNull { it.requiresAction && it.resolvedLabel.isEmpty() }
        } else null
        _uiState.update {
            it.copy(
                game = updated,
                selectedInboxId = newUrgent?.id ?: it.selectedInboxId,
                toastMessage = reason,
            )
        }
    }

    fun setInboxFilter(filter: InboxFilter) {
        _uiState.update { it.copy(inboxFilter = filter) }
    }

    fun selectInboxMessage(messageId: String) {
        val game = _uiState.value.game ?: return
        val updatedInbox = game.inbox.map { if (it.id == messageId) it.copy(isRead = true) else it }
        val updated = game.copy(inbox = updatedInbox)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, selectedInboxId = messageId) }
    }

    fun resolveInboxAction(messageId: String, actionId: String) {
        val game = _uiState.value.game ?: return
        val (updated, feedback) = GameEngine.resolveInboxAction(game, messageId, actionId)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                toastMessage = feedback.ifBlank { null },
            )
        }
    }

    fun markAllInboxRead() {
        val game = _uiState.value.game ?: return
        val updated = game.copy(inbox = game.inbox.map { it.copy(isRead = true) })
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = "تم تعليم كل الرسايل كمقروءة") }
    }

    // ---- Players List & Full FM Player Profile ----

    fun setPlayersSort(sort: PlayersSortBy) {
        _uiState.update {
            if (it.playersSortBy == sort) {
                it.copy(playersSortAsc = !it.playersSortAsc)
            } else {
                val defaultAsc = sort == PlayersSortBy.NAME || sort == PlayersSortBy.POS || sort == PlayersSortBy.AGE
                it.copy(playersSortBy = sort, playersSortAsc = defaultAsc)
            }
        }
    }

    fun setPlayersSearch(query: String) {
        _uiState.update { it.copy(playersSearch = query) }
    }

    fun setPlayersFilter(filter: PlayersFilter) {
        _uiState.update { it.copy(playersFilter = filter) }
    }

    fun openPlayerProfile(playerIndex: Int) {
        val game = _uiState.value.game ?: return
        val safe = playerIndex.coerceIn(0, (game.myTeam.players.size - 1).coerceAtLeast(0))
        _uiState.update {
            it.copy(
                selectedPlayerIndex = safe,
                currentScreen = AppScreen.PLAYER_PROFILE,
                comparePlayerIndex = -1,
                playerNote = "",
            )
        }
    }

    fun stepPlayerProfile(delta: Int) {
        val game = _uiState.value.game ?: return
        val count = game.myTeam.players.size
        if (count == 0) return
        val next = (_uiState.value.selectedPlayerIndex + delta + count) % count
        _uiState.update { it.copy(selectedPlayerIndex = next, comparePlayerIndex = -1, playerNote = "") }
    }

    fun toggleFavorite(playerIndex: Int) {
        updatePlayerAt(playerIndex) { p -> p.copy(isFavorite = !p.isFavorite) }?.let { updated ->
            val nowFav = updated.myTeam.players.getOrNull(playerIndex)?.isFavorite == true
            _uiState.update {
                it.copy(
                    game = updated,
                    playerNote = if (nowFav) "تمت إضافة اللاعب للمفضلين ⭐" else "تمت إزالة اللاعب من المفضلين",
                )
            }
        }
    }

    fun setShirtNumber(playerIndex: Int, number: Int) {
        val clamped = number.coerceIn(1, 99)
        updatePlayerAt(playerIndex) { p -> p.copy(shirtNumber = clamped) }?.let { updated ->
            _uiState.update {
                it.copy(
                    game = updated,
                    playerNote = "رقم القميص اتغير لـ #$clamped",
                )
            }
        }
    }

    fun renewContract(playerIndex: Int) {
        val game = _uiState.value.game ?: return
        val player = game.myTeam.players.getOrNull(playerIndex) ?: return
        if (player.contractYears >= 5) {
            _uiState.update { it.copy(playerNote = "العقد طويل بالفعل (${player.contractYears} سنين)") }
            return
        }
        val cost = (GameEngine.playerPrice(player) * 0.2).toInt().coerceAtLeast(1)
        if (game.money < cost) {
            _uiState.update { it.copy(playerNote = "الميزانية مش كفاية لتجديد العقد (محتاج $cost م)") }
            return
        }
        val newYears = (player.contractYears + 2).coerceAtMost(5)
        val updatedPlayers = game.myTeam.players.toMutableList().apply {
            this[playerIndex] = player.copy(contractYears = newYears)
        }
        val updatedTeams = game.teams.toMutableList().apply {
            this[game.myClubIndex] = game.myTeam.copy(players = updatedPlayers)
        }
        val updated = game.copy(teams = updatedTeams, money = game.money - cost)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                playerNote = "تم تجديد عقد ${GameEngine.shortName(player.name)} لـ $newYears سنين (-$cost م)",
            )
        }
    }

    fun talkToPlayer(playerIndex: Int, delta: Float) {
        val game = _uiState.value.game ?: return
        val player = game.myTeam.players.getOrNull(playerIndex) ?: return
        val newForm = (player.form + delta).coerceIn(4.0f, 9.5f)
        val note = if (delta > 0) {
            "مدحت ${GameEngine.shortName(player.name)} — الروح المعنوية زادت!"
        } else {
            "انتقدت ${GameEngine.shortName(player.name)} — نتمنى رد فعل أقوى في الماتش الجاي."
        }
        updatePlayerAt(playerIndex) { p -> p.copy(form = newForm) }?.let { updated ->
            _uiState.update { it.copy(game = updated, playerNote = note) }
        }
    }

    fun setComparePlayer(index: Int) {
        _uiState.update { it.copy(comparePlayerIndex = index) }
    }

    private fun updatePlayerAt(index: Int, transform: (com.example.data.model.Player) -> com.example.data.model.Player): GameState? {
        val game = _uiState.value.game ?: return null
        val players = game.myTeam.players
        if (index !in players.indices) return null
        val updatedPlayers = players.toMutableList().apply { this[index] = transform(this[index]) }
        val updatedTeams = game.teams.toMutableList().apply { this[game.myClubIndex] = game.myTeam.copy(players = updatedPlayers) }
        val updated = game.copy(teams = updatedTeams)
        saveAsync(updated)
        return updated
    }

    // ---- Squad & Tactics ----

    fun onPlayerTapped(index: Int) {
        val state = _uiState.value
        val game = state.game ?: return
        val picked = state.pickedPlayerIndex
        if (picked < 0) {
            _uiState.update { it.copy(pickedPlayerIndex = index) }
        } else if (picked == index) {
            _uiState.update { it.copy(pickedPlayerIndex = -1) }
        } else {
            val swapped = GameEngine.swapPlayers(game, picked, index)
            saveAsync(swapped)
            val pA = game.myTeam.players[picked].name
            val pB = game.myTeam.players[index].name
            _uiState.update {
                it.copy(
                    game = swapped,
                    pickedPlayerIndex = -1,
                    toastMessage = "تبديل: ${GameEngine.shortName(pA)} ⇄ ${GameEngine.shortName(pB)}",
                )
            }
        }
    }

    fun setCaptain(playerName: String) {
        val game = _uiState.value.game ?: return
        val updated = game.copy(captainName = playerName)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                toastMessage = "$playerName بقى قائد الفريق 🅒",
                playerNote = "$playerName بقى قائد الفريق 🅒",
            )
        }
    }

    fun setFormation(index: Int) {
        val game = _uiState.value.game ?: return
        val safeIdx = index.coerceIn(GameConstants.FORMATIONS.indices)
        val updated = game.copy(formationIndex = safeIdx)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated) }
    }

    fun updateTactics(transform: (TacticsConfig) -> TacticsConfig) {
        val game = _uiState.value.game ?: return
        val updated = game.copy(tactics = transform(game.tactics))
        saveAsync(updated)
        _uiState.update { it.copy(game = updated) }
    }

    fun setSlotRole(slotIndex: Int, roleName: String) {
        val game = _uiState.value.game ?: return
        val newRoles = game.tactics.slotRoles.toMutableMap()
        newRoles[slotIndex] = roleName
        val updated = game.copy(tactics = game.tactics.copy(slotRoles = newRoles))
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = "دور اللاعب اتحدد: $roleName") }
    }

    fun saveTacticPreset(slot: String) {
        val game = _uiState.value.game ?: return
        val updated = GameEngine.savePreset(game, slot)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = "اتحفظت خطة $slot") }
    }

    fun loadTacticPreset(slot: String) {
        val game = _uiState.value.game ?: return
        val updated = GameEngine.loadPreset(game, slot)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = "اتحملت خطة $slot") }
    }

    // ---- Match Engine ----

    fun openMatchPreview() {
        val game = _uiState.value.game ?: return
        if (game.isSeasonFinished || game.isFired) {
            _uiState.update { it.copy(currentScreen = AppScreen.HOME) }
            return
        }
        val prepared = GameEngine.prepareLiveMatch(game) ?: return
        saveAsync(prepared.first)
        _uiState.update {
            it.copy(
                game = prepared.first,
                liveMatch = prepared.second,
                currentScreen = AppScreen.MATCH,
                pickedPlayerIndex = -1,
            )
        }
    }

    fun startKickoff() {
        val session = _uiState.value.liveMatch ?: return
        if (session.phase != MatchPhase.PREVIEW) return
        val started = session.copy(
            phase = MatchPhase.FIRST_HALF,
            eventIndex = 0,
            currentMinute = 1,
            lastGoalBanner = null,
        )
        _uiState.update { it.copy(liveMatch = started) }
        runHalfLoop()
    }

    fun cycleMatchSpeed() {
        val session = _uiState.value.liveMatch ?: return
        val nextSpeed = when (session.speedMultiplier) {
            1 -> 2
            2 -> 4
            else -> 1
        }
        _uiState.update { it.copy(liveMatch = session.copy(speedMultiplier = nextSpeed)) }
    }

    fun skipToHalfOrFullTime() {
        matchLoopJob?.cancel()
        var game = _uiState.value.game ?: return
        var session = _uiState.value.liveMatch ?: return
        while (session.phase == MatchPhase.FIRST_HALF || session.phase == MatchPhase.SECOND_HALF) {
            if (session.eventIndex >= session.halfMinutes.size) {
                if (session.phase == MatchPhase.FIRST_HALF) {
                    session = session.copy(phase = MatchPhase.HALFTIME, currentMinute = 45, lastGoalBanner = null)
                } else {
                    val finalized = GameEngine.finalizeMatch(game, session)
                    game = finalized.first
                    session = finalized.second
                    saveAsync(game)
                }
                break
            }
            session = GameEngine.stepMatchMinute(game, session)
            if (session.phase == MatchPhase.SECOND_HALF && session.eventIndex >= session.halfMinutes.size) {
                val finalized = GameEngine.finalizeMatch(game, session)
                game = finalized.first
                session = finalized.second
                saveAsync(game)
                break
            }
        }
        _uiState.update { it.copy(game = game, liveMatch = session) }
    }

    private fun runHalfLoop() {
        matchLoopJob?.cancel()
        matchLoopJob = viewModelScope.launch {
            while (true) {
                val state = _uiState.value
                val game = state.game ?: break
                val session = state.liveMatch ?: break
                if (session.phase != MatchPhase.FIRST_HALF && session.phase != MatchPhase.SECOND_HALF) {
                    break
                }
                val delayMs = when (session.speedMultiplier) {
                    4 -> 220L
                    2 -> 480L
                    else -> 880L
                }
                delay(delayMs)

                val currentState = _uiState.value
                val currentGame = currentState.game ?: break
                val currentSession = currentState.liveMatch ?: break
                if (currentSession.phase != MatchPhase.FIRST_HALF && currentSession.phase != MatchPhase.SECOND_HALF) {
                    break
                }

                val stepped = GameEngine.stepMatchMinute(currentGame, currentSession)
                if (stepped.phase == MatchPhase.SECOND_HALF && stepped.eventIndex >= stepped.halfMinutes.size) {
                    delay(450L)
                    val (updatedGame, finishedSession) = GameEngine.finalizeMatch(currentGame, stepped)
                    saveAsync(updatedGame)
                    _uiState.update { it.copy(game = updatedGame, liveMatch = finishedSession) }
                    break
                } else {
                    _uiState.update { it.copy(liveMatch = stepped) }
                    if (stepped.phase == MatchPhase.HALFTIME) {
                        break
                    }
                }
            }
        }
    }

    fun subTiredAtHalftime() {
        val state = _uiState.value
        val game = state.game ?: return
        val session = state.liveMatch ?: return
        if (session.halftimeSubUsed || session.phase != MatchPhase.HALFTIME) return
        val (updatedGame, note) = GameEngine.subMostTiredStarter(game)
        saveAsync(updatedGame)
        _uiState.update {
            it.copy(
                game = updatedGame,
                liveMatch = session.copy(halftimeSubUsed = true, halftimeSubNote = note),
            )
        }
    }

    fun applyHalftimeTalk(talkIndex: Int) {
        val state = _uiState.value
        val game = state.game ?: return
        val session = state.liveMatch ?: return
        if (session.phase != MatchPhase.HALFTIME) return
        val updatedSession = GameEngine.applyHalftimeTalk(game, session, talkIndex)
        _uiState.update { it.copy(liveMatch = updatedSession) }
        runHalfLoop()
    }

    fun pauseMatchLoop() {
        matchLoopJob?.cancel()
    }

    fun resumeMatchLoop() {
        val session = _uiState.value.liveMatch ?: return
        if (session.phase == MatchPhase.FIRST_HALF || session.phase == MatchPhase.SECOND_HALF) {
            runHalfLoop()
        }
    }

    fun makeLiveSub(outStarterIdx: Int, inBenchIdx: Int) {
        val state = _uiState.value
        val game = state.game ?: return
        val session = state.liveMatch ?: return
        val (updatedGame, updatedSession) = GameEngine.makeLiveSub(game, session, outStarterIdx, inBenchIdx)
        saveAsync(updatedGame)
        _uiState.update { it.copy(game = updatedGame, liveMatch = updatedSession) }
    }

    fun changeLiveMentality(mentalityIndex: Int) {
        val state = _uiState.value
        val game = state.game ?: return
        val session = state.liveMatch ?: return
        val (updatedGame, updatedSession) = GameEngine.applyLiveMentality(game, session, mentalityIndex)
        saveAsync(updatedGame)
        _uiState.update { it.copy(game = updatedGame, liveMatch = updatedSession) }
    }

    fun answerPressQuestion(questionId: String, answerId: String) {
        val state = _uiState.value
        val game = state.game ?: return
        val session = state.liveMatch ?: return
        val (updatedGame, updatedSession) = GameEngine.answerPressQuestion(game, session, questionId, answerId)
        saveAsync(updatedGame)
        _uiState.update { it.copy(game = updatedGame, liveMatch = updatedSession) }
    }

    fun finishMatchAndReturnHome() {
        matchLoopJob?.cancel()
        _uiState.update { it.copy(currentScreen = AppScreen.HOME, liveMatch = null) }
    }

    fun finishMatchAndViewTable() {
        matchLoopJob?.cancel()
        _uiState.update { it.copy(currentScreen = AppScreen.STANDINGS, liveMatch = null, standingsSubTab = 0) }
    }

    fun startNextSeason() {
        val game = _uiState.value.game ?: return
        val next = GameEngine.startNextSeason(game)
        saveAsync(next)
        _uiState.update {
            it.copy(
                game = next,
                currentScreen = AppScreen.HOME,
                selectedYouthId = next.youthSquad.firstOrNull()?.player?.id,
                toastMessage = "بدأ الموسم ${next.season}! وصلت دفعة ناشئين جديدة",
            )
        }
    }

    // ---- Phase 3 FM: Youth Academy Actions ----

    fun setYouthSubTab(tab: Int) {
        _uiState.update { it.copy(youthSubTab = tab) }
    }

    fun selectYouthPlayer(youthId: String) {
        _uiState.update { it.copy(selectedYouthId = youthId) }
    }

    fun upgradeAcademy() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.upgradeAcademy(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun setYouthFocus(focus: YouthFocus) {
        val game = _uiState.value.game ?: return
        val updated = GameEngine.setYouthFocus(game, focus)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = "تركيز الأكاديمية: ${focus.label}") }
    }

    fun promoteYouthPlayer(youthPlayerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.promoteYouthPlayer(game, youthPlayerId)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                selectedYouthId = updated.youthSquad.firstOrNull()?.player?.id,
                toastMessage = msg,
            )
        }
    }

    fun loanOutYouthPlayer(youthPlayerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.loanOutYouthPlayer(game, youthPlayerId)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                selectedYouthId = updated.youthSquad.firstOrNull()?.player?.id,
                toastMessage = msg,
            )
        }
    }

    fun releaseYouthPlayer(youthPlayerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.releaseYouthPlayer(game, youthPlayerId)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                selectedYouthId = updated.youthSquad.firstOrNull()?.player?.id,
                toastMessage = msg,
            )
        }
    }

    fun loanOutSeniorPlayer(playerIndex: Int) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.loanOutSeniorPlayer(game, playerIndex)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun recallLoanedPlayer(playerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.recallLoanedPlayer(game, playerId)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                selectedYouthId = updated.youthSquad.firstOrNull()?.player?.id ?: it.selectedYouthId,
                toastMessage = msg,
            )
        }
    }

    // ---- Phase 4 FM: Transfers & Scouts Actions ----

    fun setTransfersSubTab(tab: Int) {
        _uiState.update { it.copy(transfersSubTab = tab) }
    }

    fun setMarketSearch(query: String) {
        _uiState.update { it.copy(marketSearch = query) }
    }

    fun setMarketGroupFilter(group: String) {
        _uiState.update { it.copy(marketGroupFilter = group) }
    }

    fun selectMarketPlayer(playerId: String) {
        _uiState.update { it.copy(selectedMarketPlayerId = playerId) }
    }

    fun upgradeScouts() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.upgradeScouts(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun scoutMarketPlayer(playerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.scoutPlayer(game, playerId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun toggleShortlist(playerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.toggleShortlist(game, playerId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun submitTransferOffer(sellerClubId: Int, playerId: String, fee: Int, wage: Float, years: Int) {
        val game = _uiState.value.game ?: return
        val (updated, res) = GameEngine.negotiateTransfer(game, sellerClubId, playerId, fee, wage, years)
        if (res.success) saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                lastNegotiationResult = res,
                toastMessage = if (res.success) res.title else null,
            )
        }
    }

    fun clearNegotiationResult() {
        _uiState.update { it.copy(lastNegotiationResult = null) }
    }

    fun acceptIncomingOffer(offerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.acceptIncomingOffer(game, offerId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun counterIncomingOffer(offerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.counterIncomingOffer(game, offerId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun rejectIncomingOffer(offerId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = GameEngine.rejectIncomingOffer(game, offerId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg.ifBlank { null }) }
    }

    // ---- Phase 5 FM: Competitions & Multi-Tier Actions ----

    fun setCompetitionsSubTab(tab: Int) {
        _uiState.update { it.copy(competitionsSubTab = tab) }
    }

    fun playDomesticCupRound() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = CompetitionsEngine.playDomesticCupRound(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun playSuperCup() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = CompetitionsEngine.playSuperCup(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun playContinentalRound() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = CompetitionsEngine.playContinentalRound(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun playNationalMatch() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = CompetitionsEngine.playNationalMatch(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun playPromotionPlayoff() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = CompetitionsEngine.playPromotionPlayoff(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    // ---- 9-Slot Career Manager ----

    fun openSaveSlots() {
        viewModelScope.launch {
            val slots = withContext(Dispatchers.IO) { saveRepo.listSlots() }
            _uiState.update { it.copy(saveSlots = slots, showSaveSlotsOverlay = true) }
        }
    }

    fun closeSaveSlots() {
        _uiState.update { it.copy(showSaveSlotsOverlay = false) }
    }

    fun openNewClubPicker(targetSlot: Int? = null) {
        viewModelScope.launch {
            val emptySlot = targetSlot ?: withContext(Dispatchers.IO) { saveRepo.findFirstEmptySlot() }
            if (emptySlot == null) {
                val slots = withContext(Dispatchers.IO) { saveRepo.listSlots() }
                _uiState.update {
                    it.copy(
                        saveSlots = slots,
                        showSaveSlotsOverlay = true,
                        toastMessage = "مساحة التدريب كاملة (9/9)! احذف نادي عشان تدرب نادي جديد.",
                    )
                }
                return@launch
            }
            matchLoopJob?.cancel()
            _uiState.update {
                it.copy(
                    showSaveSlotsOverlay = false,
                    pendingTargetSlot = emptySlot,
                    currentScreen = AppScreen.CLUB_SELECT,
                    pickedPlayerIndex = -1,
                )
            }
            val s = _uiState.value
            if (s.pickerMode != 3 && s.remoteTeams.isEmpty() && !s.remoteLoading) {
                loadLeagueTeams(s.selectedLeagueSlug)
            }
        }
    }

    fun loadCareerSlot(slotIndex: Int) {
        matchLoopJob?.cancel()
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { saveRepo.loadSlot(slotIndex) }
            if (loaded == null) {
                _uiState.update { it.copy(toastMessage = "تعذر تحميل النادي من المساحة رقم ${slotIndex + 1}") }
                return@launch
            }
            saveRepo.setActiveSlotIndex(slotIndex)
            val migrated = ClubManagementEngine.ensureInitial(
                CompetitionsEngine.ensureInitial(
                    GameEngine.ensureSampleOfferIfWindowOpen(
                        GameEngine.ensureInitialAcademy(GameEngine.ensureInitialInbox(loaded))
                    )
                )
            )
            saveAsync(migrated, slotIndex)
            _uiState.update {
                it.copy(
                    game = migrated,
                    activeSlotIndex = slotIndex,
                    pendingTargetSlot = null,
                    showSaveSlotsOverlay = false,
                    currentScreen = AppScreen.HOME,
                    selectedClubIndex = migrated.myClubIndex,
                    selectedInboxId = migrated.inbox.firstOrNull()?.id,
                    selectedYouthId = migrated.youthSquad.firstOrNull()?.player?.id,
                    toastMessage = "تم تحميل نادي ${migrated.myTeam.club} (مساحة ${slotIndex + 1})",
                )
            }
        }
    }

    fun deleteCareerSlot(slotIndex: Int) {
        viewModelScope.launch {
            val (slots, nextActive, nextGame) = withContext(Dispatchers.IO) {
                saveRepo.deleteSlot(slotIndex)
                val list = saveRepo.listSlots()
                val active = saveRepo.getActiveSlotIndex()
                val g = if (slotIndex == _uiState.value.activeSlotIndex) saveRepo.loadGame() else _uiState.value.game
                Triple(list, active, g)
            }
            _uiState.update {
                it.copy(
                    saveSlots = slots,
                    activeSlotIndex = nextActive,
                    game = nextGame,
                    currentScreen = if (nextGame == null) AppScreen.CLUB_SELECT else it.currentScreen,
                    toastMessage = "تم حذف المساحة رقم ${slotIndex + 1}",
                )
            }
        }
    }

    // ---- Phase 6 FM: Club Hub, Facilities, Staff, Objectives, Job Offers ----

    fun setClubSubTab(tab: Int) {
        _uiState.update { it.copy(clubSubTab = tab) }
    }

    fun upgradeStadium() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.upgradeStadium(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun upgradeTraining() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.upgradeTraining(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun upgradeMedical() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.upgradeMedical(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun setTicketLevel(level: Int) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.setTicketLevel(game, level)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun upgradeStaff(staffId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.upgradeStaff(game, staffId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun claimObjective(objectiveId: String) {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.claimObjective(game, objectiveId)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun refreshJobOffers() {
        val game = _uiState.value.game ?: return
        val (updated, msg) = ClubManagementEngine.refreshJobOffers(game)
        saveAsync(updated)
        _uiState.update { it.copy(game = updated, toastMessage = msg) }
    }

    fun acceptJobOffer(offer: JobOffer) {
        val game = _uiState.value.game ?: return
        val updated = ClubManagementEngine.acceptJobOffer(game, offer)
        saveAsync(updated)
        _uiState.update {
            it.copy(
                game = updated,
                currentScreen = AppScreen.HOME,
                selectedClubIndex = updated.myClubIndex,
                toastMessage = "مبروك! أصبحت مدرب نادي ${updated.myTeam.club}",
            )
        }
    }
}
