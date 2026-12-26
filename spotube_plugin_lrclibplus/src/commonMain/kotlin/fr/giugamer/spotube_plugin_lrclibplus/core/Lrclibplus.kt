package fr.giugamer.spotube_plugin_lrclibplus.core

import org.spotube.plugin_interfaces.host_apis.HttpClientAPI
import org.spotube.plugin_interfaces.host_apis.WebSocketAPI


/** Provider client boundary. Add endpoint methods and response mapping for the selected service. */
class Lrclibplus(
    val httpClientAPI: HttpClientAPI,
    val webSocketAPI: WebSocketAPI? = null,
    
)
