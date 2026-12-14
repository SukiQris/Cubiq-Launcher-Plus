/*

 * Cubiq Launcher

 * Minecraft PC Launcher Installations Screen (1:1 Replica with Real Version Creation & Selection)

 */



package com.movtery.zalithlauncher.ui.screens.content.minecraft

import com.movtery.zalithlauncher.game.horizon.HorizonManager
import com.movtery.zalithlauncher.ui.screens.content.horizon.HorizonInstallationsBanner
import com.movtery.zalithlauncher.ui.screens.content.horizon.HorizonSetupDialog
import com.movtery.zalithlauncher.ui.screens.content.horizon.JavaRustEngineSelector
import com.movtery.zalithlauncher.ui.screens.content.horizon.RustInstallationCard



import android.widget.Toast

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Image

import androidx.compose.foundation.background

import androidx.compose.foundation.border

import androidx.compose.foundation.clickable

import androidx.compose.foundation.horizontalScroll

import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.Column

import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Row

import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth

import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.heightIn

import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size

import androidx.compose.foundation.layout.width

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.text.BasicTextField

import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.AlertDialog

import androidx.compose.material3.Checkbox

import androidx.compose.material3.CheckboxDefaults

import androidx.compose.material3.DropdownMenu

import androidx.compose.material3.DropdownMenuItem

import androidx.compose.material3.Icon

import androidx.compose.material3.Text

import androidx.compose.runtime.Composable

import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableIntStateOf

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf

import androidx.compose.runtime.remember

import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.graphics.SolidColor

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.TextStyle

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.text.style.TextOverflow

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import coil3.compose.AsyncImage

import com.movtery.zalithlauncher.BuildKeys

import com.movtery.zalithlauncher.R

import com.movtery.zalithlauncher.game.path.getVersionsHome

import com.movtery.zalithlauncher.game.version.installed.Version

import com.movtery.zalithlauncher.game.version.installed.VersionFolders

import com.movtery.zalithlauncher.game.version.installed.VersionsManager

import com.movtery.zalithlauncher.game.versioninfo.MinecraftOfficialContentManager

import com.movtery.zalithlauncher.game.versioninfo.MinecraftVersions

import com.movtery.zalithlauncher.ui.components.IsometricBlockIcons

import com.movtery.zalithlauncher.ui.components.MinecraftButton

import com.movtery.zalithlauncher.ui.components.MinecraftButtonStyle

import com.movtery.zalithlauncher.ui.components.verticalScrollWithBar

import com.movtery.zalithlauncher.ui.screens.NormalNavKey

import com.movtery.zalithlauncher.ui.screens.content.navigateToDownload

import com.movtery.zalithlauncher.ui.screens.navigateTo

import com.movtery.zalithlauncher.ui.theme.MinecraftFontFamily

import com.movtery.zalithlauncher.viewmodel.ScreenBackStackViewModel

import org.apache.commons.io.FileUtils

import java.io.File



@Composable

