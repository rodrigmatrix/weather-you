package com.rodrigmatrix.weatheryou.data.model.inmet

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InmetAlertsResponse(
    @SerialName("hoje")
    val hoje: List<InmetAlertItem> = emptyList(),
    @SerialName("futuro")
    val futuro: List<InmetAlertItem> = emptyList(),
)

@Serializable
data class InmetAlertItem(
    @SerialName("id")
    val id: Long? = null,
    @SerialName("id_aviso")
    val idAviso: Long? = null,
    @SerialName("descricao")
    val descricao: String? = null,
    @SerialName("severidade")
    val severidade: String? = null,
    @SerialName("inicio")
    val inicio: String? = null,
    @SerialName("fim")
    val fim: String? = null,
    @SerialName("estados")
    val estados: String? = null,
    @SerialName("municipios")
    val municipios: String? = null,
    @SerialName("riscos")
    val riscos: List<String> = emptyList(),
    @SerialName("instrucoes")
    val instrucoes: List<String> = emptyList(),
    @SerialName("poligono")
    val poligono: String? = null,
    @SerialName("encerrado")
    val encerrado: Boolean? = null,
    @SerialName("url_aviso")
    val urlAviso: String? = null,
)
