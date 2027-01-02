// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.tv

/** Next item occupies the removed slot; at the end keep the preceding item. */
object AdjacentFocus {
    fun afterRemoval(ids:List<String>,removed:String):String? {
        val index=ids.indexOf(removed)
        if(index<0)return null
        return ids.getOrNull(index+1) ?: ids.getOrNull(index-1)
    }
}
