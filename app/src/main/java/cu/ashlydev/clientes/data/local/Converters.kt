package cu.ashlydev.clientes.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromLista(lista: String?): String = lista ?: ""

    @TypeConverter
    fun toLista(s: String): String = s
}