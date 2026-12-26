package fr.giugamer.spotube_plugin_lrclibplus.core

import org.spotube.plugin_interfaces.plugin_apis.core.CoreAPI
import org.spotube.plugin_interfaces.plugin_apis.core.PluginUpdateInfo
import org.spotube.plugin_interfaces.host_apis.PersistedStorageAPI
import org.spotube.plugin_interfaces.host_apis.WebViewAPI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import net.swiftzer.semver.SemVer

class RealCoreAPI(
    private val webViewAPI: WebViewAPI,
    private val storage: PersistedStorageAPI,
    private val service: Lrclibplus,
) : CoreAPI {
    override val requiresAuthentication: Boolean = false
    override val loggedInFlow: StateFlow<Boolean> = MutableStateFlow(false)
    override suspend fun checkPluginUpdates(currentVersion: SemVer): PluginUpdateInfo? = null
    override fun supportMarkdownText(currentVersion: SemVer): String =
        "Lyrics from [LRCLib](https://lrclib.net), with a looser search when the exact one fails."
    override suspend fun login() {}
    override suspend fun logout() {}
}