fun MinecraftInstallationsScreen(

    currentVersion: Version?,

    backStackViewModel: ScreenBackStackViewModel,

    navigateToVersions: ((Version) -> Unit)? = null,

    onLaunchGame: (Version?) -> Unit,

    onBackClick: () -> Unit

) {

    val context = LocalContext.current

    val allVersions by VersionsManager.versions.collectAsStateWithLifecycle()

    val latestReleaseVersion by MinecraftOfficialContentManager.latestReleaseVersion.collectAsStateWithLifecycle()



    var searchQuery by remember { mutableStateOf("") }

    var filterReleases by remember { mutableStateOf(true) }

    var filterSnapshots by remember { mutableStateOf(true) }

    var filterModded by remember { mutableStateOf(true) }
    var sortMode by remember { mutableStateOf("Latest") }



    var showNewInstallationDialog by remember { mutableStateOf(false) }

    var selectedEngine by remember { mutableStateOf("Java") }

    var showHorizonSetup by remember { mutableStateOf(false) }

    val horizonInstallState by HorizonManager.installState.collectAsStateWithLifecycle()

    val isHorizonInstalled = remember(showHorizonSetup, horizonInstallState) {
        HorizonManager.isInstalled(context)
    }

    val isLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    var createdInstallationName by remember { mutableStateOf<String?>(null) }

    var modSwitcherVersion by remember { mutableStateOf<Version?>(null) }

    var versionForIconChange by remember { mutableStateOf<Version?>(null) }
    var iconRefreshTrigger by remember { mutableLongStateOf(0L) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.backdrop !=
                    com.movtery.zalithlauncher.ui.theme.StageBackdrop.NONE ||
                    com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.isSeasonalEnabled
                ) Color(0x88141414) else Color(0xFF141414)
            )
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                // Java / Rust Engine Selector Tab ([☕ Java] | [⚙️ Rust]) - Panel F
                JavaRustEngineSelector(
                    selectedEngine = selectedEngine,
                    onSelectEngine = { selectedEngine = it },
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            if (selectedEngine == "Rust") {
                item {
                    if (isHorizonInstalled) {
                        RustInstallationCard(
                            onLaunch = {
                                HorizonManager.launchHorizon(context)
                            },
                            onRecheckFiles = {
                                HorizonManager.recheckFiles(context)
                                showHorizonSetup = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    } else {
                        HorizonInstallationsBanner(
                            onClick = { showHorizonSetup = true },
                            isLandscape = isLandscape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            } else {
                item {
                    // Java Mode: Promotional Banner (Panels D & E)
                    HorizonInstallationsBanner(
                        onClick = { showHorizonSetup = true },
                        isLandscape = isLandscape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }

                item {
                    val mcGreen = Color(0xFF0B8A3F)
                    val labelStyle = TextStyle(color = Color.White, fontFamily = MinecraftFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    val searchInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    val searchFocused = searchInteraction.collectIsFocusedAsState().value
                    var showSortMenu by remember { mutableStateOf(false) }
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                        // SEARCH | SORT BY | VERSIONS
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SEARCH", style = labelStyle)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF121212))
                                        .border(
                                            BorderStroke(if (searchFocused) 2.dp else 1.dp, if (searchFocused) mcGreen else Color(0xFF3C3C3C)),
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_search),
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        interactionSource = searchInteraction,
                                        textStyle = TextStyle(color = Color.White, fontFamily = MinecraftFontFamily, fontSize = 12.sp),
                                        cursorBrush = SolidColor(Color.White),
                                        decorationBox = { innerTextField ->
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = "Installation name",
                                                    color = Color(0xFF777777),
                                                    fontFamily = MinecraftFontFamily,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            innerTextField()
                                        }
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_close),
                                            contentDescription = "Clear",
                                            tint = Color(0xFFAAAAAA),
                                            modifier = Modifier.size(14.dp).clickable { searchQuery = "" }
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.width(1.dp).height(36.dp).background(Color(0xFF3A3A3A)))
                            Column(modifier = Modifier.width(150.dp)) {
                                Text("SORT BY", style = labelStyle)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                            .clickable { showSortMenu = true }
                                            .padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(sortMode, color = Color.White, fontFamily = MinecraftFontFamily, fontSize = 12.sp)
                                        Icon(
                                            painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    com.movtery.zalithlauncher.ui.components.McMenu(
                                        expanded = showSortMenu,
                                        onDismiss = { showSortMenu = false }
                                    ) {
                                        listOf("Latest", "Name (A-Z)", "Name (Z-A)").forEach { option ->
                                            com.movtery.zalithlauncher.ui.components.McMenuItem(
                                                text = option,
                                                iconRes = if (option == sortMode) R.drawable.ic_check else R.drawable.ic_sort
                                            ) {
                                                sortMode = option
                                                showSortMenu = false
                                            }
                                        }
                                    }
                                }
                            }
                            Box(modifier = Modifier.width(1.dp).height(36.dp).background(Color(0xFF3A3A3A)))
                            Column {
                                Text("VERSIONS", style = labelStyle)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.height(36.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    InstallationFilterCheckbox(label = "Releases", checked = filterReleases, onCheckedChange = { filterReleases = it })
                                    InstallationFilterCheckbox(label = "Snapshots", checked = filterSnapshots, onCheckedChange = { filterSnapshots = it })
                                    InstallationFilterCheckbox(label = "Modded", checked = filterModded, onCheckedChange = { filterModded = it })
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        // New installation / Modpack: thin outlined buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("New installation", "Modpack").forEachIndexed { index, label ->
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .border(BorderStroke(1.dp, Color(0xFF8A8A8A)), RoundedCornerShape(4.dp))
                                        .clickable {
                                            com.movtery.zalithlauncher.ui.sound.MinecraftSoundHelper.playClickSound()
                                            if (index == 0) showNewInstallationDialog = true
                                            else backStackViewModel.navigateToDownload(backStackViewModel.downloadModPackScreen)
                                        }
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = Color.White, fontFamily = MinecraftFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF3A3A3A)))
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            val filtered = (when (sortMode) {
                "Name (A-Z)" -> allVersions.sortedBy { it.getVersionName().lowercase() }
                "Name (Z-A)" -> allVersions.sortedByDescending { it.getVersionName().lowercase() }
                else -> allVersions
            }).filter { ver ->
                val name = ver.getVersionName()
                val isModded = ver.getVersionInfo()?.loaderInfo?.loader?.isLoader == true
                val isSnapshot = name.contains("snapshot", ignoreCase = true) || name.contains("w", ignoreCase = true)
                val isRelease = !isModded && !isSnapshot

                val matchesFilter = (filterModded && isModded) ||
                        (filterSnapshots && isSnapshot) ||
                        (filterReleases && isRelease) ||
                        (!filterModded && !filterSnapshots && !filterReleases)

                val matchesQuery = searchQuery.isBlank() || name.contains(searchQuery.trim(), ignoreCase = true)
                matchesFilter && matchesQuery
            }



                if (filtered.isEmpty()) {

                    item {

                        Box(

                            modifier = Modifier

                                .fillMaxWidth()

                                .clip(RoundedCornerShape(4.dp))

                                .background(Color(0xFF1E1E20))

                                .border(BorderStroke(1.dp, Color(0xFF333333)), RoundedCornerShape(4.dp))

                                .padding(16.dp),

                            contentAlignment = Alignment.Center

                        ) {

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                                Text(

                                    text = "NO INSTALLATIONS FOUND",

                                    color = Color.White,

                                    fontFamily = MinecraftFontFamily,

                                    fontWeight = FontWeight.Bold,

                                    fontSize = 13.sp

                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(

                                    text = "Click 'New installation' above to download and install any version of Minecraft!",

                                    color = Color(0xFFAAAAAA),

                                    fontFamily = MinecraftFontFamily,

                                    fontSize = 11.sp

                                )

                            }

                        }

                    }

                }



                items(filtered, key = { "${it.getVersionName()}_$iconRefreshTrigger" }) { ver ->

                    val isSelected = currentVersion?.getVersionName() == ver.getVersionName()

                    val isModded = ver.getVersionInfo()?.loaderInfo?.loader?.isLoader == true

                    val customIconFile = ver.getVersionIconFile()

                    val blockIcon = when {

                        isModded -> R.drawable.img_diamond_block

                        ver.getVersionName().contains("snapshot", ignoreCase = true) -> R.drawable.img_command_block

                        else -> R.drawable.img_old_grass_block

                    }



                    val mcVer = ver.getVersionInfo()?.minecraftVersion

                    val loaderName = ver.getVersionInfo()?.loaderInfo?.loader?.displayName ?: "Vanilla"

                    val hasRealMc = mcVer != null && (mcVer != ver.getVersionName() || mcVer.contains("."))

                    val versionSubtitle = if (hasRealMc) {

                        "$loaderName • $mcVer"

                    } else {

                        loaderName

                    }



                    InstallationCardItem(

                        iconRes = blockIcon,

                        iconFile = if (customIconFile.exists()) customIconFile else null,

                        name = ver.getVersionName(),

                        versionTag = versionSubtitle,

                        isCurrent = isSelected,

                        onPlayClick = {

                            VersionsManager.saveVersion(ver)

                            onLaunchGame(ver)

                        },

                        onSelectClick = {

                            VersionsManager.saveVersion(ver)

                            Toast.makeText(context, "Active installation: ${ver.getVersionName()}", Toast.LENGTH_SHORT).show()

                        },

                        onManageClick = {

                            if (navigateToVersions != null) {

                                navigateToVersions(ver)

                            } else {

                                VersionsManager.saveVersion(ver)

                                backStackViewModel.mainScreen.navigateTo(NormalNavKey.VersionsManager)

                            }

                        },

                        onChangeIconClick = {

                            versionForIconChange = ver
                        },

                        onToggleModsClick = {

                            modSwitcherVersion = ver

                        },

                        onDeleteClick = {

                            runCatching {

                                FileUtils.deleteQuietly(ver.getVersionPath())

                                VersionsManager.refresh("UserDelete")

                                Toast.makeText(context, "Deleted ${ver.getVersionName()}", Toast.LENGTH_SHORT).show()

                            }

                        }

                    )

                }
            } // end of Java else block
        }



        if (showHorizonSetup) {
            HorizonSetupDialog(
                onDismiss = { showHorizonSetup = false },
                onSetupComplete = {
                    selectedEngine = "Rust"
                }
            )
        }

        // New Installation Creation Dialog

        if (showNewInstallationDialog) {

            NewInstallationDialog(

                latestVersion = latestReleaseVersion,

                onDismiss = { showNewInstallationDialog = false },

                onAddModPackClick = {

                    showNewInstallationDialog = false

                    backStackViewModel.navigateToDownload(backStackViewModel.downloadModPackScreen)

                },

                onCreate = { name, version, loader, iconRes, iconId ->

                    showNewInstallationDialog = false

                    InstallationDownloadManager.startInstallation(

                        context = context,

                        name = name,

                        version = version,

                        loader = loader,

                        iconRes = iconRes,

                        onSuccess = { installedName ->

                            createdInstallationName = installedName

                        }

                    )

                }

            )

        }







        // Cubiq Installation Success Dialog

        createdInstallationName?.let { installedName ->

            AlertDialog(

                onDismissRequest = { createdInstallationName = null },

                containerColor = Color(0xFF1E1E20),

                title = {

                    Text(

                        text = "INSTALLATION READY",

                        color = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                        fontFamily = MinecraftFontFamily,

                        fontWeight = FontWeight.Bold,

                        fontSize = 15.sp

                    )

                },

                text = {

                    Text(

                        text = "Installation '$installedName' is configured and ready to play or download!",

                        color = Color.White,

                        fontFamily = MinecraftFontFamily,

                        fontSize = 12.sp

                    )

                },

                confirmButton = {

                    MinecraftButton(

                        onClick = { createdInstallationName = null },

                        style = MinecraftButtonStyle.GREEN,

                        text = "OK",

                        fontSize = 11.sp,

                        modifier = Modifier.width(80.dp).height(36.dp)

                    )

                }

            )

        }



        // Direct In-Launcher Mod Switcher Dialog

        modSwitcherVersion?.let { ver ->

            InstallationModsDialog(

                version = ver,

                onDismiss = { modSwitcherVersion = null }

            )

        }



        versionForIconChange?.let { ver ->
            ChangeInstallationIconDialog(

                version = ver,
                onDismiss = { versionForIconChange = null },
                onIconChanged = { iconRefreshTrigger = System.currentTimeMillis() }

            )

        }

    }

}



@Composable

private fun InstallationFilterCheckbox(

    label: String,

    checked: Boolean,

    onCheckedChange: (Boolean) -> Unit

) {

    Row(

        verticalAlignment = Alignment.CenterVertically,

        modifier = Modifier.clickable { onCheckedChange(!checked) }

    ) {

        Checkbox(

            checked = checked,

            onCheckedChange = onCheckedChange,

            colors = CheckboxDefaults.colors(

                checkedColor = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                checkmarkColor = Color.White,

                uncheckedColor = Color(0xFF666666)

            ),

            modifier = Modifier.size(24.dp)

        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(

            text = label,

            color = if (checked) Color.White else Color(0xFF888888),

            fontFamily = MinecraftFontFamily,

            fontSize = 11.sp

        )

    }

}



@Composable

private fun InstallationCardItem(

    iconRes: Int,

    iconFile: File? = null,

    name: String,

    versionTag: String,

    isCurrent: Boolean,

    onPlayClick: () -> Unit,

    onSelectClick: () -> Unit,

    onManageClick: () -> Unit = {},

    onChangeIconClick: () -> Unit = {},

    onToggleModsClick: () -> Unit = {},

    onDeleteClick: () -> Unit = {}

) {

    var showMenu by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current



    Row(

        modifier = Modifier

            .fillMaxWidth()

            .clip(RoundedCornerShape(4.dp))

            .background(if (isCurrent) Color(0xFF222428) else Color(0xFF1B1C1E))

            .border(

                BorderStroke(

                    1.dp,

                    if (isCurrent) com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent else Color(0xFF2E3033)

                ),

                RoundedCornerShape(4.dp)

            )

            .combinedClickable(onClick = onSelectClick, onLongClick = { showMenu = true })

            .padding(horizontal = 12.dp, vertical = 10.dp),

        verticalAlignment = Alignment.CenterVertically

    ) {

        // Block Icon

        if (iconFile != null && iconFile.exists()) {

            val ctx = androidx.compose.ui.platform.LocalContext.current

            val imageModel = remember(iconFile.absolutePath, iconFile.lastModified()) {
                coil3.request.ImageRequest.Builder(ctx)
                    .data(iconFile)
                    .memoryCacheKey("${iconFile.absolutePath}_${iconFile.lastModified()}")
                    .diskCacheKey("${iconFile.absolutePath}_${iconFile.lastModified()}")
                    .build()
            }

            AsyncImage(

                model = imageModel,

                contentDescription = null,

                modifier = Modifier.size(36.dp)

            )

        } else {

            Image(

                painter = painterResource(iconRes),

                contentDescription = null,

                modifier = Modifier.size(36.dp)

            )

        }



        Spacer(modifier = Modifier.width(12.dp))



        // Title and Version Tag

        Column(

            modifier = Modifier

                .weight(1f)

                .padding(end = 6.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically

            ) {

                Text(

                    text = name,

                    color = Color.White,

                    fontFamily = MinecraftFontFamily,

                    fontWeight = FontWeight.Bold,

                    fontSize = 13.5.sp,

                    maxLines = 1,

                    overflow = TextOverflow.Ellipsis,

                    modifier = Modifier.weight(1f, fill = false)

                )

                if (isCurrent) {

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(

                        modifier = Modifier

                            .clip(RoundedCornerShape(4.dp))

                            .background(com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent.copy(alpha = 0.16f))

                            .border(BorderStroke(1.dp, com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent), RoundedCornerShape(4.dp))

                            .padding(horizontal = 4.dp, vertical = 1.dp)

                    ) {

                        Text(

                            text = "ACTIVE",

                            color = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                            fontFamily = MinecraftFontFamily,

                            fontWeight = FontWeight.Bold,

                            fontSize = 9.sp,

                            maxLines = 1

                        )

                    }

                }

            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(

                text = versionTag,

                color = Color(0xFF888888),

                fontFamily = MinecraftFontFamily,

                fontSize = 11.sp,

                maxLines = 1,

                overflow = TextOverflow.Ellipsis

            )

        }



        // Green Play Button

        MinecraftButton(

            onClick = onPlayClick,

            style = MinecraftButtonStyle.GREEN,

            text = "Play",

            fontSize = 11.sp,

            modifier = Modifier

                .width(68.dp)

                .height(36.dp)

        )



        Spacer(modifier = Modifier.width(6.dp))



        // Three Dots Options Button

        Box {

            Box(

                modifier = Modifier

                    .size(34.dp)

                    .clip(RoundedCornerShape(4.dp))

                    .background(Color(0xFF28282A))

                    .border(BorderStroke(1.dp, Color(0xFF3C3C3E)), RoundedCornerShape(4.dp))

                    .clickable { showMenu = true },

                contentAlignment = Alignment.Center

            ) {

                Text(

                    text = "...",

                    color = Color.White,

                    fontFamily = MinecraftFontFamily,

                    fontWeight = FontWeight.Bold,

                    fontSize = 14.sp

                )

            }



            com.movtery.zalithlauncher.ui.components.McMenu(
                expanded = showMenu,
                onDismiss = { showMenu = false }
            ) {
                com.movtery.zalithlauncher.ui.components.McMenuHeader("Tools")
                com.movtery.zalithlauncher.ui.components.McMenuItem("Play installation", R.drawable.ic_play_arrow_filled) {
                    showMenu = false
                    onPlayClick()
                }
                com.movtery.zalithlauncher.ui.components.McMenuItem("Select as active", R.drawable.ic_check) {
                    showMenu = false
                    onSelectClick()
                }
                com.movtery.zalithlauncher.ui.components.McMenuItem("Manage installation", R.drawable.ic_settings_filled) {
                    showMenu = false
                    onManageClick()
                }
                com.movtery.zalithlauncher.ui.components.McMenuSubmenu("Customize...", R.drawable.ic_folder_filled) {
                    com.movtery.zalithlauncher.ui.components.McMenuItem("Change icon", R.drawable.ic_image_outlined, indent = true) {
                        showMenu = false
                        onChangeIconClick()
                    }
                    com.movtery.zalithlauncher.ui.components.McMenuItem("Toggle / manage mods", R.drawable.ic_extension_outlined, indent = true) {
                        showMenu = false
                        onToggleModsClick()
                    }
                    com.movtery.zalithlauncher.ui.components.McMenuItem("Add shortcut to home screen", R.drawable.ic_add_box_outlined, indent = true) {
                        showMenu = false
                        com.movtery.zalithlauncher.utils.ShortcutHelper.createGameShortcut(context, name, false)
                    }
                }
                com.movtery.zalithlauncher.ui.components.McMenuHeader("Danger")
                com.movtery.zalithlauncher.ui.components.McMenuItem("Delete installation", R.drawable.ic_delete_outlined, danger = true) {
                    showMenu = false
                    onDeleteClick()
                }
            } {

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Play Installation",

                            color = Color.White,

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onPlayClick()

                    }

                )

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Select as Active",

                            color = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onSelectClick()

                    }

                )

                DropdownMenuItem(
                    text = {
                        Text(
                            text = "Add Shortcut to Home Screen",
                            color = Color(0xFF77DDFF),
                            fontFamily = MinecraftFontFamily
                        )
                    },
                    onClick = {
                        showMenu = false
                        com.movtery.zalithlauncher.utils.ShortcutHelper.createGameShortcut(context, name, false)
                    }
                )

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Manage Installation",

                            color = Color.White,

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onManageClick()

                    }

                )

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Change Icon",

                            color = Color.White,

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onChangeIconClick()

                    }

                )

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Toggle / Manage Mods",

                            color = Color.White,

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onToggleModsClick()

                    }

                )

                DropdownMenuItem(

                    text = {

                        Text(

                            text = "Delete Installation",

                            color = Color(0xFFFF5555),

                            fontFamily = MinecraftFontFamily

                        )

                    },

                    onClick = {

                        showMenu = false

                        onDeleteClick()

                    }

                )

            }

        }

    }

}



