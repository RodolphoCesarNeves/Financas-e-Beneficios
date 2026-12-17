package br.com.rodolpho.financasebeneficios.domain

object CardStatusFilter {
    fun matches(favorite: Boolean, acquired: Boolean, favoriteOnly: Boolean, acquiredOnly: Boolean): Boolean =
        (!favoriteOnly || favorite) && (!acquiredOnly || acquired)
}