/**

 * Direct In-Launcher Mod Switcher Dialog (Enables/Disables .jar <-> .jar.disabled on the fly)

 */

@Composable

fun InstallationModsDialog(

    version: Version,

    onDismiss: () -> Unit

) {

    val context = LocalContext.current

    val modsDir = remember(version) {

        VersionFolders.MOD.getDir(version.getGameDir())

    }



    var refreshTrigger by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }



    val modFiles = remember(refreshTrigger) {

        if (!modsDir.exists()) emptyList()

        else {

            modsDir.listFiles { file ->

                file.isFile && (file.name.endsWith(".jar", ignoreCase = true) || file.name.endsWith(".disabled", ignoreCase = true))

            }?.sortedBy { it.name.lowercase() }?.toList() ?: emptyList()

        }

    }



    val filteredMods = remember(modFiles, searchQuery) {

        if (searchQuery.isBlank()) modFiles

        else modFiles.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }

    }



    AlertDialog(

        onDismissRequest = onDismiss,

        containerColor = Color(0xFF1E1E20),

        title = {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.SpaceBetween

            ) {

                Column(

                    modifier = Modifier

                        .weight(1f, fill = false)

                        .padding(end = 6.dp)

                ) {

                    Text(

                        text = "MANAGE MODS",

                        color = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                        fontFamily = MinecraftFontFamily,

                        fontWeight = FontWeight.Bold,

                        fontSize = 15.sp,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis

                    )

                    Text(

                        text = version.getVersionName(),

                        color = Color(0xFFAAAAAA),

                        fontFamily = MinecraftFontFamily,

                        fontSize = 11.sp,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis

                    )

                }

                val activeCount = modFiles.count { !it.name.endsWith(".disabled", ignoreCase = true) }

                Text(

                    text = "$activeCount/${modFiles.size} ACTIVE",

                    color = Color.White,

                    fontFamily = MinecraftFontFamily,

                    fontSize = 11.sp,

                    fontWeight = FontWeight.Bold,

                    maxLines = 1

                )

            }

        },

        text = {

            Column(

                modifier = Modifier

                    .fillMaxWidth()

                    .heightIn(max = 420.dp)

            ) {

                if (modFiles.isNotEmpty()) {

                    Row(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(bottom = 8.dp),

                        verticalAlignment = Alignment.CenterVertically,

                        horizontalArrangement = Arrangement.spacedBy(6.dp)

                    ) {

                        BasicTextField(

                            value = searchQuery,

                            onValueChange = { searchQuery = it },

                            modifier = Modifier

                                .weight(1f)

                                .height(32.dp)

                                .clip(RoundedCornerShape(4.dp))

                                .background(Color(0xFF28282A))

                                .border(1.dp, Color(0xFF444444), RoundedCornerShape(4.dp))

                                .padding(horizontal = 8.dp, vertical = 6.dp),

                            textStyle = TextStyle(

                                color = Color.White,

                                fontFamily = MinecraftFontFamily,

                                fontSize = 11.sp

                            ),

                            cursorBrush = SolidColor(com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent),

                            singleLine = true,

                            decorationBox = { innerTextField ->

                                if (searchQuery.isEmpty()) {

                                    Text(

                                        text = "Search mods...",

                                        color = Color(0xFF777777),

                                        fontFamily = MinecraftFontFamily,

                                        fontSize = 11.sp

                                    )

                                }

                                innerTextField()

                            }

                        )



                        // Enable All

                        MinecraftButton(

                            onClick = {

                                modFiles.filter { it.name.endsWith(".disabled", ignoreCase = true) }.forEach { file ->

                                    val newName = file.name.removeSuffix(".disabled")

                                    file.renameTo(File(file.parentFile, newName))

                                }

                                refreshTrigger++

                                Toast.makeText(context, "Enabled all mods", Toast.LENGTH_SHORT).show()

                            },

                            style = MinecraftButtonStyle.GREEN,

                            text = "ALL ON",

                            fontSize = 11.sp,

                            modifier = Modifier

                                .width(62.dp)

                                .height(36.dp)

                        )



                        // Disable All

                        MinecraftButton(

                            onClick = {

                                modFiles.filter { it.name.endsWith(".jar", ignoreCase = true) }.forEach { file ->

                                    val newName = file.name + ".disabled"

                                    file.renameTo(File(file.parentFile, newName))

                                }

                                refreshTrigger++

                                Toast.makeText(context, "Disabled all mods", Toast.LENGTH_SHORT).show()

                            },

                            style = MinecraftButtonStyle.STONE,

                            text = "ALL OFF",

                            fontSize = 11.sp,

                            modifier = Modifier

                                .width(66.dp)

                                .height(36.dp)

                        )

                    }

                }



                if (filteredMods.isEmpty()) {

                    Box(

                        modifier = Modifier

                            .fillMaxWidth()

                            .padding(vertical = 24.dp),

                        contentAlignment = Alignment.Center

                    ) {

                        Text(

                            text = if (modFiles.isEmpty()) "No mods found in 'mods/' folder." else "No matching mods.",

                            color = Color(0xFF888888),

                            fontFamily = MinecraftFontFamily,

                            fontSize = 12.sp

                        )

                    }

                } else {

                    LazyColumn(

                        modifier = Modifier

                            .fillMaxWidth()

                            .weight(1f, fill = false),

                        verticalArrangement = Arrangement.spacedBy(6.dp)

                    ) {

                        items(filteredMods, key = { it.absolutePath }) { file ->

                            val isEnabled = !file.name.endsWith(".disabled", ignoreCase = true)

                            val cleanName = file.name.removeSuffix(".disabled").removeSuffix(".jar")



                            Row(

                                modifier = Modifier

                                    .fillMaxWidth()

                                    .clip(RoundedCornerShape(4.dp))

                                    .background(if (isEnabled) Color(0xFF25272B) else Color(0xFF1B1B1C))

                                    .border(1.dp, if (isEnabled) com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent else Color(0xFF333333), RoundedCornerShape(4.dp))

                                    .clickable {

                                        val newFile = if (isEnabled) {

                                            File(file.parentFile, file.name + ".disabled")

                                        } else {

                                            File(file.parentFile, file.name.removeSuffix(".disabled"))

                                        }

                                        file.renameTo(newFile)

                                        refreshTrigger++

                                    }

                                    .padding(horizontal = 10.dp, vertical = 8.dp),

                                verticalAlignment = Alignment.CenterVertically

                            ) {

                                Image(

                                    painter = painterResource(R.drawable.ic_mc_pc_mods),

                                    contentDescription = null,

                                    modifier = Modifier.size(20.dp),

                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(

                                        if (isEnabled) com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent else Color(0xFF777777)

                                    )

                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(modifier = Modifier.weight(1f)) {

                                    Text(

                                        text = cleanName,

                                        color = if (isEnabled) Color.White else Color(0xFF888888),

                                        fontFamily = MinecraftFontFamily,

                                        fontWeight = FontWeight.Bold,

                                        fontSize = 12.sp,

                                        maxLines = 1,

                                        overflow = TextOverflow.Ellipsis

                                    )

                                    Text(

                                        text = if (isEnabled) ".jar (ACTIVE)" else ".jar.disabled (INACTIVE)",

                                        color = if (isEnabled) com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent else Color(0xFFFF5555),

                                        fontFamily = MinecraftFontFamily,

                                        fontSize = 10.sp

                                    )

                                }

                                Checkbox(

                                    checked = isEnabled,

                                    onCheckedChange = { checked ->

                                        val newFile = if (!checked) {

                                            File(file.parentFile, file.name + ".disabled")

                                        } else {

                                            File(file.parentFile, file.name.removeSuffix(".disabled"))

                                        }

                                        file.renameTo(newFile)

                                        refreshTrigger++

                                    },

                                    colors = CheckboxDefaults.colors(

                                        checkedColor = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent,

                                        checkmarkColor = Color.White,

                                        uncheckedColor = Color(0xFF555555)

                                    ),

                                    modifier = Modifier.size(24.dp)

                                )

                            }

                        }

                    }

                }

            }

        },

        confirmButton = {

            MinecraftButton(

                onClick = onDismiss,

                style = MinecraftButtonStyle.GREEN,

                text = "DONE",

                fontSize = 11.sp,

                modifier = Modifier

                    .width(80.dp)

                    .height(36.dp)

            )

        }

    )

}



private fun isVersionSupportedForLoader(version: String, loader: String): Boolean {

    val clean = version.trim().removePrefix("Minecraft ").split("-")[0]

    val parts = clean.split(".").mapNotNull { it.toIntOrNull() }

    val major = parts.getOrNull(0) ?: 1

    val minor = parts.getOrNull(1) ?: 0

    val patch = parts.getOrNull(2) ?: 0



    return when (loader) {

        "Vanilla" -> true

        "OptiFine" -> {

            // OptiFine is available for versions 1.7.2+

            (major == 1 && minor >= 7) || major > 1

        }

        "Forge" -> {

            // Forge is available for 1.1+

            (major == 1 && minor >= 1) || major > 1

        }

        "Fabric" -> {

            // Fabric requires 1.14+

            (major == 1 && minor >= 14) || major > 1

        }

        "Quilt" -> {

            // Quilt requires 1.14+

            (major == 1 && minor >= 14) || major > 1

        }

        "NeoForge" -> {

            // NeoForge was introduced in 1.20.2+

            major > 1 || (major == 1 && minor > 20) || (major == 1 && minor == 20 && patch >= 2)

        }

        else -> true

    }

}



@Composable
private fun NewInstallationDialog(
    latestVersion: String,
    onDismiss: () -> Unit,
    onAddModPackClick: () -> Unit,
    onCreate: (name: String, version: String, loader: String, iconRes: Int, iconId: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedVersion by remember { mutableStateOf(if (latestVersion.isNotBlank()) latestVersion else "1.21.4") }
    var selectedLoader by remember { mutableStateOf("Vanilla") }
    var selectedIconId by remember { mutableStateOf("grass") }
    val blockIcons = IsometricBlockIcons.ICONS
    val selectedIconRes = IsometricBlockIcons.getDrawableById(selectedIconId)
    var showIconPicker by remember { mutableStateOf(false) }
    var showVersionPicker by remember { mutableStateOf(false) }
    var versionSearchQuery by remember { mutableStateOf("") }
    var filterOnlyReleases by remember { mutableStateOf(true) }

    var allManifestVersions by remember {
        mutableStateOf<List<com.movtery.zalithlauncher.game.versioninfo.models.VersionManifest.Version>>(emptyList())
    }

    LaunchedEffect(Unit) {
        runCatching {
            val manifest = MinecraftVersions.getVersionManifest(false)
            allManifestVersions = manifest.versions
        }.onFailure {
            // Offline fallback
            allManifestVersions = listOf(
                "1.21.4", "1.21.3", "1.21.2", "1.21.1", "1.21",
                "1.20.6", "1.20.4", "1.20.2", "1.20.1", "1.20",
                "1.19.4", "1.19.2", "1.18.2", "1.16.5", "1.12.2", "1.10", "1.8.9", "1.7.10"
            ).map { id ->
                com.movtery.zalithlauncher.game.versioninfo.models.VersionManifest.Version(
                    id = id,
                    type = "release",
                    url = "",
                    time = "",
                    releaseTime = ""
                )
            }
        }
    }

    val filteredVersions = remember(allManifestVersions, versionSearchQuery, filterOnlyReleases) {
        allManifestVersions.filter { ver ->
            val matchesType = !filterOnlyReleases || ver.type == "release"
            val matchesQuery = versionSearchQuery.isBlank() || ver.id.contains(versionSearchQuery.trim(), ignoreCase = true)
            matchesType && matchesQuery
        }
    }

    val allLoaders = listOf("Vanilla", "OptiFine", "Fabric", "Forge", "NeoForge", "Quilt")
    val availableLoaders = remember(selectedVersion) {
        allLoaders.filter { isVersionSupportedForLoader(selectedVersion, it) }
    }
    LaunchedEffect(availableLoaders) {
        if (selectedLoader !in availableLoaders) selectedLoader = "Vanilla"
    }

    val accent = com.movtery.zalithlauncher.ui.theme.CubiqCustomizationManager.state.resolveColors().accent
    val mcGreen = Color(0xFF0B8A3F)
    val fieldBg = Color(0xFF121212)
    val labelStyle = TextStyle(color = Color.White, fontFamily = MinecraftFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp)

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF313233)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header: centered title + close
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(Color(0xFF2B2C2D)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Create new installation",
                        color = Color.White,
                        fontFamily = MinecraftFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    androidx.compose.material3.IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(36.dp)
                    ) {
                        androidx.compose.material3.Icon(
                            painter = painterResource(com.movtery.zalithlauncher.R.drawable.ic_close),
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Form
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScrollWithBar(rememberScrollState())
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Icon with dropdown arrow
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { showIconPicker = !showIconPicker }
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(selectedIconRes),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp)
                            )
                            androidx.compose.material3.Icon(
                                painter = painterResource(com.movtery.zalithlauncher.R.drawable.ic_keyboard_arrow_down),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showIconPicker) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                blockIcons.forEach { iconItem ->
                                    val isSelected = selectedIconId == iconItem.id
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(fieldBg)
                                            .border(
                                                BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) mcGreen else Color(0xFF3C3C3C)),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .clickable {
                                                selectedIconId = iconItem.id
                                                showIconPicker = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(iconItem.drawableRes),
                                            contentDescription = iconItem.name,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        // NAME
                        Text("NAME", style = labelStyle)
                        val nameInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        val nameFocused = nameInteraction.collectIsFocusedAsState().value
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(fieldBg)
                                .border(BorderStroke(if (nameFocused) 2.dp else 1.dp, if (nameFocused) mcGreen else Color(0xFF3C3C3C)), RoundedCornerShape(4.dp))
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = name,
                                onValueChange = { name = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                interactionSource = nameInteraction,
                                textStyle = TextStyle(color = Color.White, fontFamily = MinecraftFontFamily, fontSize = 12.sp),
                                cursorBrush = SolidColor(Color.White),
                                decorationBox = { innerTextField ->
                                    if (name.isEmpty()) {
                                        Text(
                                            text = "$selectedVersion $selectedLoader",
                                            color = Color(0xFF777777),
                                            fontFamily = MinecraftFontFamily,
                                            fontSize = 12.sp
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        // VERSION
                        Text("VERSION", style = labelStyle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(fieldBg)
                                .border(BorderStroke(if (showVersionPicker) 1.dp else 0.dp, Color.White), RoundedCornerShape(4.dp))
                                .clickable { showVersionPicker = !showVersionPicker }
                                .padding(horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Release $selectedVersion",
                                color = Color.White,
                                fontFamily = MinecraftFontFamily,
                                fontSize = 12.sp
                            )
                            androidx.compose.material3.Icon(
                                painter = painterResource(com.movtery.zalithlauncher.R.drawable.ic_keyboard_arrow_down),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (showVersionPicker) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(230.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(fieldBg)
                                    .padding(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFF1E1E1E))
                                        .padding(horizontal = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    BasicTextField(
                                        value = versionSearchQuery,
                                        onValueChange = { versionSearchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        textStyle = TextStyle(color = Color.White, fontFamily = MinecraftFontFamily, fontSize = 11.sp),
                                        cursorBrush = SolidColor(Color.White),
                                        decorationBox = { innerTextField ->
                                            if (versionSearchQuery.isEmpty()) {
                                                Text(
                                                    text = "Search version",
                                                    color = Color(0xFF777777),
                                                    fontFamily = MinecraftFontFamily,
                                                    fontSize = 11.sp
                                                )
                                            }
                                            innerTextField()
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf("Releases" to true, "Snapshots" to false).forEach { (label, releasesOnly) ->
                                        val on = filterOnlyReleases == releasesOnly
                                        Row(
                                            modifier = Modifier.clickable { filterOnlyReleases = releasesOnly },
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .border(BorderStroke(1.dp, if (on) mcGreen else Color(0xFF777777)), RoundedCornerShape(2.dp))
                                                    .background(if (on) mcGreen else Color.Transparent, RoundedCornerShape(2.dp))
                                            )
                                            Text(label, color = Color.White, fontFamily = MinecraftFontFamily, fontSize = 11.sp)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(filteredVersions) { ver ->
                                        val isSelected = selectedVersion == ver.id
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(if (isSelected) mcGreen else Color.Transparent)
                                                .clickable {
                                                    selectedVersion = ver.id
                                                    showVersionPicker = false
                                                }
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (ver.type == "release") "Release ${ver.id}" else "${ver.type.replaceFirstChar { it.uppercase() }} ${ver.id}",
                                                color = Color.White,
                                                fontFamily = MinecraftFontFamily,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        // MOD LOADER
                        Text("MOD LOADER", style = labelStyle)
                        listOf(
                            listOf("Vanilla", "Fabric", "Forge"),
                            listOf("NeoForge", "Quilt", "OptiFine")
                        ).forEach { rowLoaders ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowLoaders.forEach { loader ->
                                    val isSupported = isVersionSupportedForLoader(selectedVersion, loader)
                                    val isSelected = selectedLoader == loader && isSupported
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (isSelected) mcGreen else fieldBg)
                                            .then(if (isSupported) Modifier.clickable { selectedLoader = loader } else Modifier),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = loader,
                                            color = if (isSupported) Color.White else Color(0xFF555555),
                                            fontFamily = MinecraftFontFamily,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Modpack shortcut
                        Row(
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable {
                                    onDismiss()
                                    onAddModPackClick()
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "BROWSE MODPACKS",
                                color = Color.White,
                                fontFamily = MinecraftFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            androidx.compose.material3.Icon(
                                painter = painterResource(com.movtery.zalithlauncher.R.drawable.ic_arrow_right_rounded),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Footer: Cancel / Create
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2B2C2D))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .width(100.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(BorderStroke(1.dp, Color.White), RoundedCornerShape(4.dp))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cancel", color = Color.White, fontFamily = MinecraftFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .width(100.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(mcGreen)
                            .clickable {
                                val finalName = if (name.isBlank()) "$selectedVersion $selectedLoader" else name
                                onCreate(finalName, selectedVersion, selectedLoader, selectedIconRes, selectedIconId)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Create", color = Color.White, fontFamily = MinecraftFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/**

 * Saves a chosen Minecraft block icon directly into the version's launcher folder as VersionIcon.png.

 */

fun saveIconToVersion(context: android.content.Context, version: Version, iconRes: Int) {
    saveVersionIcon(context, version.getVersionIconFile(), iconRes, version.getVersionName())
}

fun saveIconToVersion(context: android.content.Context, versionName: String, iconRes: Int) {
    val versionFolder = File(getVersionsHome(), versionName)
    val iconFile = File(File(versionFolder, BuildKeys.LAUNCHER_IDENTIFIER), "VersionIcon.png")
    saveVersionIcon(context, iconFile, iconRes, versionName)
}

private fun saveVersionIcon(
    context: android.content.Context,
    iconFile: File,
    iconRes: Int,
    versionName: String
) {
    val iconFolder = iconFile.parentFile
        ?: throw java.io.IOException("Could not resolve icon folder for $versionName")
    if (!iconFolder.exists() && !iconFolder.mkdirs()) {
        throw java.io.IOException("Could not create icon folder: ${iconFolder.absolutePath}")
    }

    val bitmap = android.graphics.BitmapFactory.decodeResource(context.resources, iconRes)
        ?: throw java.io.IOException("Could not decode selected installation icon")
    try {
        java.io.FileOutputStream(iconFile).use { output ->
            if (!bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, output)) {
                throw java.io.IOException("Could not write installation icon")
            }
        }
    } finally {
        bitmap.recycle()
    }
}
